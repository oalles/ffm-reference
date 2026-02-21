package es.omarall.mymodbus.observability;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/** Lock-free latency histogram backed by a fixed-size ring buffer. */
public final class LatencyHistogram {
  private static final int BUFFER_SIZE = 1024;

  private final long[] buffer = new long[BUFFER_SIZE];
  private final AtomicLong writeIndex = new AtomicLong();

  // all-time counters
  private final LongAdder count = new LongAdder();
  private final LongAdder sum = new LongAdder();
  private final AtomicLong max = new AtomicLong();

  public void record(long millis) {
    int idx = (int) (writeIndex.getAndIncrement() & (BUFFER_SIZE - 1));
    buffer[idx] = millis;
    count.increment();
    sum.add(millis);
    updateMax(millis);
  }

  private void updateMax(long value) {
    long cur;
    do {
      cur = max.get();
      if (value <= cur) return;
    } while (!max.compareAndSet(cur, value));
  }

  public Snapshot snapshot() {
    long n = count.sum();
    long s = sum.sum();
    long m = max.get();
    int sampleCount = (int) Math.min(n, BUFFER_SIZE);
    long[] samples = new long[sampleCount];
    // copy the most recent samples
    long wi = writeIndex.get();
    for (int i = 0; i < sampleCount; i++) {
      int idx = (int) ((wi - sampleCount + i) & (BUFFER_SIZE - 1));
      samples[i] = buffer[idx];
    }
    Arrays.sort(samples);
    return new Snapshot(n, s, m, samples);
  }

  public void reset() {
    writeIndex.set(0);
    count.reset();
    sum.reset();
    max.set(0);
    Arrays.fill(buffer, 0);
  }

  public record Snapshot(long count, long sum, long max, long[] sortedSamples) {
    public double mean() {
      return count == 0 ? 0.0 : (double) sum / count;
    }

    public long p50() {
      return percentile(0.50);
    }

    public long p95() {
      return percentile(0.95);
    }

    public long p99() {
      return percentile(0.99);
    }

    private long percentile(double q) {
      if (sortedSamples.length == 0) return 0;
      int idx = (int) Math.ceil(q * sortedSamples.length) - 1;
      return sortedSamples[Math.max(0, idx)];
    }
  }
}
