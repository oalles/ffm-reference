package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThat;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.support.FakeModbusNative;
import org.junit.jupiter.api.Test;

/** Verifies coil echo-readback when enabled. */
public class WriteSingleCoilEchoTest {

  @Test
  void writeSingleCoil_echoReadbackEnabled_validates() throws Exception {
    var nat = new FakeModbusNative();
    var opt = new ModbusOptions.Builder().echoReadbackOnWrite(true).build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      cli.writeSingleCoil(42, true);
      boolean[] echo = cli.readCoils(42, 1);
      assertThat(echo[0]).isTrue();
    }
    assertThat(nat.writeSingleCoilCalls).isEqualTo(1);
  }
}
