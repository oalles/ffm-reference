package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusClients;
import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.concurrency.Deadlines;
import es.omarall.mymodbus.nativeport.ModbusNative;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.session.PooledModbusClient;
import es.omarall.mymodbus.support.FakeModbusNative;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for {@link PooledModbusClient} fan-out with StructuredTaskScope. */
public class PooledModbusClientTest {

  private static final ModbusOptions OPTS =
      new ModbusOptions.Builder().maxReadRegs(50).echoReadbackOnWrite(false).build();

  // --- Fan-out reads ---

  @Test
  void fanOut_readHolding_partitionsAcrossSessions() throws Exception {
    // 300 regs, chunk=50 → 6 partitions across 3 sessions
    var fakes = createFakes(3);
    for (var f : fakes) f.presetHolding(0, range(0, 300));
    try (var cli = pool(fakes)) {
      int[] result = cli.readHoldingRegisters(0, 300);
      assertThat(result).hasSize(300);
      assertThat(result[0]).isEqualTo(0);
      assertThat(result[299]).isEqualTo(299);
    }
    // Each session should have been called (6 partitions / 3 sessions = 2 each)
    int totalCalls = fakes.stream().mapToInt(f -> f.readHoldingCalls).sum();
    assertThat(totalCalls).isEqualTo(6);
  }

  @Test
  void fanOut_readInput_partitionsAcrossSessions() throws Exception {
    var fakes = createFakes(3);
    for (var f : fakes) f.presetInput(0, range(0, 300));
    try (var cli = pool(fakes)) {
      int[] result = cli.readInputRegisters(0, 300);
      assertThat(result).hasSize(300);
      assertThat(result[0]).isEqualTo(0);
      assertThat(result[299]).isEqualTo(299);
    }
    int totalCalls = fakes.stream().mapToInt(f -> f.readInputCalls).sum();
    assertThat(totalCalls).isEqualTo(6);
  }

  @Test
  void fanOut_readCoils_partitionsAcrossSessions() throws Exception {
    // 5000 coils, chunk=2000, pool=2 → 3 partitions
    var fakes = createFakes(2);
    boolean[] preset = new boolean[5000];
    for (int i = 0; i < 5000; i++) preset[i] = (i % 3 == 0);
    for (var f : fakes) f.presetCoils(0, preset);
    try (var cli = pool(fakes)) {
      boolean[] result = cli.readCoils(0, 5000);
      assertThat(result).hasSize(5000);
      for (int i = 0; i < 5000; i++) {
        assertThat(result[i]).isEqualTo(i % 3 == 0);
      }
    }
    int totalCalls = fakes.stream().mapToInt(f -> f.readCoilsCalls).sum();
    assertThat(totalCalls).isEqualTo(3);
  }

  @Test
  void fanOut_readDiscreteInputs_works() throws Exception {
    var fakes = createFakes(2);
    boolean[] preset = new boolean[5000];
    for (int i = 0; i < 5000; i++) preset[i] = (i % 2 == 0);
    for (var f : fakes) f.presetDiscrete(0, preset);
    try (var cli = pool(fakes)) {
      boolean[] result = cli.readDiscreteInputs(0, 5000);
      assertThat(result).hasSize(5000);
      for (int i = 0; i < 5000; i++) {
        assertThat(result[i]).isEqualTo(i % 2 == 0);
      }
    }
    int totalCalls = fakes.stream().mapToInt(f -> f.readDiscreteCalls).sum();
    assertThat(totalCalls).isEqualTo(3);
  }

  // --- Small reads / writes: round-robin ---

  @Test
  void smallRead_delegatesToSingleSession() throws Exception {
    var fakes = createFakes(3);
    for (var f : fakes) f.presetHolding(0, range(0, 50));
    try (var cli = pool(fakes)) {
      // Two small reads → round-robin across sessions
      cli.readHoldingRegisters(0, 10);
      cli.readHoldingRegisters(0, 10);
      cli.readHoldingRegisters(0, 10);
    }
    // Each session should have gotten exactly 1 call (round-robin 0,1,2)
    for (var f : fakes) {
      assertThat(f.readHoldingCalls).isEqualTo(1);
    }
  }

