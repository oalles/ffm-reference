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

class RetryTest {

  private FakeModbusNative nat;
  private ModbusOptions retryOpts;

  @BeforeEach
  void setUp() {
    ModbusMetrics.reset();
    nat = new FakeModbusNative();
    retryOpts =
        new ModbusOptions.Builder()
            .maxRetries(3)
            .initialBackoff(Duration.ofMillis(10))
            .echoReadbackOnWrite(false)
            .build();
  }

  @Test
  void noRetries_whenMaxRetriesIsZero() throws Exception {
    var opts = new ModbusOptions.Builder().echoReadbackOnWrite(false).build();
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.IO_TIMEOUT));
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalRetries()).isZero();
    assertThat(snap.operations().get("readHolding").retryCount()).isZero();
  }

  @Test
  void retryOnTimeout_eventualSuccess() throws Exception {
    nat.presetHolding(0, 42);
    try (ModbusClient cli = new ModbusSession(retryOpts, nat, "localhost", 502, 1)) {
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
      int[] result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(42);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    var opMetrics = snap.operations().get("readHolding");
    assertThat(opMetrics.retryCount()).isEqualTo(1);
    assertThat(opMetrics.errorCount()).isZero();
    assertThat(nat.readHoldingCalls).isEqualTo(2);
  }

  @Test
  void retryOnDisconnected_reconnectsAndSucceeds() throws Exception {
    nat.presetHolding(0, 99);
    int initialConnectCalls = nat.connectTcpCalls;
    try (ModbusClient cli = new ModbusSession(retryOpts, nat, "localhost", 502, 1)) {
      int afterConstruct = nat.connectTcpCalls;
      nat.enqueueError(new ModbusException(ModbusException.Kind.DISCONNECTED, "disconnected"));
      int[] result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(99);
      assertThat(nat.connectTcpCalls).isEqualTo(afterConstruct + 1);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalReconnections()).isEqualTo(1);
  }

  @Test
  void exhaustRetries_failsAfterMaxAttempts() throws Exception {
    try (ModbusClient cli = new ModbusSession(retryOpts, nat, "localhost", 502, 1)) {
      // 1 initial + 3 retries = 4 errors total
      nat.enqueueError(
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t1"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t2"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t3"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t4"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.IO_TIMEOUT));
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.operations().get("readHolding").retryCount()).isEqualTo(3);
    assertThat(snap.operations().get("readHolding").errorCount()).isEqualTo(1);
  }

  @Test
  void nonRetryableError_notRetried() throws Exception {
    try (ModbusClient cli = new ModbusSession(retryOpts, nat, "localhost", 502, 1)) {
      nat.enqueueError(new ModbusException(ModbusException.Kind.PROTOCOL_EXCEPTION, "illegal"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.PROTOCOL_EXCEPTION));
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalRetries()).isZero();
    assertThat(nat.readHoldingCalls).isEqualTo(1);
  }

  @Test
  void reconnectFailure_stopsRetrying() throws Exception {
    try (ModbusClient cli = new ModbusSession(retryOpts, nat, "localhost", 502, 1)) {
      // First: DISCONNECTED error on readHolding
      // Then: connectTcp fails during reconnect
      nat.enqueueError(
          new ModbusException(ModbusException.Kind.DISCONNECTED, "disconnected"),
          new ModbusException(ModbusException.Kind.IO_ERROR, "connect failed"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e -> {
                assertThat(((ModbusException) e).kind())
                    .isEqualTo(ModbusException.Kind.DISCONNECTED);
                assertThat(e.getMessage()).contains("reconnect to");
              });
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalReconnections()).isZero();
  }

  @Test
  void multipleOps_trackRetriesSeparately() throws Exception {
    nat.presetHolding(0, 10);
    nat.presetCoils(0, true);
    try (ModbusClient cli = new ModbusSession(retryOpts, nat, "localhost", 502, 1)) {
      // readHolding: 1 retry
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t1"));
      cli.readHoldingRegisters(0, 1);

      // readCoils: 2 retries
      nat.enqueueError(
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t2"),
          new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t3"));
      cli.readCoils(0, 1);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.operations().get("readHolding").retryCount()).isEqualTo(1);
    assertThat(snap.operations().get("readCoils").retryCount()).isEqualTo(2);
    assertThat(snap.totalRetries()).isEqualTo(3);
  }

  @Test
  void backwardCompat_defaultNoRetries() throws Exception {
    var opts = new ModbusOptions.Builder().echoReadbackOnWrite(false).build();
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      cli.readHoldingRegisters(0, 1);
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout"));
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.totalRetries()).isZero();
  }

  @Test
  void successCount_withRetries() throws Exception {
    nat.presetHolding(0, 7);
    try (ModbusClient cli = new ModbusSession(retryOpts, nat, "localhost", 502, 1)) {
      nat.enqueueError(new ModbusException(ModbusException.Kind.IO_TIMEOUT, "t1"));
      int[] result = cli.readHoldingRegisters(0, 1);
      assertThat(result).containsExactly(7);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    var opMetrics = snap.operations().get("readHolding");
    assertThat(opMetrics.totalCount()).isEqualTo(1);
    assertThat(opMetrics.errorCount()).isZero();
    assertThat(opMetrics.successCount()).isEqualTo(1);
  }
}
