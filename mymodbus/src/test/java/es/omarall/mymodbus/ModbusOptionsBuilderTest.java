package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.omarall.mymodbus.api.ModbusOptions;
import es.omarall.mymodbus.api.ModbusOptions.SessionMode;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Validates all Builder setters reject invalid input. */
class ModbusOptionsBuilderTest {

  // --- opTimeout ---

  @Test
  void opTimeout_rejectsNull() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().opTimeout(null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void opTimeout_rejectsZero() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().opTimeout(Duration.ZERO))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void opTimeout_rejectsNegative() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().opTimeout(Duration.ofMillis(-1)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- maxReadRegs ---

  @Test
  void maxReadRegs_rejectsZero() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().maxReadRegs(0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void maxReadRegs_rejectsNegative() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().maxReadRegs(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- sessionMode ---

  @Test
  void sessionMode_rejectsNull() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().sessionMode(null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- maxRetries ---

  @Test
  void maxRetries_rejectsNegative() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().maxRetries(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- initialBackoff ---

  @Test
  void initialBackoff_rejectsZero() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().initialBackoff(Duration.ZERO))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void initialBackoff_rejectsNegative() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().initialBackoff(Duration.ofMillis(-1)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- backoffMultiplier ---

  @Test
  void backoffMultiplier_rejectsLessThanOne() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().backoffMultiplier(0.5))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- maxBackoff ---

  @Test
  void maxBackoff_rejectsZero() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().maxBackoff(Duration.ZERO))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- cbFailureThreshold ---

  @Test
  void cbFailureThreshold_rejectsNegative() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().cbFailureThreshold(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- cbResetTimeout ---

  @Test
  void cbResetTimeout_rejectsZero() {
    assertThatThrownBy(() -> new ModbusOptions.Builder().cbResetTimeout(Duration.ZERO))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // --- Happy path: all defaults build successfully ---

  @Test
  void defaultBuilder_buildsSuccessfully() {
    ModbusOptions opts = new ModbusOptions.Builder().build();
    // Just verify it doesn't throw
    assert opts != null;
  }

  @Test
  void customBuilder_acceptsValidValues() {
    ModbusOptions opts =
        new ModbusOptions.Builder()
            .sessionMode(SessionMode.PLATFORM_THREAD)
            .opTimeout(Duration.ofSeconds(1))
            .maxReadRegs(50)
            .echoReadbackOnWrite(false)
            .maxRetries(3)
            .initialBackoff(Duration.ofMillis(200))
            .backoffMultiplier(1.5)
            .maxBackoff(Duration.ofSeconds(5))
            .cbFailureThreshold(5)
            .cbResetTimeout(Duration.ofMinutes(1))
            .build();
    assert opts != null;
  }
}
