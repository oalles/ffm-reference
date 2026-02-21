package es.omarall.bench;

import es.omarall.bench.adapters.AdapterFactory;
import es.omarall.bench.adapters.BenchModbusClient;
import es.omarall.bench.infra.PymodbusContainer;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

/**
 * Compares readHoldingRegisters latency across Modbus implementations.
 *
 * <p>Launches a pymodbus Testcontainer, pre-seeds registers, and measures per-call latency
 * distribution (p50/p90/p99) for each library and payload size.
 */
@BenchmarkMode({Mode.SampleTime, Mode.Throughput})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 3)
@Fork(
    value = 2,
    jvmArgsAppend = {"--enable-preview", "--enable-native-access=ALL-UNNAMED"})
public class CrossLibraryReadBenchmark {

  @Param({"J2MOD", "MODBUS4J", "MYMODBUS_FFM_VT", "MYMODBUS_FFM_PT"})
  String impl;

  @Param({"1", "32", "125"})
  int quantity;

  private PymodbusContainer container;
  private BenchModbusClient client;

  @Setup(Level.Trial)
  public void setup() throws Exception {
    container = new PymodbusContainer();
    container.start();
    container.seedRegisters(125);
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
  public void readHolding(Blackhole bh) throws Exception {
    bh.consume(client.readHoldingRegisters(0, quantity));
  }
}
