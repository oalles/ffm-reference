package es.omarall.bench.adapters;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusClients;
import es.omarall.mymodbus.api.ModbusOptions;
import java.time.Duration;

/** Wraps the mymodbus FFM client (libmodbus via jextract) behind BenchModbusClient. */
public final class MymodbusAdapter implements BenchModbusClient {
  private final ModbusClient client;

  public MymodbusAdapter(String host, int port, int unitId, ModbusOptions.SessionMode sessionMode)
      throws Exception {
    // libmodbus modbus_new_tcp does not handle "localhost" correctly on dual-stack
    // systems (resolves to ::1 IPv6 which fails); force IPv4.
    String ipv4Host = "localhost".equals(host) ? "127.0.0.1" : host;
    ModbusOptions options =
        new ModbusOptions.Builder()
            .sessionMode(sessionMode)
            .opTimeout(Duration.ofMillis(1000))
            .build();
    this.client = ModbusClients.openTcp(ipv4Host, port, unitId, options);
  }

  @Override
  public int[] readHoldingRegisters(int address, int quantity) throws Exception {
    return client.readHoldingRegisters(address, quantity);
  }

  @Override
  public void writeMultipleRegisters(int address, int[] values) throws Exception {
    client.writeMultipleRegisters(address, values);
  }

  @Override
  public void close() throws Exception {
    client.close();
  }
}
