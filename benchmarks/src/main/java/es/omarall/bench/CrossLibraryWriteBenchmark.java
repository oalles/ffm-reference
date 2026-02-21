package es.omarall.bench;

import es.omarall.bench.adapters.AdapterFactory;
import es.omarall.bench.adapters.BenchModbusClient;
import es.omarall.bench.infra.PymodbusContainer;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

/**
 * Compares writeMultipleRegisters latency across Modbus implementations.
 *
 * <p>Same structure as the read benchmark but exercises the write path.
 */
@BenchmarkMode({Mode.SampleTime, Mode.Throughput})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 3)
@Fork(
    value = 2,
    jvmArgsAppend = {"--enable-preview", "--enable-native-access=ALL-UNNAMED"})
public class CrossLibraryWriteBenchmark {

  @Param({"J2MOD", "MODBUS4J", "MYMODBUS_FFM_VT", "MYMODBUS_FFM_PT"})
  String impl;

  @Param({"1", "32", "125"})
  int quantity;

  private PymodbusContainer container;
  private BenchModbusClient client;
  private int[] payload;

  @Setup(Level.Trial)
  public void setup() throws Exception {
    container = new PymodbusContainer();
    container.start();
    payload = new int[quantity];
    for (int i = 0; i < quantity; i++) {
      payload[i] = i;
    }
    client =
        AdapterFactory.create(
            AdapterFactory.Impl.valueOf(impl), container.getHost(), container.getPort(), 1);
  }

  @TearDown(Level.Trial)
  public void tearDown() throws Exception {
    if (client != null) client.close();
    if (container != null) container.stop();
  }

  @Benchmark
  public void writeRegisters(Blackhole bh) throws Exception {
    client.writeMultipleRegisters(0, payload);
    bh.consume(payload);
  }
}
