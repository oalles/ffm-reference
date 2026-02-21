package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.support.FakeModbusNative;
import org.junit.jupiter.api.Test;

/** Parameter validation: addresses and quantities. */
public class ValidationTest {

  @Test
  void read_withZeroOrNegativeQty_throwsIAE() throws Exception {
    var nat = new FakeModbusNative();
    var opt = new ModbusOptions.Builder().build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 0))
          .isInstanceOf(IllegalArgumentException.class);
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, -1))
          .isInstanceOf(IllegalArgumentException.class);
      assertThatThrownBy(() -> cli.readInputRegisters(-5, 1))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Test
  void write_withEmptyValues_throwsIAE() throws Exception {
    var nat = new FakeModbusNative();
    var opt = new ModbusOptions.Builder().build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      assertThatThrownBy(() -> cli.writeMultipleRegisters(10, new int[0]))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }
}
