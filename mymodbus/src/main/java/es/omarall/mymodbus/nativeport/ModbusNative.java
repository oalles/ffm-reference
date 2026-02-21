package es.omarall.mymodbus.nativeport;

import es.omarall.mymodbus.api.ModbusException;
import java.time.Duration;

/**
 * Native backend abstraction. Allows injecting a jextract-based implementation (libmodbus) or test
 * doubles for testing/benchmarks.
 */
public interface ModbusNative extends AutoCloseable {
  void connectTcp(String host, int port) throws ModbusException;

  void setUnitId(int unitId) throws ModbusException;

  int[] readHolding(int addr, int qty, Duration timeout) throws ModbusException;

  int[] readInput(int addr, int qty, Duration timeout) throws ModbusException;

  boolean[] readCoils(int addr, int qty, Duration timeout) throws ModbusException;

  boolean[] readDiscreteInputs(int addr, int qty, Duration timeout) throws ModbusException;

  void writeSingleRegister(int addr, int value, Duration timeout) throws ModbusException;

  void writeMultipleRegisters(int addr, int[] values, Duration timeout) throws ModbusException;

  void writeSingleCoil(int addr, boolean value, Duration timeout) throws ModbusException;

  @Override
  void close() throws ModbusException;
}
