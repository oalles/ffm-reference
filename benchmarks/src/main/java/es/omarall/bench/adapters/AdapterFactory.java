package es.omarall.bench.adapters;

import es.omarall.mymodbus.api.ModbusOptions;

/** Factory for creating BenchModbusClient instances by implementation name. */
public final class AdapterFactory {

  public enum Impl {
    J2MOD,
    MODBUS4J,
    MYMODBUS_FFM_VT,
    MYMODBUS_FFM_PT
  }

  private AdapterFactory() {}

  public static BenchModbusClient create(Impl impl, String host, int port, int unitId)
      throws Exception {
    return switch (impl) {
      case J2MOD -> new J2modAdapter(host, port, unitId);
      case MODBUS4J -> new Modbus4jAdapter(host, port, unitId);
      case MYMODBUS_FFM_VT ->
          new MymodbusAdapter(host, port, unitId, ModbusOptions.SessionMode.VIRTUAL_THREAD);
      case MYMODBUS_FFM_PT ->
          new MymodbusAdapter(host, port, unitId, ModbusOptions.SessionMode.PLATFORM_THREAD);
    };
  }
}
