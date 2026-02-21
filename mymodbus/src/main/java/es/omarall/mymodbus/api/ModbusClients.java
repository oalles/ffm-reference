package es.omarall.mymodbus.api;

import es.omarall.mymodbus.nativeport.LibModbusJextract;
import es.omarall.mymodbus.nativeport.ModbusNative;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.session.PooledModbusClient;
import java.util.ArrayList;
import java.util.List;

/** Factory for building Modbus clients. */
public final class ModbusClients {

  private ModbusClients() {}

  /** Opens a Modbus TCP session using the jextract/libmodbus native backend. */
  public static ModbusClient openTcp(String host, int port, int unitId, ModbusOptions options)
      throws ModbusException {
    ModbusNative nat = new LibModbusJextract();
    return new ModbusSession(options, nat, host, port, unitId);
  }

  public static ModbusClient openTcp(String host, int port, int unitId) throws ModbusException {
    return openTcp(host, port, unitId, new ModbusOptions.Builder().build());
  }

  /** Overload for injecting a custom native backend (e.g. for testing). */
  public static ModbusClient openTcp(
      ModbusNative nativeBackend, String host, int port, int unitId, ModbusOptions options)
      throws ModbusException {
    return new ModbusSession(options, nativeBackend, host, port, unitId);
  }

  /**
   * Opens a pooled Modbus TCP client with {@code poolSize} connections for fan-out reads.
   *
   * @param poolSize number of concurrent sessions; if 1, returns a plain {@link ModbusSession}
   * @throws IllegalArgumentException if poolSize <= 0
   */
  public static ModbusClient openTcpPool(
      String host, int port, int unitId, ModbusOptions options, int poolSize)
      throws ModbusException {
    if (poolSize <= 0) throw new IllegalArgumentException("poolSize must be > 0");
    if (poolSize == 1) return openTcp(host, port, unitId, options);
    List<ModbusNative> backends = new ArrayList<>(poolSize);
    for (int i = 0; i < poolSize; i++) {
      backends.add(new LibModbusJextract());
    }
    return new PooledModbusClient(options, backends, host, port, unitId);
  }

  /** Overload for injecting custom native backends (e.g. for testing). */
  public static ModbusClient openTcpPool(
      List<ModbusNative> nativeBackends, String host, int port, int unitId, ModbusOptions options)
      throws ModbusException {
    if (nativeBackends == null || nativeBackends.isEmpty()) {
      throw new IllegalArgumentException("nativeBackends must be non-empty");
    }
    if (nativeBackends.size() == 1) {
      return openTcp(nativeBackends.getFirst(), host, port, unitId, options);
    }
    return new PooledModbusClient(options, nativeBackends, host, port, unitId);
  }
}
