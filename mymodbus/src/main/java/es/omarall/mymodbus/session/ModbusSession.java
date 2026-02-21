package es.omarall.mymodbus.session;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.concurrency.Deadlines;
import es.omarall.mymodbus.nativeport.ModbusNative;
import es.omarall.mymodbus.observability.ModbusMetrics;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/** Manages a Modbus session (1 connection <-> 1 in-flight request). */
public final class ModbusSession implements AutoCloseable, ModbusClient {
  private static final int MAX_COILS_PER_READ = 2000;

  private final ModbusOptions options;
  private final ReentrantLock lock = new ReentrantLock(true);
  private final ExecutorService platformExecutor; // null if VT-session
  private final ModbusNative nativeApi;
  private final CircuitBreaker circuitBreaker;
  private final String host;
  private final int port;
  private final int unitId;

  public ModbusSession(
      ModbusOptions options, ModbusNative nativeApi, String host, int port, int unitId)
      throws ModbusException {
    this.options = Objects.requireNonNull(options, "options");
    this.nativeApi = Objects.requireNonNull(nativeApi, "nativeApi");
    this.host = Objects.requireNonNull(host, "host");
    this.port = port;
    this.unitId = unitId;
    this.circuitBreaker = new CircuitBreaker(options.cbFailureThreshold, options.cbResetTimeout);
    this.platformExecutor =
        options.sessionMode == ModbusOptions.SessionMode.PLATFORM_THREAD
            ? Executors.newSingleThreadExecutor(
                r -> {
                  Thread t = new Thread(r, "mymodbus-pt-session");
                  t.setDaemon(true);
                  return t;
                })
            : null;
    try {
      nativeApi.connectTcp(host, port);
      try {
        nativeApi.setUnitId(unitId);
      } catch (ModbusException e) {
        nativeApi.close();
        throw e;
      }
    } catch (ModbusException e) {
      if (platformExecutor != null) platformExecutor.shutdownNow();
      throw e;
    }
  }

  // --- Chunked read helpers ---

  @FunctionalInterface
  private interface ChunkReader<T> {
    T read(int addr, int qty, Duration timeout) throws ModbusException;
  }

  @FunctionalInterface
  private interface ChunkMerger<T> {
    T merge(List<T> parts, int totalQty);
  }

  private <T> T chunkedRead(
      String op, int addr, int qty, int chunkSize, ChunkReader<T> reader, ChunkMerger<T> merger)
      throws ModbusException {
    validateAddrQty(addr, qty);
    if (qty <= chunkSize) {
      return invoke(op, () -> reader.read(addr, qty, timeout()));
    }
    List<T> parts = new ArrayList<>();
    for (int chunkAddr = addr, left = qty; left > 0; ) {
      int take = Math.min(left, chunkSize);
      final int ca = chunkAddr, ct = take;
      parts.add(invoke(op, () -> reader.read(ca, ct, timeout())));
      chunkAddr += take;
      left -= take;
    }
    return merger.merge(parts, qty);
  }

  private static int[] mergeIntArrays(List<int[]> parts, int totalLen) {
    int[] out = new int[totalLen];
    int ofs = 0;
    for (int[] p : parts) {
      System.arraycopy(p, 0, out, ofs, p.length);
      ofs += p.length;
    }
    return out;
  }

  private static boolean[] mergeBoolArrays(List<boolean[]> parts, int totalLen) {
    boolean[] out = new boolean[totalLen];
    int ofs = 0;
    for (boolean[] p : parts) {
      System.arraycopy(p, 0, out, ofs, p.length);
      ofs += p.length;
    }
    return out;
  }

  // --- high-level operations (blocking) ---

  @Override
  public int[] readHoldingRegisters(int addr, int qty) throws ModbusException {
    return chunkedRead(
        "readHolding",
        addr,
        qty,
        options.maxReadRegs,
        nativeApi::readHolding,
        ModbusSession::mergeIntArrays);
  }

  @Override
  public int[] readInputRegisters(int addr, int qty) throws ModbusException {
    return chunkedRead(
        "readInput",
        addr,
        qty,
        options.maxReadRegs,
        nativeApi::readInput,
        ModbusSession::mergeIntArrays);
  }

  @Override
  public boolean[] readCoils(int addr, int qty) throws ModbusException {
    return chunkedRead(
        "readCoils",
        addr,
        qty,
        MAX_COILS_PER_READ,
        nativeApi::readCoils,
        ModbusSession::mergeBoolArrays);
  }

  @Override
  public boolean[] readDiscreteInputs(int addr, int qty) throws ModbusException {
    return chunkedRead(
        "readDiscreteInputs",
        addr,
        qty,
        MAX_COILS_PER_READ,
        nativeApi::readDiscreteInputs,
        ModbusSession::mergeBoolArrays);
  }

  @Override
  public void writeSingleRegister(int addr, int value) throws ModbusException {
    validateAddrQty(addr, 1);
    invokeVoid("writeSingleRegister", () -> nativeApi.writeSingleRegister(addr, value, timeout()));
    if (options.echoReadbackOnWrite) {
      int echo = readHoldingRegisters(addr, 1)[0] & 0xFFFF;
      if (echo != (value & 0xFFFF)) {
        throw new ModbusException(
            ModbusException.Kind.INTERNAL, "Echo readback mismatch: " + echo + " != " + value);
      }
    }
  }

