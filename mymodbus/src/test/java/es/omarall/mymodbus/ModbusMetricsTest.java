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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModbusMetricsTest {

  private FakeModbusNative nat;
  private ModbusOptions defaultOpts;

  @BeforeEach
  void setUp() {
    ModbusMetrics.reset();
    nat = new FakeModbusNative();
    defaultOpts = new ModbusOptions.Builder().echoReadbackOnWrite(false).build();
  }

  @Test
  void latencyRecordedPerOperation() throws Exception {
    try (ModbusClient cli = new ModbusSession(defaultOpts, nat, "localhost", 502, 1)) {
      cli.readHoldingRegisters(0, 1);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.operations()).containsKey("readHolding");
    var opMetrics = snap.operations().get("readHolding");
    assertThat(opMetrics.totalCount()).isEqualTo(1);
    assertThat(opMetrics.latency().count()).isEqualTo(1);
  }

  @Test
  void multipleOperationsTrackedSeparately() throws Exception {
    try (ModbusClient cli = new ModbusSession(defaultOpts, nat, "localhost", 502, 1)) {
      cli.readHoldingRegisters(0, 1);
      cli.readInputRegisters(0, 1);
      cli.readCoils(0, 1);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.operations()).containsKeys("readHolding", "readInput", "readCoils");
    assertThat(snap.operations().get("readHolding").totalCount()).isEqualTo(1);
    assertThat(snap.operations().get("readInput").totalCount()).isEqualTo(1);
    assertThat(snap.operations().get("readCoils").totalCount()).isEqualTo(1);
  }

  @Test
  void errorsCountedByKind() throws Exception {
    try (ModbusClient cli = new ModbusSession(defaultOpts, nat, "localhost", 502, 1)) {
      nat.nextError = new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout");
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    var opMetrics = snap.operations().get("readHolding");
    assertThat(opMetrics.totalCount()).isEqualTo(1);
    assertThat(opMetrics.errorCount()).isEqualTo(1);
    assertThat(opMetrics.errorsByKind()).containsEntry("IO_TIMEOUT", 1L);
  }

  @Test
  void inflightGaugeZeroWhenIdle() throws Exception {
    try (ModbusClient cli = new ModbusSession(defaultOpts, nat, "localhost", 502, 1)) {
      cli.readHoldingRegisters(0, 1);
    }
    assertThat(ModbusMetrics.snapshot().inflight()).isZero();
  }

  @Test
  void partitionedOperation_countsEachChunk() throws Exception {
    nat.presetHolding(0, range(0, 300));
    var opts = new ModbusOptions.Builder().maxReadRegs(50).echoReadbackOnWrite(false).build();
    try (ModbusClient cli = new ModbusSession(opts, nat, "localhost", 502, 1)) {
      cli.readHoldingRegisters(0, 300);
    }
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.operations().get("readHolding").totalCount()).isEqualTo(6);
  }

  @Test
  void reset_clearsEverything() throws Exception {
    try (ModbusClient cli = new ModbusSession(defaultOpts, nat, "localhost", 502, 1)) {
      cli.readHoldingRegisters(0, 1);
    }
    assertThat(ModbusMetrics.snapshot().operations()).isNotEmpty();
    ModbusMetrics.reset();
    MetricsSnapshot snap = ModbusMetrics.snapshot();
    assertThat(snap.operations()).isEmpty();
    assertThat(snap.inflight()).isZero();
  }

  @Test
  void successCount_isTotalMinusErrors() throws Exception {
    try (ModbusClient cli = new ModbusSession(defaultOpts, nat, "localhost", 502, 1)) {
      cli.readHoldingRegisters(0, 1); // success
      cli.readHoldingRegisters(0, 1); // success
      nat.nextError = new ModbusException(ModbusException.Kind.IO_ERROR, "io err");
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);
    }
    var opMetrics = ModbusMetrics.snapshot().operations().get("readHolding");
    assertThat(opMetrics.totalCount()).isEqualTo(3);
    assertThat(opMetrics.errorCount()).isEqualTo(1);
    assertThat(opMetrics.successCount()).isEqualTo(2);
  }

  @Test
  void timeoutError_incrementsGlobalTimeoutCounter() throws Exception {
    try (ModbusClient cli = new ModbusSession(defaultOpts, nat, "localhost", 502, 1)) {
      nat.nextError = new ModbusException(ModbusException.Kind.IO_TIMEOUT, "timeout");
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 1)).isInstanceOf(ModbusException.class);
    }
    assertThat(ModbusMetrics.snapshot().totalTimeouts()).isEqualTo(1);
  }

  private static int[] range(int startInclusive, int count) {
    int[] r = new int[count];
    for (int i = 0; i < count; i++) r[i] = startInclusive + i;
    return r;
  }
}
