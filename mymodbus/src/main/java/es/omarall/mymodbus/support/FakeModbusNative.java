package es.omarall.mymodbus.support;

import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.nativeport.ModbusNative;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * In-memory test implementation of ModbusNative. Models 65k registers/coils per unit. Useful for
 * testing partitioning, echo-readback, and deadlines without jextract/libmodbus.
 */
public final class FakeModbusNative implements ModbusNative {

  private boolean connected;
  private int unitId = 1;
  private final int[] holding = new int[65536];
  private final int[] input = new int[65536];
  private final boolean[] coils = new boolean[65536];
  private final boolean[] discrete = new boolean[65536];

  public int readHoldingCalls;
  public int readInputCalls;
  public int readCoilsCalls;
  public int readDiscreteCalls;
  public int writeSingleRegCalls;
  public int writeMultipleRegsCalls;
  public int writeSingleCoilCalls;
  public int connectTcpCalls;
  public Duration lastTimeout;
  public ModbusException nextError;
  public final Deque<ModbusException> errorQueue = new ArrayDeque<>();

  public FakeModbusNative presetHolding(int addr, int... values) {
    for (int i = 0; i < values.length; i++) holding[addr + i] = values[i];
    return this;
  }

  public FakeModbusNative presetCoils(int addr, boolean... values) {
    for (int i = 0; i < values.length; i++) coils[addr + i] = values[i];
    return this;
  }

  public FakeModbusNative presetInput(int addr, int... values) {
    for (int i = 0; i < values.length; i++) input[addr + i] = values[i];
    return this;
  }

  public FakeModbusNative presetDiscrete(int addr, boolean... values) {
    for (int i = 0; i < values.length; i++) discrete[addr + i] = values[i];
    return this;
  }

  public boolean isConnected() {
    return connected;
  }

  public void enqueueError(ModbusException... errors) {
    for (ModbusException e : errors) errorQueue.add(e);
  }

  @Override
  public void connectTcp(String host, int port) throws ModbusException {
    connectTcpCalls++;
    maybeThrow();
    connected = true;
  }

  @Override
  public void setUnitId(int unitId) throws ModbusException {
    this.unitId = unitId;
  }

  private void ensureConnected() throws ModbusException {
    if (!connected) throw new ModbusException(ModbusException.Kind.DISCONNECTED, "not connected");
  }

  private void maybeThrow() throws ModbusException {
    ModbusException queued = errorQueue.poll();
    if (queued != null) throw queued;
    ModbusException err = nextError;
    if (err != null) {
      nextError = null;
      throw err;
    }
  }

  @Override
  public int[] readHolding(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    readHoldingCalls++;
    maybeThrow();
    lastTimeout = timeout;
    return Arrays.copyOfRange(holding, addr, addr + qty);
  }

  @Override
  public int[] readInput(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    readInputCalls++;
    maybeThrow();
    lastTimeout = timeout;
    return Arrays.copyOfRange(input, addr, addr + qty);
  }

  @Override
  public boolean[] readCoils(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    readCoilsCalls++;
    maybeThrow();
    lastTimeout = timeout;
    boolean[] out = new boolean[qty];
    for (int i = 0; i < qty; i++) out[i] = coils[addr + i];
    return out;
  }

  @Override
  public boolean[] readDiscreteInputs(int addr, int qty, Duration timeout) throws ModbusException {
    ensureConnected();
    readDiscreteCalls++;
    maybeThrow();
    lastTimeout = timeout;
    boolean[] out = new boolean[qty];
    for (int i = 0; i < qty; i++) out[i] = discrete[addr + i];
    return out;
  }

  @Override
  public void writeSingleRegister(int addr, int value, Duration timeout) throws ModbusException {
    ensureConnected();
    writeSingleRegCalls++;
    maybeThrow();
    lastTimeout = timeout;
    holding[addr] = value & 0xFFFF;
  }

  @Override
  public void writeMultipleRegisters(int addr, int[] values, Duration timeout)
      throws ModbusException {
    ensureConnected();
    writeMultipleRegsCalls++;
    maybeThrow();
    lastTimeout = timeout;
    for (int i = 0; i < values.length; i++) holding[addr + i] = values[i] & 0xFFFF;
  }

  @Override
  public void writeSingleCoil(int addr, boolean value, Duration timeout) throws ModbusException {
    ensureConnected();
    writeSingleCoilCalls++;
    maybeThrow();
    lastTimeout = timeout;
    coils[addr] = value;
  }

  @Override
  public void close() throws ModbusException {
    connected = false;
  }
}
