package es.omarall.mymodbus.api;

import java.time.Duration;

/** Configuration options for Modbus sessions. */
public final class ModbusOptions {

  public final SessionMode sessionMode;
  public final Duration opTimeout;
  public final int maxReadRegs;
  public final boolean echoReadbackOnWrite;
  public final int maxRetries;
  public final Duration initialBackoff;
  public final double backoffMultiplier;
  public final Duration maxBackoff;
  public final int cbFailureThreshold;
  public final Duration cbResetTimeout;

  private ModbusOptions(Builder b) {
    this.sessionMode = b.sessionMode;
    this.opTimeout = b.opTimeout;
    this.maxReadRegs = b.maxReadRegs;
    this.echoReadbackOnWrite = b.echoReadbackOnWrite;
    this.maxRetries = b.maxRetries;
    this.initialBackoff = b.initialBackoff;
    this.backoffMultiplier = b.backoffMultiplier;
    this.maxBackoff = b.maxBackoff;
    this.cbFailureThreshold = b.cbFailureThreshold;
    this.cbResetTimeout = b.cbResetTimeout;
  }

  public enum SessionMode {
    VIRTUAL_THREAD,
    PLATFORM_THREAD
  }

  public static class Builder {
    private SessionMode sessionMode = SessionMode.VIRTUAL_THREAD;
    private Duration opTimeout = Duration.ofMillis(500);
    private int maxReadRegs = 125;
    private boolean echoReadbackOnWrite = false;
    private int maxRetries = 0;
    private Duration initialBackoff = Duration.ofMillis(100);
    private double backoffMultiplier = 2.0;
    private Duration maxBackoff = Duration.ofSeconds(2);
    private int cbFailureThreshold = 0;
    private Duration cbResetTimeout = Duration.ofSeconds(30);

    public Builder sessionMode(SessionMode v) {
      if (v == null) throw new IllegalArgumentException("sessionMode must not be null");
      this.sessionMode = v;
      return this;
    }

    public Builder opTimeout(Duration v) {
      if (v == null || v.isNegative() || v.isZero())
        throw new IllegalArgumentException("opTimeout must be a positive duration");
      this.opTimeout = v;
      return this;
    }

    public Builder maxReadRegs(int v) {
      if (v <= 0) throw new IllegalArgumentException("maxReadRegs must be > 0");
      this.maxReadRegs = v;
      return this;
    }

    /**
     * Enables a read-back verification after every write operation. When {@code true}, the client
     * reads the register/coil just written and compares the value, throwing on mismatch.
     *
     * <p>Disabled by default because it doubles write latency. Enable for safety-critical writes
     * where post-write validation is required (e.g., actuator setpoints, safety interlocks).
     */
    public Builder echoReadbackOnWrite(boolean v) {
      this.echoReadbackOnWrite = v;
      return this;
    }

    public Builder maxRetries(int v) {
      if (v < 0) throw new IllegalArgumentException("maxRetries must be >= 0");
      this.maxRetries = v;
      return this;
    }

    public Builder initialBackoff(Duration v) {
      if (v.isNegative() || v.isZero())
        throw new IllegalArgumentException("initialBackoff must be positive");
      this.initialBackoff = v;
      return this;
    }

    public Builder backoffMultiplier(double v) {
      if (v < 1.0) throw new IllegalArgumentException("backoffMultiplier must be >= 1.0");
      this.backoffMultiplier = v;
      return this;
    }

    public Builder maxBackoff(Duration v) {
      if (v.isNegative() || v.isZero())
        throw new IllegalArgumentException("maxBackoff must be positive");
      this.maxBackoff = v;
      return this;
    }

    public Builder cbFailureThreshold(int v) {
      if (v < 0) throw new IllegalArgumentException("cbFailureThreshold must be >= 0");
      this.cbFailureThreshold = v;
      return this;
    }

    public Builder cbResetTimeout(Duration v) {
      if (v.isNegative() || v.isZero())
        throw new IllegalArgumentException("cbResetTimeout must be positive");
      this.cbResetTimeout = v;
      return this;
    }

    public ModbusOptions build() {
      return new ModbusOptions(this);
    }
  }
}
