package es.omarall.bench;

import es.omarall.bench.adapters.AdapterFactory;
import es.omarall.bench.adapters.BenchModbusClient;
import es.omarall.bench.infra.PymodbusContainer;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

/**
 * Concurrent read benchmark — each JMH thread gets its own TCP connection.
 *
 * <p>Demonstrates scalability under concurrent load with 4 threads. The container is shared
 * (Benchmark scope) but each thread creates its own client.
 */
@BenchmarkMode({Mode.SampleTime, Mode.Throughput})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 3)
@Fork(
    value = 2,
    jvmArgsAppend = {"--enable-preview", "--enable-native-access=ALL-UNNAMED"})
@Threads(4)
public class CrossLibraryReadConcurrentBenchmark {

  @State(Scope.Benchmark)
  public static class SharedState {
    @Param({"J2MOD", "MODBUS4J", "MYMODBUS_FFM_VT", "MYMODBUS_FFM_PT"})
    String impl;

    @Param({"1", "32", "125"})
    int quantity;

    PymodbusContainer container;

    @Setup(Level.Trial)
    public void setup() throws Exception {
      container = new PymodbusContainer();
      container.start();
      container.seedRegisters(125);
    }

    @TearDown(Level.Trial)
    public void tearDown() {
      if (container != null) container.stop();
    }
  }

  @State(Scope.Thread)
  public static class ThreadState {
    BenchModbusClient client;

    @Setup(Level.Trial)
    public void setup(SharedState shared) throws Exception {
      client =
          AdapterFactory.create(
              AdapterFactory.Impl.valueOf(shared.impl),
              shared.container.getHost(),
              shared.container.getPort(),
              1);
    }

    @TearDown(Level.Trial)
    public void tearDown() throws Exception {
      if (client != null) client.close();
    }
  }

  @Benchmark
  public void readHoldingConcurrent(SharedState shared, ThreadState thread, Blackhole bh)
      throws Exception {
    bh.consume(thread.client.readHoldingRegisters(0, shared.quantity));
  }
}
