package es.omarall.mymodbus.nativeport;

import static java.lang.foreign.ValueLayout.*;

import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.api.ModbusException.Kind;
import es.omarall.mymodbus.nativeport.libmodbus.modbus_h;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.time.Duration;

/**
 * FFM-based implementation of {@link ModbusNative} using jextract-generated bindings for libmodbus.
 *
 * <p>Uses JDK 25 FFM API with {@link Arena#ofConfined()} for memory management.
 *
 * <p><strong>Thread safety:</strong> This class is <em>not</em> thread-safe. Callers must provide
 * external synchronization (e.g., via {@code ModbusSession}'s {@code ReentrantLock}) when accessing
 * an instance from multiple threads.
 */
public final class LibModbusJextract implements ModbusNative, AutoCloseable {

  private static final System.Logger LOG = System.getLogger(LibModbusJextract.class.getName());
  private static final MethodHandle ERRNO_LOCATION = createErrnoLocationHandle();

  private static MethodHandle createErrnoLocationHandle() {
    var linker = Linker.nativeLinker();
    return linker.downcallHandle(
        linker.defaultLookup().findOrThrow("__errno_location"), FunctionDescriptor.of(ADDRESS));
  }

  private Arena arena;
  private MemorySegment ctx; // modbus_t* pointer

  @Override
  public void connectTcp(String host, int port) throws ModbusException {
    Arena newArena = Arena.ofConfined();
    try {
      MemorySegment hostStr = newArena.allocateFrom(host);
      MemorySegment newCtx = modbus_h.modbus_new_tcp(hostStr, port);
      if (newCtx.equals(MemorySegment.NULL)) {
        throw new ModbusException(Kind.IO_ERROR, "modbus_new_tcp failed for " + host + ":" + port);
      }
      int rc = modbus_h.modbus_connect(newCtx);
      if (rc == -1) {
        ModbusException ex = mapNativeError("modbus_connect");
        modbus_h.modbus_free(newCtx);
        throw ex;
      }
      this.arena = newArena;
      this.ctx = newCtx;
      newArena = null; // prevent closing in finally
    } finally {
      if (newArena != null) newArena.close();
    }
  }

  @Override
  public void setUnitId(int unitId) throws ModbusException {
    ensureConnected();
    int rc = modbus_h.modbus_set_slave(ctx, unitId);
    if (rc == -1) {
      throw mapNativeError("modbus_set_slave");
    }
  }

  @Override
  public int[] readHolding(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    setResponseTimeout(timeout);
    try (Arena local = Arena.ofConfined()) {
      MemorySegment buf = local.allocate(JAVA_SHORT, qty);
      int rc = modbus_h.modbus_read_registers(ctx, addr, qty, buf);
      if (rc == -1) throw mapNativeError("modbus_read_registers");
      return copyRegisters(buf, rc);
    }
  }

  @Override
  public int[] readInput(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    setResponseTimeout(timeout);
    try (Arena local = Arena.ofConfined()) {
      MemorySegment buf = local.allocate(JAVA_SHORT, qty);
      int rc = modbus_h.modbus_read_input_registers(ctx, addr, qty, buf);
      if (rc == -1) throw mapNativeError("modbus_read_input_registers");
      return copyRegisters(buf, rc);
    }
  }

  @Override
  public boolean[] readCoils(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    setResponseTimeout(timeout);
    try (Arena local = Arena.ofConfined()) {
      MemorySegment buf = local.allocate(JAVA_BYTE, qty);
      int rc = modbus_h.modbus_read_bits(ctx, addr, qty, buf);
      if (rc == -1) throw mapNativeError("modbus_read_bits");
      return copyBits(buf, rc);
    }
  }

  @Override
  public boolean[] readDiscreteInputs(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    setResponseTimeout(timeout);
    try (Arena local = Arena.ofConfined()) {
      MemorySegment buf = local.allocate(JAVA_BYTE, qty);
      int rc = modbus_h.modbus_read_input_bits(ctx, addr, qty, buf);
      if (rc == -1) throw mapNativeError("modbus_read_input_bits");
      return copyBits(buf, rc);
    }
  }

  @Override
  public void writeSingleRegister(int addr, int value, Duration timeout) throws ModbusException {
    ensureConnected();
    setResponseTimeout(timeout);
    int rc = modbus_h.modbus_write_register(ctx, addr, (short) (value & 0xFFFF));
    if (rc == -1) throw mapNativeError("modbus_write_register");
  }

  @Override
  public void writeMultipleRegisters(int addr, int[] values, Duration timeout)
      throws ModbusException {
    ensureConnected();
    setResponseTimeout(timeout);
    try (Arena local = Arena.ofConfined()) {
      short[] shorts = new short[values.length];
      for (int i = 0; i < values.length; i++) shorts[i] = (short) (values[i] & 0xFFFF);
      MemorySegment buf = local.allocateFrom(JAVA_SHORT, shorts);
      int rc = modbus_h.modbus_write_registers(ctx, addr, values.length, buf);
      if (rc == -1) throw mapNativeError("modbus_write_registers");
    }
  }

