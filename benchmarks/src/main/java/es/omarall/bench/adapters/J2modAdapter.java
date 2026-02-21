package es.omarall.bench.adapters;

import com.ghgande.j2mod.modbus.facade.ModbusTCPMaster;
import com.ghgande.j2mod.modbus.procimg.Register;
import com.ghgande.j2mod.modbus.procimg.SimpleRegister;

/** Wraps j2mod's ModbusTCPMaster behind BenchModbusClient. */
public final class J2modAdapter implements BenchModbusClient {
  private final ModbusTCPMaster master;
  private final int unitId;

  public J2modAdapter(String host, int port, int unitId) throws Exception {
    this.unitId = unitId;
    this.master = new ModbusTCPMaster(host, port);
    master.setTimeout(1000);
    master.setRetries(0);
    master.connect();
  }

  @Override
  public int[] readHoldingRegisters(int address, int quantity) throws Exception {
    Register[] regs = master.readMultipleRegisters(unitId, address, quantity);
    int[] result = new int[regs.length];
    for (int i = 0; i < regs.length; i++) {
      result[i] = regs[i].toUnsignedShort();
    }
    return result;
  }

  @Override
  public void writeMultipleRegisters(int address, int[] values) throws Exception {
    Register[] regs = new Register[values.length];
    for (int i = 0; i < values.length; i++) {
      regs[i] = new SimpleRegister(values[i]);
    }
    master.writeMultipleRegisters(unitId, address, regs);
  }

  @Override
  public void close() throws Exception {
    master.disconnect();
  }
}