  @Test
  void write_delegatesToSingleSession() throws Exception {
    var fakes = createFakes(3);
    try (var cli = pool(fakes)) {
      cli.writeSingleRegister(0, 42);
      cli.writeSingleRegister(1, 43);
      cli.writeSingleRegister(2, 44);
    }
    // Writes go round-robin, one per session
    for (var f : fakes) {
      assertThat(f.writeSingleRegCalls).isEqualTo(1);
    }
  }

  // --- Error handling ---

  @Test
  void errorInPartition_propagatesModbusException() throws Exception {
    var fakes = createFakes(2);
    for (var f : fakes) f.presetHolding(0, range(0, 300));
    try (var cli = pool(fakes)) {
      // Inject error after pool construction (connectTcp consumes nextError)
      fakes.get(1).nextError = new ModbusException(ModbusException.Kind.IO_TIMEOUT, "boom");
      assertThatThrownBy(() -> cli.readHoldingRegisters(0, 300))
          .isInstanceOf(ModbusException.class)
          .satisfies(
              e ->
                  assertThat(((ModbusException) e).kind())
                      .isEqualTo(ModbusException.Kind.IO_TIMEOUT));
    }
  }

  // --- Lifecycle ---

  @Test
  void closeClosesAllSessions() throws Exception {
    var fakes = createFakes(3);
    var cli = pool(fakes);
    for (var f : fakes) assertThat(f.isConnected()).isTrue();
    cli.close();
    for (var f : fakes) assertThat(f.isConnected()).isFalse();
  }

  // --- More partitions than sessions ---

  @Test
  void morePartitionsThanSessions() throws Exception {
    // Pool=2, 500 regs, chunk=50 → 10 partitions, 5 per session
    var fakes = createFakes(2);
    for (var f : fakes) f.presetHolding(0, range(0, 500));
    try (var cli = pool(fakes)) {
      int[] result = cli.readHoldingRegisters(0, 500);
      assertThat(result).hasSize(500);
      assertThat(result[0]).isEqualTo(0);
      assertThat(result[499]).isEqualTo(499);
    }
    int totalCalls = fakes.stream().mapToInt(f -> f.readHoldingCalls).sum();
    assertThat(totalCalls).isEqualTo(10);
    // 5 each (partitions 0,2,4,6,8 → session 0; 1,3,5,7,9 → session 1)
    assertThat(fakes.get(0).readHoldingCalls).isEqualTo(5);
    assertThat(fakes.get(1).readHoldingCalls).isEqualTo(5);
  }

  // --- Factory tests ---

  @Test
  void poolSizeOne_returnsPlainSession() throws Exception {
    var fake = new FakeModbusNative();
    ModbusClient cli =
        ModbusClients.openTcpPool(List.<ModbusNative>of(fake), "localhost", 502, 1, OPTS);
    assertThat(cli).isInstanceOf(ModbusSession.class);
    cli.close();
  }

  // --- Deadline propagation ---

  @Test
  void deadlinePropagatesIntoFork() throws Exception {
    var fakes = createFakes(2);
    for (var f : fakes) f.presetHolding(0, range(0, 200));
    try (var cli = pool(fakes)) {
      ScopedValue.where(Deadlines.DEADLINE, new Deadlines.Deadline(Duration.ofSeconds(5)))
          .run(
              () -> {
                try {
                  int[] result = cli.readHoldingRegisters(0, 200);
                  assertThat(result).hasSize(200);
                  // Verify that fakes received a timeout (deadline propagated)
                  for (var f : fakes) {
                    assertThat(f.lastTimeout).isNotNull();
                    assertThat(f.lastTimeout.toMillis()).isLessThanOrEqualTo(5000);
                    assertThat(f.lastTimeout.toMillis()).isGreaterThan(0);
                  }
                } catch (ModbusException e) {
                  throw new RuntimeException(e);
                }
              });
    }
  }

  // --- Helpers ---

  private static List<FakeModbusNative> createFakes(int count) {
    return java.util.stream.IntStream.range(0, count)
        .mapToObj(i -> new FakeModbusNative())
        .toList();
  }

  private static PooledModbusClient pool(List<FakeModbusNative> fakes) throws ModbusException {
    return new PooledModbusClient(OPTS, List.copyOf(fakes), "localhost", 502, 1);
  }

  private static int[] range(int startInclusive, int count) {
    int[] r = new int[count];
    for (int i = 0; i < count; i++) r[i] = startInclusive + i;
    return r;
  }
}
