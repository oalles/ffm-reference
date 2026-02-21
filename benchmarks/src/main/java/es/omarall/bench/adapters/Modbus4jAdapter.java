package es.omarall.bench.adapters;

import com.serotonin.modbus4j.ModbusFactory;
import com.serotonin.modbus4j.ModbusMaster;
import com.serotonin.modbus4j.ip.IpParameters;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersRequest;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersResponse;
import com.serotonin.modbus4j.msg.WriteRegistersRequest;

/** Wraps modbus4j's ModbusMaster behind BenchModbusClient. */
public final class Modbus4jAdapter implements BenchModbusClient {
  private final ModbusMaster master;
  private final int unitId;

  public Modbus4jAdapter(String host, int port, int unitId) throws Exception {
    this.unitId = unitId;
    IpParameters params = new IpParameters();
    params.setHost(host);
    params.setPort(port);
    params.setEncapsulated(false);
    ModbusFactory factory = new ModbusFactory();
    this.master = factory.createTcpMaster(params, true);
    master.setTimeout(1000);
    master.setRetries(0);
    master.init();
  }

  @Override
  public int[] readHoldingRegisters(int address, int quantity) throws Exception {
    ReadHoldingRegistersRequest request =
        new ReadHoldingRegistersRequest(unitId, address, quantity);
    ReadHoldingRegistersResponse response = (ReadHoldingRegistersResponse) master.send(request);
    if (response.isException()) {
      throw new Exception("Modbus4j exception: " + response.getExceptionCode());
    }
    short[] data = response.getShortData();
    int[] result = new int[data.length];
    for (int i = 0; i < data.length; i++) {
      result[i] = data[i] & 0xFFFF;
    }
    return result;
  }

  @Override
  public void writeMultipleRegisters(int address, int[] values) throws Exception {
    short[] data = new short[values.length];
    for (int i = 0; i < values.length; i++) {
      data[i] = (short) values[i];
    }
    WriteRegistersRequest request = new WriteRegistersRequest(unitId, address, data);
    var response = master.send(request);
    if (response.isException()) {
      throw new Exception("Modbus4j exception: " + response.getExceptionCode());
    }
  }

  @Override
  public void close() throws Exception {
    master.destroy();
  }
}
