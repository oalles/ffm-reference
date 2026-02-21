package es.omarall.bench.adapters;

/** Minimal Modbus client interface for benchmarking. */
public interface BenchModbusClient extends AutoCloseable {
  int[] readHoldingRegisters(int address, int quantity) throws Exception;

  void writeMultipleRegisters(int address, int[] values) throws Exception;

  @Override
  void close() throws Exception;
}
