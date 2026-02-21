package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThat;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.support.FakeModbusNative;
import org.junit.jupiter.api.Test;

/** Auto-partitioning tests for large coil reads. */
public class CoilsPartitionerTest {

  @Test
  void readCoils_largeQuantity_isPartitionedAndConcatenated() throws Exception {
    var nat = new FakeModbusNative().presetCoils(1000, pattern(5000));
    var opt = new ModbusOptions.Builder().build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      boolean[] out = cli.readCoils(1000, 5000);
      assertThat(out).hasSize(5000);
      assertThat(out[0]).isTrue();
      assertThat(out[1]).isFalse();
      assertThat(out[4999]).isEqualTo(pattern(5000)[4999]);
    }
    // MAX_COILS_PER_READ=2000 => 5000 -> 3 chunks
    assertThat(nat.readCoilsCalls).isEqualTo(3);
  }

  private static boolean[] pattern(int n) {
    boolean[] arr = new boolean[n];
    for (int i = 0; i < n; i++) arr[i] = (i % 2 == 0);
    return arr;
  }
}
