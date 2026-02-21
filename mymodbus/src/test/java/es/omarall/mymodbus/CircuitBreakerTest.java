package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.observability.MetricsSnapshot;
import es.omarall.mymodbus.observability.ModbusMetrics;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.support.FakeModbusNative;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CircuitBreakerTest {

  private FakeModbusNative nat;

  @BeforeEach
  void setUp() {
    ModbusMetrics.reset();
    nat = new FakeModbusNative();
  }

  private ModbusOptions.Builder cbOpts(int threshold, Duration resetTimeout) {
    return new ModbusOptions.Builder()
        .echoReadbackOnWrite(false)
        .initialBackoff(Duration.ofMillis(1))
        .cbFailureThreshold(threshold)
        .cbResetTimeout(resetTimeout);
  }

  @Test
  void cbDisabledByDefault_noCircuitBreaking() throws Exception {
    var opts = new ModbusOptions.Builder().echoReadbackOnWrite(false).build();
    nat.presetHolding(0, 1);
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      for (int i = 0; i < 5; i++) {
        nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
        assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
            .isInstanceOf(ModbusException.class)
            .satisfies(
                e ->
                    assertThat(((ModbusException) e).kind())
                        .isEqualTo(ModbusException.Kind.IO_TIMEOUT));
      }
      // Still works after many failures — no circuit breaking
      int[] result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(1);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isZero();
  }

  @Test
  void cbTrips_afterConsecutiveFailures() throws Exception {
    var opts = cbOpts(3, Duration.ofSeconds(30)).build();
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // 3 consecutive IO_TIMEOUT failures
      for (int i = 0; i < 3; i++) {
        nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
        assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
            .isInstanceOf(ModbusException.class);
      }
      // 4th call should be rejected by CB
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.CIRCUIT_OPEN));
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isEqualTo(1);
  }

  @Test
  void cbResets_afterTimeout() throws Exception {
    var opts = cbOpts(2, Duration.ofMillis(50)).build();
    nat.presetHolding(0, 42);
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // Trip the CB
      for (int i = 0; i < 2; i++) {
        nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
        assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
            .isInstanceOf(ModbusException.class);
      }
      // Verify it's open
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.CIRCUIT_OPEN));

      // Wait for reset timeout
      Thread.sleep(200);

      // Probe should succeed and close the circuit
      int[] result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(42);

      // Subsequent calls should also succeed (CB is CLOSED)
      result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(42);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isEqualTo(1);
  }

  @Test
  void halfOpenProbeFailure_reopensCircuit() throws Exception {
    var opts = cbOpts(2, Duration.ofMillis(50)).build();
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // Trip CB
      for (int i = 0; i < 2; i++) {
        nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
        assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
            .isInstanceOf(ModbusException.class);
      }

      // Wait for reset timeout → HALF_OPEN
      Thread.sleep(200);

      // Probe fails → re-trip
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "probe fail"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.IO_TIMEOUT));

      // Should be OPEN again
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.CIRCUIT_OPEN));
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isEqualTo(2);
  }

  @Test
  void successResetsFailureCounter() throws Exception {
    var opts = cbOpts(3, Duration.ofSeconds(30)).build();
    nat.presetHolding(0, 7);
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // 2 failures
      for (int i = 0; i < 2; i++) {
        nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
        assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
            .isInstanceOf(ModbusException.class);
      }
      // 1 success → resets counter
      cli.readHoldingRegisters(0, 1);

      // 2 more failures — should NOT trip (counter was reset)
      for (int i = 0; i < 2; i++) {
        nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
        assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
            .isInstanceOf(ModbusException.class);
      }
      // Still not tripped — can make a call
      int[] result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(7);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isZero();
  }

  @Test
  void nonRetryableError_doesNotAffectCb() throws Exception {
    var opts = cbOpts(2, Duration.ofSeconds(30)).build();
    nat.presetHolding(0, 99);
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // 1 IO_TIMEOUT (retryable → counts)
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t1"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // 1 PROTOCOL_EXCEPTION (non-retryable → does NOT count)
      nat.enqueueError(new ModbusException(ModbusException.Kind.PROTOCOL_EXCEPTION, "proto"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // 1 more IO_TIMEOUT → this is the 2nd retryable failure → trips
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t2"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // CB should be open now
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.CIRCUIT_OPEN));
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isEqualTo(1);
  }

  @Test
  void cbWithRetries_tripsOnlyAfterRetriesExhausted() throws Exception {
    var opts = cbOpts(2, Duration.ofSeconds(30)).maxRetries(2).build();
    nat.presetHolding(0, 1);
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // First logical call: 1 initial + 2 retries all fail → 1 CB failure
      nat.enqueueError(
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t1"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t2"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t3"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // Second logical call: all retries fail → 2nd CB failure → trips
      nat.enqueueError(
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t4"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t5"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t6"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // 3rd call → CIRCUIT_OPEN
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.CIRCUIT_OPEN));
    }
  }

  @Test
  void cbTripMetric_recorded() throws Exception {
    var opts = cbOpts(1, Duration.ofMillis(50)).build();
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // 1 failure → trip
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t1"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // Wait for reset → HALF_OPEN
      Thread.sleep(200);

      // Probe fails → re-trip
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t2"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isEqualTo(2);
  }

  @Test
  void circuitOpen_doesNotCountAsInflight() throws Exception {
    var opts = cbOpts(1, Duration.ofSeconds(30)).build();
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // Trip the CB
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t1"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // CIRCUIT_OPEN rejection
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.CIRCUIT_OPEN));
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.inflight()).isZero();
    // Only 1 operation recorded (the one that tripped), not the CIRCUIT_OPEN rejection
    assertThat(snap.operations().containsKey("readHolding")).isTrue();
    assertThat(snap.operations().get("readHolding").totalCount()).isEqualTo(1);
  }

  @Test
  void cbWithDisconnected_probeReconnectsAndSucceeds() throws Exception {
    var opts = cbOpts(2, Duration.ofMillis(50)).maxRetries(1).build();
    nat.presetHolding(0, 55);
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      // Call 1: readHolding throws d1, retry reconnect fails with d2
      nat.enqueueError(
          new ModbusException(ModbusException.Kind.DISCONNECTED, "d1"),
          new ModbusException(ModbusException.Kind.DISCONNECTED, "d2"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // Call 2: ensureConnected() fails (connected=false), retry reconnect fails with d3
      nat.enqueueError(new ModbusException(ModbusException.Kind.DISCONNECTED, "d3"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);

      // Wait for reset timeout → HALF_OPEN
      Thread.sleep(200);

      // Probe: ensureConnected() fails (connected=false), retry reconnects OK, readHolding succeeds
      int[] result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(55);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalCircuitBreakerTrips()).isEqualTo(1);
    assertThat(snap.totalReconnections()).isGreaterThanOrEqualTo(1);
  }
}