  @Override
  public void writeMultipleRegisters(int addr, int[] values) throws ModbusException {
    if (addr < 0) throw new IllegalArgumentException("address must be >= 0");
    if (values == null || values.length <= 0)
      throw new IllegalArgumentException("values must be non-empty");
    if (values.length <= options.maxReadRegs) {
      invokeVoid(
          "writeMultipleRegisters",
          () -> nativeApi.writeMultipleRegisters(addr, values, timeout()));
      return;
    }
    int offset = 0;
    while (offset < values.length) {
      int take = Math.min(options.maxReadRegs, values.length - offset);
      int[] slice = new int[take];
      System.arraycopy(values, offset, slice, 0, take);
      int a = addr + offset;
      invokeVoid(
          "writeMultipleRegisters", () -> nativeApi.writeMultipleRegisters(a, slice, timeout()));
      offset += take;
    }
  }

  @Override
  public void writeSingleCoil(int addr, boolean value) throws ModbusException {
    validateAddrQty(addr, 1);
    invokeVoid("writeSingleCoil", () -> nativeApi.writeSingleCoil(addr, value, timeout()));
    if (options.echoReadbackOnWrite) {
      boolean echo = readCoils(addr, 1)[0];
      if (echo != value) {
        throw new ModbusException(ModbusException.Kind.INTERNAL, "Echo readback mismatch coil");
      }
    }
  }

  private Duration timeout() throws ModbusException {
    if (Deadlines.DEADLINE.isBound()) {
      var remaining = Deadlines.DEADLINE.get().remaining();
      if (remaining.isZero()) {
        throw new ModbusException(ModbusException.Kind.IO_TIMEOUT, "deadline expired");
      }
      return remaining;
    }
    return options.opTimeout;
  }

  private <T> T invoke(String op, Callable<T> c) throws ModbusException {
    circuitBreaker.acquirePermission();
    long start = System.nanoTime();
    ModbusMetrics.inflightInc();
    try {
      ModbusException lastError = null;
      for (int attempt = 0; attempt <= options.maxRetries; attempt++) {
        if (attempt > 0) {
          if (lastError.kind() == ModbusException.Kind.DISCONNECTED) {
            try {
              reconnect();
            } catch (ModbusException re) {
              circuitBreaker.recordResult(true);
              throw re;
            }
          }
          ModbusMetrics.recordRetry(op);
          long backoffMs = calculateBackoff(attempt - 1);
          if (!hasTimeForRetry(backoffMs)) {
            circuitBreaker.recordResult(true);
            ModbusMetrics.recordError(op, lastError.kind().name());
            throw lastError;
          }
          try {
            Thread.sleep(backoffMs);
          } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new ModbusException(
                ModbusException.Kind.CANCELED, "interrupted during backoff", ie);
          }
        }
        lock.lock();
        try {
          T result;
          if (platformExecutor != null) {
            try {
              result = platformExecutor.submit(c).get();
            } catch (ExecutionException e) {
              if (e.getCause() instanceof ModbusException me) throw me;
              throw new ModbusException(ModbusException.Kind.INTERNAL, "exec error", e.getCause());
            } catch (InterruptedException ie) {
              Thread.currentThread().interrupt();
              throw new ModbusException(ModbusException.Kind.CANCELED, "interrupted", ie);
            }
          } else {
            result = c.call();
          }
          circuitBreaker.recordResult(false);
          return result;
        } catch (ModbusException e) {
          if (!isRetryable(e.kind()) || attempt == options.maxRetries) {
            if (isRetryable(e.kind())) {
              circuitBreaker.recordResult(true);
            }
            ModbusMetrics.recordError(op, e.kind().name());
            throw e;
          }
          lastError = e;
        } catch (Exception e) {
          ModbusMetrics.recordError(op, "INTERNAL");
          throw new ModbusException(ModbusException.Kind.INTERNAL, "unexpected", e);
        } finally {
          lock.unlock();
        }
      }
      throw new AssertionError("unreachable");
    } finally {
      ModbusMetrics.recordLatency(op, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
      ModbusMetrics.inflightDec();
    }
  }

  private static boolean isRetryable(ModbusException.Kind kind) {
    return kind == ModbusException.Kind.IO_TIMEOUT
        || kind == ModbusException.Kind.IO_ERROR
        || kind == ModbusException.Kind.DISCONNECTED;
  }

  private long calculateBackoff(int retryNumber) {
    long base = options.initialBackoff.toMillis();
    long backoff = (long) (base * Math.pow(options.backoffMultiplier, retryNumber));
    return Math.min(backoff, options.maxBackoff.toMillis());
  }

  private boolean hasTimeForRetry(long backoffMs) {
    if (!Deadlines.DEADLINE.isBound()) return true;
    long remainingMs = Deadlines.DEADLINE.get().remaining().toMillis();
    return remainingMs > backoffMs + options.opTimeout.toMillis();
  }

  private void reconnect() throws ModbusException {
    try {
      nativeApi.close();
    } catch (ModbusException ignored) {
    }
    try {
      nativeApi.connectTcp(host, port);
      try {
        nativeApi.setUnitId(unitId);
      } catch (ModbusException e) {
        nativeApi.close();
        throw e;
      }
      ModbusMetrics.recordReconnection();
    } catch (ModbusException e) {
      throw new ModbusException(
          ModbusException.Kind.DISCONNECTED, "reconnect to " + host + ":" + port + " failed", e);
    }
  }

  @FunctionalInterface
  private interface ThrowingRunnable {
    void run() throws Exception;
  }

  private void invokeVoid(String op, ThrowingRunnable r) throws ModbusException {
    invoke(
        op,
        () -> {
          r.run();
          return null;
        });
  }

  @Override
  public void close() throws ModbusException {
    lock.lock();
    try {
      nativeApi.close();
      if (platformExecutor != null) platformExecutor.shutdownNow();
    } finally {
      lock.unlock();
    }
  }

  private static void validateAddrQty(int address, int quantity) {
    if (address < 0) throw new IllegalArgumentException("address must be >= 0");
    if (quantity <= 0) throw new IllegalArgumentException("quantity must be > 0");
  }
}
