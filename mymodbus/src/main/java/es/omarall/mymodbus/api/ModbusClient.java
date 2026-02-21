package es.omarall.mymodbus.api;

/**
 * High-level API for Modbus operations.
 *
 * <p>Intended implementation: native backend via jextract (libmodbus). This interface is stable;
 * sessions will enforce the 1:1 rule (one in-flight request per connection).
 */
public interface ModbusClient extends AutoCloseable {

  // --- Reads ---
  int[] readHoldingRegisters(int address, int quantity) throws ModbusException;

  int[] readInputRegisters(int address, int quantity) throws ModbusException;

  boolean[] readCoils(int address, int quantity) throws ModbusException;

  boolean[] readDiscreteInputs(int address, int quantity) throws ModbusException;

  // --- Writes ---
  void writeSingleRegister(int address, int value) throws ModbusException;

  void writeMultipleRegisters(int startAddress, int[] values) throws ModbusException;

  void writeSingleCoil(int address, boolean value) throws ModbusException;

  @Override
  void close() throws ModbusException;
}
