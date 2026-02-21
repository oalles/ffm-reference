package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.omarall.mymodbus.api.ModbusClient;
import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.concurrency.Deadlines;
import es.omarall.mymodbus.session.ModbusSession;
import es.omarall.mymodbus.support.FakeModbusNative;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Verifies that the timeout uses the Deadlines ScopedValue when present. */
public class DeadlinesTest {

  @Test
  void deadlineScopedValue_isAppliedAsTimeout() throws Exception {
    var nat = new FakeModbusNative().presetHolding(0, 1, 2, 3);
    var opt = new ModbusOptions.Builder().opTimeout(Duration.ofSeconds(10)).build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      Deadlines.Deadline dl = new Deadlines.Deadline(Duration.ofMillis(25));
      ScopedValue.where(Deadlines.DEADLINE, dl)
          .run(
              () -> {
                try {
                  int[] out = cli.readHoldingRegisters(0, 2);
                  assertThat(out).containsExactly(1, 2);
                } catch (Exception e) {
                  throw new RuntimeException(e);
                }
              });
    }
    assertThat(nat.lastTimeout).isNotNull();
    assertThat(nat.lastTimeout.toMillis()).isLessThanOrEqualTo(25);
  }

  @Test
  void expiredDeadline_mapsToIoTimeout() throws Exception {
    var nat = new FakeModbusNative().presetHolding(0, 1, 2, 3);
    var opt = new ModbusOptions.Builder().opTimeout(Duration.ofSeconds(5)).build();
    try (ModbusClient cli = new ModbusSession(opt, nat, "localhost", 502, 1)) {
      Deadlines.Deadline dl = new Deadlines.Deadline(Duration.ZERO);
      assertThatThrownBy(
              () ->
                  ScopedValue.where(Deadlines.DEADLINE, dl)
                      .run(
                          () -> {
                            try {
                              cli.readHoldingRegisters(0, 1);
                            } catch (Exception e) {
                              throw new RuntimeException(e);
                            }
                          }))
          .hasCauseInstanceOf(ModbusException.class)
          .satisfies(
              e -> {
                Throwable cause = e.getCause();
                if (cause instanceof ModbusException me) {
                  assertThat(me.kind()).isEqualTo(ModbusException.Kind.IO_TIMEOUT);
                }
              });
    }
  }
}