  @Override
  public void writeSingleCoil(int addr, boolean value, Duration timeout) throws ModbusException {
    ensureConnected();
    setResponseTimeout(timeout);
    int rc = modbus_h.modbus_write_bit(ctx, addr, value ? modbus_h.TRUE() : modbus_h.FALSE());
    if (rc == -1) throw mapNativeError("modbus_write_bit");
  }

  @Override
  public void close() throws ModbusException {
    if (arena == null) return; // already closed
    try {
      if (ctx != null && !ctx.equals(MemorySegment.NULL)) {
        modbus_h.modbus_close(ctx);
        modbus_h.modbus_free(ctx);
      }
    } finally {
      try {
        arena.close();
      } finally {
        arena = null;
        ctx = null;
      }
    }
  }

  // --- private helpers ---

  private void ensureConnected() throws ModbusException {
    if (ctx == null || ctx.equals(MemorySegment.NULL)) {
      throw new ModbusException(Kind.DISCONNECTED, "not connected");
    }
  }

  private void setResponseTimeout(Duration timeout) throws ModbusException {
    int sec = (int) timeout.getSeconds();
    int usec = (int) (timeout.toNanosPart() / 1_000);
    int rc = modbus_h.modbus_set_response_timeout(ctx, sec, usec);
    if (rc == -1) throw mapNativeError("modbus_set_response_timeout");
  }

  private ModbusException mapNativeError(String op) {
    int errnum = captureErrno();
    String msg = readStrerror(errnum);

    // libmodbus protocol exceptions (errno >= MODBUS_ENOBASE)
    int enobase = modbus_h.MODBUS_ENOBASE();
    if (errnum >= enobase && errnum < enobase + modbus_h.MODBUS_EXCEPTION_MAX()) {
      int exceptionCode = errnum - enobase;
      return new ModbusException(exceptionCode, op + ": " + msg);
    }

    // libmodbus internal errors
    if (errnum == modbus_h.EMBBADCRC()
        || errnum == modbus_h.EMBBADDATA()
        || errnum == modbus_h.EMBBADEXC()
        || errnum == modbus_h.EMBUNKEXC()
        || errnum == modbus_h.EMBMDATA()
        || errnum == modbus_h.EMBBADSLAVE()) {
      return new ModbusException(Kind.IO_ERROR, op + ": " + msg);
    }

    // POSIX errno mapping
    return switch (errnum) {
      case 110 /* ETIMEDOUT */ -> new ModbusException(Kind.IO_TIMEOUT, op + ": " + msg);
      case 104 /* ECONNRESET */, 32 /* EPIPE */, 107 /* ENOTCONN */ ->
          new ModbusException(Kind.DISCONNECTED, op + ": " + msg);
      case 111 /* ECONNREFUSED */ -> new ModbusException(Kind.DISCONNECTED, op + ": " + msg);
      default -> new ModbusException(Kind.IO_ERROR, op + ": " + msg + " (errno=" + errnum + ")");
    };
  }

  private static int captureErrno() {
    try {
      MemorySegment ptr = (MemorySegment) ERRNO_LOCATION.invokeExact();
      if (ptr.equals(MemorySegment.NULL)) return -1;
      return ptr.reinterpret(JAVA_INT.byteSize()).get(JAVA_INT, 0);
    } catch (Throwable t) {
      LOG.log(System.Logger.Level.WARNING, "Failed to capture errno", t);
      return -1;
    }
  }

  // modbus_strerror returns pointers to static string literals, so 256 bytes is safe.
  private static String readStrerror(int errnum) {
    MemorySegment msgPtr = modbus_h.modbus_strerror(errnum);
    if (msgPtr.equals(MemorySegment.NULL)) return "unknown error";
    return msgPtr.reinterpret(256).getString(0);
  }

  private static int[] copyRegisters(MemorySegment buf, int count) {
    short[] raw = buf.asSlice(0, (long) count * JAVA_SHORT.byteSize()).toArray(JAVA_SHORT);
    int[] result = new int[count];
    for (int i = 0; i < count; i++) result[i] = Short.toUnsignedInt(raw[i]);
    return result;
  }

  private static boolean[] copyBits(MemorySegment buf, int count) {
    if (count < 0 || count > buf.byteSize()) {
      throw new IllegalStateException(
          "copyBits: invalid count=" + count + ", bufSize=" + buf.byteSize());
    }
    byte[] raw = buf.asSlice(0, count).toArray(JAVA_BYTE);
    boolean[] result = new boolean[count];
    for (int i = 0; i < count; i++) result[i] = raw[i] != 0;
    return result;
  }
}
