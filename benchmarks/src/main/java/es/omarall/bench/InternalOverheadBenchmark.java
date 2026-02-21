package es.omarall.bench;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.support.FakeModbusNative;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.openjdk.jmh.annotations.*;

/**
 * Measures mymodbus wrapper/session overhead in isolation (no network I/O).
 *
 * <p>Uses {@link FakeModbusNative} to benchmark the pure Java overhead of {@link ModbusSession} —
 * lock acquisition, executor dispatch, partitioning logic — under both Virtual Thread and Platform
 * Thread modes.
 *
 * <p>Moved from {@code mymodbus/src/jmh/} to the benchmarks module.
 */
@State(Scope.Benchmark)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class InternalOverheadBenchmark {
  @Param({"1", "8", "32"})
  int sessions;

  @Param({"1", "64", "300"})
  int qty;

  @Param({"VT", "PLATFORM"})
  String mode;

  List<ModbusClient> clients;
  AtomicInteger rr;

  @Setup(Level.Trial)
  public void setup() throws Exception {
    clients = new ArrayList<>(sessions);
    for (int i = 0; i < sessions; i++) {
      var nat = new FakeModbusNative().presetHolding(3000, range(0, Math.max(300, qty)));
      var opt =
          new ModbusOptions.Builder()
              .sessionMode(
                  "VT".equals(mode)
                      ? ModbusOptions.SessionMode.VIRTUAL_THREAD
                      : ModbusOptions.SessionMode.PLATFORM_THREAD)
              .build();
      clients.add(new ModbusSession(opt, nat, "127.0.0.1", 5020, 1));
    }
    rr = new AtomicInteger();
  }

  @TearDown(Level.Trial)
  public void tearDown() throws Exception {
    for (var c : clients) c.close();
  }

  private ModbusClient next() {
    return clients.get(Math.floorMod(rr.getAndIncrement(), sessions));
  }

  @Benchmark
  @Warmup(iterations = 3, time = 1)
  @Measurement(iterations = 7, time = 2)
  @Fork(
      value = 1,
      jvmArgsAppend = {"--enable-preview", "--enable-native-access=ALL-UNNAMED"})
  public int readHolding() throws Exception {
    int[] out = next().readHoldingRegisters(3000, qty);
    return out.length;
  }

  private static int[] range(int start, int len) {
    int[] r = new int[len];
    for (int i = 0; i < len; i++) r[i] = start + i;
    return r;
  }
}
