package es.omarall.mymodbus.integration;

import static org.assertj.core.api.Assertions.*;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusClients;
import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.concurrency.Deadlines;
import java.time.Duration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Integration tests against a real pymodbus TCP server via Testcontainers.
 *
 * <p>Requires: Docker running, {@code ENABLE_MODBUS_IT=true}, and {@code JEXTRACT_BIN} set.
 */
@Tag("integration")
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ModbusIntegrationIT {

  private static final int MODBUS_PORT = 5020;

  @Container
  static final GenericContainer<?> pymodbus =
      new GenericContainer<>("pymodbus/pymodbus:3.12.0")
          .withExposedPorts(MODBUS_PORT)
          .withCommand("--host", "0.0.0.0", "--port", String.valueOf(MODBUS_PORT))
          .waitingFor(Wait.forListeningPort());

  static ModbusClient client;

  @BeforeAll
  static void setup() throws Exception {
    var enabled =
        "true".equalsIgnoreCase(System.getenv().getOrDefault("ENABLE_MODBUS_IT", "false"));
    Assumptions.assumeTrue(enabled, "IT disabled (export ENABLE_MODBUS_IT=true)");

    var options =
        new ModbusOptions.Builder()
            .opTimeout(Duration.ofSeconds(2))
            .echoReadbackOnWrite(false) // faster tests, readback tested separately
            .build();
    client =
        ModbusClients.openTcp(pymodbus.getHost(), pymodbus.getMappedPort(MODBUS_PORT), 1, options);
  }

  @AfterAll
  static void tearDown() throws Exception {
    if (client != null) client.close();
  }

  // --- Happy-path reads ---

  @Test
  @Order(1)
  void writeSingleRegister_thenReadBack() throws ModbusException {
    client.writeSingleRegister(0, 0xCAFE);
    int[] regs = client.readHoldingRegisters(0, 1);
    assertThat(regs).containsExactly(0xCAFE);
  }

  @Test
  @Order(2)
  void writeMultipleRegisters_thenReadBack() throws ModbusException {
    int[] values = {100, 200, 300, 400, 500};
    client.writeMultipleRegisters(10, values);
    int[] read = client.readHoldingRegisters(10, 5);
    assertThat(read).containsExactly(100, 200, 300, 400, 500);
  }

  @Test
  @Order(3)
  void readInputRegisters() throws ModbusException {
    // pymodbus initializes input registers to 0 by default
    int[] regs = client.readInputRegisters(0, 10);
    assertThat(regs).hasSize(10).containsOnly(0);
  }

  @Test
  @Order(4)
  void writeSingleCoil_thenReadBack() throws ModbusException {
    client.writeSingleCoil(5, true);
    boolean[] coils = client.readCoils(5, 1);
    assertThat(coils).containsExactly(true);

    client.writeSingleCoil(5, false);
    coils = client.readCoils(5, 1);
    assertThat(coils).containsExactly(false);
  }

  @Test
  @Order(5)
  void readCoils_multiple() throws ModbusException {
    // Write a pattern
    client.writeSingleCoil(10, true);
    client.writeSingleCoil(11, false);
    client.writeSingleCoil(12, true);

    boolean[] coils = client.readCoils(10, 3);
    assertThat(coils).containsExactly(true, false, true);
  }

  @Test
  @Order(6)
  void readDiscreteInputs() throws ModbusException {
    // pymodbus initializes discrete inputs to false by default
    boolean[] bits = client.readDiscreteInputs(0, 8);
    assertThat(bits).hasSize(8).containsOnly(false);
  }

  // --- Partitioning tests ---

  @Test
  @Order(10)
  void readHolding_largePartitioned() throws ModbusException {
    // Write 200 registers then read them back (auto-partitions at 125)
    int[] values = new int[200];
    for (int i = 0; i < 200; i++) values[i] = i;
    client.writeMultipleRegisters(0, values);

    int[] read = client.readHoldingRegisters(0, 200);
    assertThat(read).hasSize(200);
    // Verify all 200 values match the written sequence
    for (int i = 0; i < 200; i++) {
      assertThat(read[i]).as("register[%d]", i).isEqualTo(i);
    }
  }

  // --- Roundtrip write+read tests ---

  @Test
  @Order(20)
  void roundtrip_writeSingleRegister_readHolding() throws ModbusException {
    client.writeSingleRegister(500, 0x1234);
    int[] regs = client.readHoldingRegisters(500, 1);
    assertThat(regs).containsExactly(0x1234);
  }

  @Test
  @Order(21)
  void roundtrip_echoReadback() throws ModbusException {
    // Use a client with echoReadbackOnWrite enabled
    var opts =
        new ModbusOptions.Builder()
            .opTimeout(Duration.ofSeconds(2))
            .echoReadbackOnWrite(true)
            .build();
    try (ModbusClient echoClient =
        ModbusClients.openTcp(pymodbus.getHost(), pymodbus.getMappedPort(MODBUS_PORT), 1, opts)) {
      // Should not throw - echo readback validates the value was stored
      echoClient.writeSingleRegister(600, 42);
    }
  }

  // --- Negative tests ---

  @Test
  @Order(30)
  void connectionRefused_throwsDisconnected() {
    assertThatThrownBy(
            () ->
                ModbusClients.openTcp(
                    "127.0.0.1",
                    19999, // nothing listening here
                    1,
                    new ModbusOptions.Builder().opTimeout(Duration.ofSeconds(1)).build()))
        .isInstanceOf(ModbusException.class)
        .satisfies(
            e -> {
              ModbusException me = (ModbusException) e;
              assertThat(me.kind())
                  .isIn(ModbusException.Kind.DISCONNECTED, ModbusException.Kind.IO_ERROR);
            });
  }

  // --- Deadline tests ---

  @Test
  @Order(40)
  void expiredDeadline_throwsTimeout() {
    var deadline = new Deadlines.Deadline(Duration.ZERO);

    assertThatThrownBy(
            () ->
                ScopedValue.where(Deadlines.DEADLINE, deadline)
                    .run(
                        () -> {
                          try {
                            client.readHoldingRegisters(0, 1);
                          } catch (Exception e) {
                            throw new RuntimeException(e);
                          }
                        }))
        .hasCauseInstanceOf(ModbusException.class)
        .satisfies(
            e -> {
              ModbusException me = (ModbusException) e.getCause();
              assertThat(me.kind()).isEqualTo(ModbusException.Kind.IO_TIMEOUT);
            });
  }
}
