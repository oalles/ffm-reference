package es.omarall.mymodbus.observability;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/** Package-private singleton holding all in-memory metrics state. */
final class MetricsRegistry {
  static final MetricsRegistry INSTANCE = new MetricsRegistry();

  private final ConcurrentHashMap<String, LatencyHistogram> latencies = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, LongAdder> totalCounts = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, LongAdder> errorCounts =
      new ConcurrentHashMap<>(); // key: "op:kind"
  private final ConcurrentHashMap<String, LongAdder> retryCounts = new ConcurrentHashMap<>();
  private final AtomicLong inflight = new AtomicLong();
  private final LongAdder timeoutCount = new LongAdder();
  private final LongAdder reconnectionCount = new LongAdder();
  private final LongAdder circuitBreakerTrips = new LongAdder();

  private MetricsRegistry() {}

  void recordLatency(String op, long millis) {
    totalCounts.computeIfAbsent(op, k -> new LongAdder()).increment();
    latencies.computeIfAbsent(op, k -> new LatencyHistogram()).record(millis);
  }

  void recordError(String op, String kind) {
    errorCounts.computeIfAbsent(op + ":" + kind, k -> new LongAdder()).increment();
    if ("IO_TIMEOUT".equals(kind)) {
      timeoutCount.increment();
    }
  }

  void recordRetry(String op) {
    retryCounts.computeIfAbsent(op, k -> new LongAdder()).increment();
  }

  void recordReconnection() {
    reconnectionCount.increment();
  }

  void recordCircuitBreakerTrip() {
    circuitBreakerTrips.increment();
  }

  void inflightInc() {
    inflight.incrementAndGet();
  }

  void inflightDec() {
    inflight.decrementAndGet();
  }

  MetricsSnapshot snapshot() {
    Map<String, MetricsSnapshot.OperationMetrics> ops = new HashMap<>();
    long totalRetries = 0;
    for (var entry : totalCounts.entrySet()) {
      String op = entry.getKey();
      long total = entry.getValue().sum();
      LatencyHistogram hist = latencies.get(op);
      LatencyHistogram.Snapshot latSnap =
          hist != null ? hist.snapshot() : new LatencyHistogram.Snapshot(0, 0, 0, new long[0]);

      // collect errors for this op
      long errTotal = 0;
      Map<String, Long> byKind = new HashMap<>();
      for (var errEntry : errorCounts.entrySet()) {
        String key = errEntry.getKey();
        if (key.startsWith(op + ":")) {
          String kind = key.substring(op.length() + 1);
          long val = errEntry.getValue().sum();
          byKind.put(kind, val);
          errTotal += val;
        }
      }
      LongAdder retryAdder = retryCounts.get(op);
      long retries = retryAdder != null ? retryAdder.sum() : 0;
      totalRetries += retries;
      ops.put(
          op,
          new MetricsSnapshot.OperationMetrics(
              total, errTotal, Map.copyOf(byKind), latSnap, retries));
    }
    return new MetricsSnapshot(
        Map.copyOf(ops),
        inflight.get(),
        timeoutCount.sum(),
        reconnectionCount.sum(),
        totalRetries,
        circuitBreakerTrips.sum());
  }

  /**
   * Resets all metrics. Only safe when no concurrent recording is in progress (e.g., test cleanup).
   */
  void reset() {
    latencies.values().forEach(LatencyHistogram::reset);
    latencies.clear();
    totalCounts.values().forEach(LongAdder::reset);
    totalCounts.clear();
    errorCounts.values().forEach(LongAdder::reset);
    errorCounts.clear();
    retryCounts.values().forEach(LongAdder::reset);
    retryCounts.clear();
    inflight.set(0);
    timeoutCount.reset();
    reconnectionCount.reset();
    circuitBreakerTrips.reset();
  }
}
