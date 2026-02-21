package es.omarall.mymodbus.observability;

import java.util.Map;

/** Immutable point-in-time snapshot of all Modbus metrics. */
public record MetricsSnapshot(
    Map<String, OperationMetrics> operations,
    long inflight,
    long totalTimeouts,
    long totalReconnections,
    long totalRetries,
    long totalCircuitBreakerTrips) {

  public record OperationMetrics(
      long totalCount,
      long errorCount,
      Map<String, Long> errorsByKind,
      LatencyHistogram.Snapshot latency,
      long retryCount) {
    public long successCount() {
      return totalCount - errorCount;
    }
  }
}
