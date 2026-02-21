package es.omarall.mymodbus.session;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.nativeport.ModbusNative;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pooled Modbus client that distributes partitioned reads across N {@link ModbusSession} instances
 * using {@link StructuredTaskScope} for fan-out. Writes and small reads use round-robin delegation.
 *
 * <p>Each session manages its own connection, retries, circuit breaker, and deadlines. This class
 * only handles orchestration.
 */
public final class PooledModbusClient implements ModbusClient {

  private static final int MAX_COILS_PER_READ = 2000;

  private final List<ModbusSession> sessions;
  private final ModbusOptions options;
  private final AtomicInteger roundRobin = new AtomicInteger();

  /**
   * Creates a pooled client with {@code nativeBackends.size()} sessions.
   *
   * @throws ModbusException if any session fails to connect (previously connected sessions are
   *     closed)
   */
  public PooledModbusClient(
      ModbusOptions options, List<ModbusNative> nativeBackends, String host, int port, int unitId)
      throws ModbusException {
    if (nativeBackends.isEmpty()) {
      throw new IllegalArgumentException("nativeBackends must be non-empty");
    }
    this.options = options;
    this.sessions = new ArrayList<>(nativeBackends.size());
    try {
      for (ModbusNative nat : nativeBackends) {
        sessions.add(new ModbusSession(options, nat, host, port, unitId));
      }
    } catch (ModbusException e) {
      closeQuietly(sessions);
      throw e;
    }
  }

  private ModbusSession nextSession() {
    int idx = Math.floorMod(roundRobin.getAndIncrement(), sessions.size());
    return sessions.get(idx);
  }

  // --- Reads ---

  @Override
  public int[] readHoldingRegisters(int addr, int qty) throws ModbusException {
    validateAddrQty(addr, qty);
    if (qty <= options.maxReadRegs) {
      return nextSession().readHoldingRegisters(addr, qty);
    }
    return fanOutIntReads(addr, qty, options.maxReadRegs, ModbusSession::readHoldingRegisters);
  }

  @Override
  public int[] readInputRegisters(int addr, int qty) throws ModbusException {
    validateAddrQty(addr, qty);
    if (qty <= options.maxReadRegs) {
      return nextSession().readInputRegisters(addr, qty);
    }
    return fanOutIntReads(addr, qty, options.maxReadRegs, ModbusSession::readInputRegisters);
  }

  @Override
  public boolean[] readCoils(int addr, int qty) throws ModbusException {
    validateAddrQty(addr, qty);
    if (qty <= MAX_COILS_PER_READ) {
      return nextSession().readCoils(addr, qty);
    }
    return fanOutBoolReads(addr, qty, MAX_COILS_PER_READ, ModbusSession::readCoils);
  }

  @Override
  public boolean[] readDiscreteInputs(int addr, int qty) throws ModbusException {
    validateAddrQty(addr, qty);
    if (qty <= MAX_COILS_PER_READ) {
      return nextSession().readDiscreteInputs(addr, qty);
    }
    return fanOutBoolReads(addr, qty, MAX_COILS_PER_READ, ModbusSession::readDiscreteInputs);
  }

  // --- Writes (round-robin, no fan-out) ---

  @Override
  public void writeSingleRegister(int addr, int value) throws ModbusException {
    nextSession().writeSingleRegister(addr, value);
  }

  @Override
  public void writeMultipleRegisters(int addr, int[] values) throws ModbusException {
    nextSession().writeMultipleRegisters(addr, values);
  }

  @Override
  public void writeSingleCoil(int addr, boolean value) throws ModbusException {
    nextSession().writeSingleCoil(addr, value);
  }

  // --- Lifecycle ---

  @Override
  public void close() throws ModbusException {
    ModbusException first = null;
    for (ModbusSession s : sessions) {
      try {
        s.close();
      } catch (ModbusException e) {
        if (first == null) first = e;
        else first.addSuppressed(e);
      }
    }
    if (first != null) throw first;
  }

  // --- Fan-out internals ---

  @FunctionalInterface
  private interface IntReadOp {
    int[] read(ModbusSession session, int addr, int qty) throws ModbusException;
  }

  @FunctionalInterface
  private interface BoolReadOp {
    boolean[] read(ModbusSession session, int addr, int qty) throws ModbusException;
  }

  private int[] fanOutIntReads(int startAddr, int totalQty, int chunkSize, IntReadOp op)
      throws ModbusException {
    List<Partition> partitions = partition(startAddr, totalQty, chunkSize);
    try (var scope = StructuredTaskScope.open()) {
      @SuppressWarnings("unchecked")
      Subtask<int[]>[] subtasks = new Subtask[partitions.size()];
      for (int i = 0; i < partitions.size(); i++) {
        Partition p = partitions.get(i);
        ModbusSession session = sessions.get(i % sessions.size());
        subtasks[i] = scope.fork(() -> op.read(session, p.addr, p.qty));
      }
      scope.join();
      int[] result = new int[totalQty];
      int offset = 0;
      for (Subtask<int[]> st : subtasks) {
        int[] chunk = st.get();
        System.arraycopy(chunk, 0, result, offset, chunk.length);
        offset += chunk.length;
      }
      return result;
    } catch (StructuredTaskScope.FailedException e) {
      throw unwrapFanOutFailure(e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ModbusException(ModbusException.Kind.CANCELED, "fan-out interrupted", e);
    }
  }

  private boolean[] fanOutBoolReads(int startAddr, int totalQty, int chunkSize, BoolReadOp op)
      throws ModbusException {
    List<Partition> partitions = partition(startAddr, totalQty, chunkSize);
    try (var scope = StructuredTaskScope.open()) {
      @SuppressWarnings("unchecked")
      Subtask<boolean[]>[] subtasks = new Subtask[partitions.size()];
      for (int i = 0; i < partitions.size(); i++) {
        Partition p = partitions.get(i);
        ModbusSession session = sessions.get(i % sessions.size());
        subtasks[i] = scope.fork(() -> op.read(session, p.addr, p.qty));
      }
      scope.join();
      boolean[] result = new boolean[totalQty];
      int offset = 0;
      for (Subtask<boolean[]> st : subtasks) {
        boolean[] chunk = st.get();
        System.arraycopy(chunk, 0, result, offset, chunk.length);
        offset += chunk.length;
      }
      return result;
    } catch (StructuredTaskScope.FailedException e) {
      throw unwrapFanOutFailure(e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ModbusException(ModbusException.Kind.CANCELED, "fan-out interrupted", e);
    }
  }

  private static ModbusException unwrapFanOutFailure(StructuredTaskScope.FailedException e) {
    if (e.getCause() instanceof ModbusException me) return me;
    return new ModbusException(ModbusException.Kind.INTERNAL, "fan-out failed", e.getCause());
  }

  private record Partition(int addr, int qty) {}

  private static List<Partition> partition(int startAddr, int totalQty, int chunkSize) {
    List<Partition> parts = new ArrayList<>();
    for (int a = startAddr, left = totalQty; left > 0; ) {
      int take = Math.min(left, chunkSize);
      parts.add(new Partition(a, take));
      a += take;
      left -= take;
    }
    return parts;
  }

  private static void closeQuietly(List<ModbusSession> sessions) {
    for (ModbusSession s : sessions) {
      try {
        s.close();
      } catch (ModbusException ignored) {
      }
    }
  }

  private static void validateAddrQty(int address, int quantity) {
    if (address < 0) throw new IllegalArgumentException("address must be >= 0");
    if (quantity <= 0) throw new IllegalArgumentException("quantity must be > 0");
  }
}
