package es.omarall.mymodbus.observability;

/** Single entry point for exposing metrics (delegates to in-memory MetricsRegistry). */
public final class ModbusMetrics {
  private ModbusMetrics() {}

  public static void recordLatency(String op, long millis) {
    MetricsRegistry.INSTANCE.recordLatency(op, millis);
  }

  public static void recordError(String op, String kind) {
    MetricsRegistry.INSTANCE.recordError(op, kind);
  }

  public static void inflightInc() {
    MetricsRegistry.INSTANCE.inflightInc();
  }

  public static void inflightDec() {
    MetricsRegistry.INSTANCE.inflightDec();
  }

  public static void recordRetry(String op) {
    MetricsRegistry.INSTANCE.recordRetry(op);
  }

  public static void recordReconnection() {
    MetricsRegistry.INSTANCE.recordReconnection();
  }

  public static void recordCircuitBreakerTrip() {
    MetricsRegistry.INSTANCE.recordCircuitBreakerTrip();
  }

  public static MetricsSnapshot snapshot() {
    return MetricsRegistry.INSTANCE.snapshot();
  }

  public static void reset() {
    MetricsRegistry.INSTANCE.reset();
  }
}
