package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThat;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.support.FakeModbusNative;
import org.junit.jupiter.api.Test;

/** Simple partitioning and reassembly tests. */
public class PartitionerTest {

  @Test
  void readHoldingRegisters_isPartitionedAndConcatenated() throws Exception {
    var nat = new FakeModbusNative().presetHolding(1000, range(0, 300));
    var opt = new ModbusOptions.Builder().maxReadRegs(50).build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      int[] out = cli.readHoldingRegisters(1000, 300);
      assertThat(out).hasSize(300);
      assertThat(out[0]).isEqualTo(0);
      assertThat(out[299]).isEqualTo(299);
    }
    // 300 regs with chunk=50 → 6 calls
    assertThat(nat.readHoldingCalls).isEqualTo(6);
  }

  @Test
  void writeMultipleRegisters_isPartitioned() throws Exception {
    var nat = new FakeModbusNative();
    var opt = new ModbusOptions.Builder().maxReadRegs(60).build();
    int[] values = range(1, 140);
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      cli.writeMultipleRegisters(2000, values);
    }
    // 140 with chunk=60 → 3 calls (60 + 60 + 20)
    assertThat(nat.writeMultipleRegsCalls).isEqualTo(3);
  }

  @Test
  void writeSingleRegister_echoReadback() throws Exception {
    var nat = new FakeModbusNative();
    var opt = new ModbusOptions.Builder().echoReadbackOnWrite(true).build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      cli.writeSingleRegister(10, 0x1234);
      int[] echo = cli.readHoldingRegisters(10, 1);
      assertThat(echo[0]).isEqualTo(0x1234);
    }
  }

  private static int[] range(int startInclusive, int count) {
    int[] r = new int[count];
    for (int i = 0; i < count; i++) r[i] = startInclusive + i;
    return r;
  }
}
