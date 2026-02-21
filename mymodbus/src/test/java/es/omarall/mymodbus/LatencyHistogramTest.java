package es.omarall.mymodbus;

import static org.assertj.core.api.Assertions.assertThat;

import es.omarall.mymodbus.observability.LatencyHistogram;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LatencyHistogramTest {

  private LatencyHistogram histogram;

  @BeforeEach
  void setUp() {
    histogram = new LatencyHistogram();
  }

  @Test
  void emptyHistogram_allZeros() {
    var snap = histogram.snapshot();
    assertThat(snap.count()).isZero();
    assertThat(snap.sum()).isZero();
    assertThat(snap.max()).isZero();
    assertThat(snap.mean()).isZero();
    assertThat(snap.p50()).isZero();
    assertThat(snap.p95()).isZero();
    assertThat(snap.p99()).isZero();
  }

  @Test
  void knownDistribution_percentilesCorrect() {
    // record values 1..100
    for (int i = 1; i <= 100; i++) {
      histogram.record(i);
    }
    var snap = histogram.snapshot();
    assertThat(snap.count()).isEqualTo(100);
    assertThat(snap.sum()).isEqualTo(5050);
    assertThat(snap.max()).isEqualTo(100);
    assertThat(snap.mean()).isEqualTo(50.5);
    assertThat(snap.p50()).isEqualTo(50);
    assertThat(snap.p95()).isEqualTo(95);
    assertThat(snap.p99()).isEqualTo(99);
  }

  @Test
  void wraparound_percentilesReflectRecentSamples() {
    // fill buffer with 1024 values of 10
    for (int i = 0; i < 1024; i++) {
      histogram.record(10);
    }
    // overwrite with 1024 values of 20
    for (int i = 0; i < 1024; i++) {
      histogram.record(20);
    }
    var snap = histogram.snapshot();
    // all-time count is 2048
    assertThat(snap.count()).isEqualTo(2048);
    // but snapshot samples should be the recent 1024 (all 20s)
    assertThat(snap.p50()).isEqualTo(20);
    assertThat(snap.p95()).isEqualTo(20);
    assertThat(snap.p99()).isEqualTo(20);
  }

  @Test
  void maxSurvivesWraparound() {
    histogram.record(999);
    // fill past ring buffer size with smaller values
    for (int i = 0; i < 2048; i++) {
      histogram.record(1);
    }
    var snap = histogram.snapshot();
    // max is all-time, so it should still be 999
    assertThat(snap.max()).isEqualTo(999);
  }

  @Test
  void reset_clearsEverything() {
    for (int i = 0; i < 50; i++) {
      histogram.record(i);
    }
    histogram.reset();
    var snap = histogram.snapshot();
    assertThat(snap.count()).isZero();
    assertThat(snap.sum()).isZero();
    assertThat(snap.max()).isZero();
    assertThat(snap.sortedSamples()).isEmpty();
  }

  @Test
  void concurrentWrites_countIsAccurate() throws InterruptedException {
    int nThreads = 10;
    int perThread = 1000;
    var latch = new CountDownLatch(nThreads);

    for (int t = 0; t < nThreads; t++) {
      Thread.startVirtualThread(
          () -> {
            for (int i = 0; i < perThread; i++) {
              histogram.record(1);
            }
            latch.countDown();
          });
    }
    latch.await();

    var snap = histogram.snapshot();
    assertThat(snap.count()).isEqualTo((long) nThreads * perThread);
  }
}
