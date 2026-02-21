package es.omarall.bench.infra;

import es.omarall.bench.adapters.BenchModbusClient;
import es.omarall.bench.adapters.J2modAdapter;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/**
 * Testcontainers wrapper for a pymodbus TCP server.
 *
 * <p>Launches {@code pymodbus/pymodbus:3.12.0} with a socket-framer server on port 5020. After
 * startup, {@link #seedRegisters(int)} pre-fills holding registers so all benchmark implementations
 * read the same known data.
 */
public class PymodbusContainer extends GenericContainer<PymodbusContainer> {
  private static final String IMAGE = "pymodbus/pymodbus:3.12.0";
  private static final int MODBUS_PORT = 5020;

  public PymodbusContainer() {
    super(IMAGE);
    withExposedPorts(MODBUS_PORT);
    withCommand("--host", "0.0.0.0", "--port", String.valueOf(MODBUS_PORT));
    waitingFor(Wait.forLogMessage(".*Starting pymodbus TCP server.*", 1));
  }

  public String getHost() {
    return super.getHost();
  }

  public int getPort() {
    return getMappedPort(MODBUS_PORT);
  }

  /**
   * Pre-seeds holding registers 0..count-1 with values 0..count-1 using j2mod so all
   * implementations read the same deterministic data.
   */
  public void seedRegisters(int count) throws Exception {
    try (BenchModbusClient seeder = new J2modAdapter(getHost(), getPort(), 1)) {
      int[] values = new int[count];
      for (int i = 0; i < count; i++) {
        values[i] = i;
      }
      // Write in chunks of 123 (Modbus PDU limit: 253 - 6 header bytes = 247 / 2 = 123)
      int offset = 0;
      while (offset < values.length) {
        int take = Math.min(123, values.length - offset);
        int[] chunk = new int[take];
        System.arraycopy(values, offset, chunk, 0, take);
        seeder.writeMultipleRegisters(offset, chunk);
        offset += take;
      }
    }
  }
}
