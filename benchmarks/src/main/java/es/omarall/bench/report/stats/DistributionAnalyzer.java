package es.omarall.bench.report.stats;

import es.omarall.bench.report.model.JmhResult;
import es.omarall.bench.report.model.StatsSummary;
import java.util.*;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.commons.math3.stat.inference.KolmogorovSmirnovTest;

/**
 * Per-result statistical analysis: descriptive stats, bootstrap CIs, normality testing, and
 * cross-fork consistency validation.
 */
public final class DistributionAnalyzer {

  private static final int DEFAULT_BOOTSTRAP_ITERATIONS = 10_000;
  private static final int MAX_BOOTSTRAP_SAMPLES = 50_000;
  private static final double FORK_CV_THRESHOLD = 0.10;

  private final double alpha;
  private final int bootstrapIterations;

  public DistributionAnalyzer(double alpha, int bootstrapIterations) {
    this.alpha = alpha;
    this.bootstrapIterations = bootstrapIterations;
  }

  public DistributionAnalyzer(double alpha) {
    this(alpha, DEFAULT_BOOTSTRAP_ITERATIONS);
  }

  /** Analyze a single JMH result and produce a full statistical summary. */
  public StatsSummary analyze(JmhResult result) {
    double[] samples = result.allSamples();
    if (samples.length == 0) {
      return emptySummary(result);
    }

    DescriptiveStatistics ds = new DescriptiveStatistics(samples);
    double mean = ds.getMean();
    double median = ds.getPercentile(50);
    double stdDev = ds.getStandardDeviation();
    double cv = mean > 0 ? stdDev / mean : 0;
    double min = ds.getMin();
    double max = ds.getMax();

    double p50 = ds.getPercentile(50);
    double p95 = ds.getPercentile(95);
    double p99 = ds.getPercentile(99);
    double p999 = ds.getPercentile(99.9);

    // Subsample for bootstrap if dataset is very large (histogram expansion)
    double[] bootSamples = samples;
    if (samples.length > MAX_BOOTSTRAP_SAMPLES) {
      Random rng = new Random(42);
      bootSamples = new double[MAX_BOOTSTRAP_SAMPLES];
      for (int i = 0; i < MAX_BOOTSTRAP_SAMPLES; i++) {
        bootSamples[i] = samples[rng.nextInt(samples.length)];
      }
      Arrays.sort(bootSamples);
    }

    // Bootstrap CIs for percentiles
    Map<String, double[]> bootstrapCIs = new LinkedHashMap<>();
    bootstrapCIs.put("p50", bootstrapPercentileCI(bootSamples, 50));
    bootstrapCIs.put("p95", bootstrapPercentileCI(bootSamples, 95));
    bootstrapCIs.put("p99", bootstrapPercentileCI(bootSamples, 99));
    bootstrapCIs.put("p99.9", bootstrapPercentileCI(bootSamples, 99.9));

    // Normality test (K-S against fitted normal) — use subsampled data for performance
    double normalityP = testNormality(bootSamples, mean, stdDev);
    boolean isNormal = normalityP > alpha;

    // Cross-fork consistency
    double[] perForkMeans = computePerForkMeans(result);
    double forkCV = computeCV(perForkMeans);
    boolean forksConsistent = perForkMeans.length <= 1 || forkCV <= FORK_CV_THRESHOLD;

    return new StatsSummary(
        result.benchmark(),
        result.params(),
        samples.length,
        mean,
        median,
        stdDev,
        cv,
        min,
        max,
        p50,
        p95,
        p99,
        p999,
        bootstrapCIs,
        normalityP,
        isNormal,
        perForkMeans,
        forkCV,
        forksConsistent,
        result.scoreUnit());
  }

  /** Analyze all results. */
  public List<StatsSummary> analyzeAll(List<JmhResult> results) {
    return results.stream().map(this::analyze).toList();
  }

  /**
   * Bootstrap confidence interval for a given percentile. Uses the percentile method: sort
   * bootstrap estimates and take alpha/2 and 1-alpha/2 quantiles.
   */
  private double[] bootstrapPercentileCI(double[] samples, double percentile) {
    if (samples.length < 2) {
      double val = samples.length == 1 ? samples[0] : 0;
      return new double[] {val, val};
    }

    Random rng = new Random(42); // fixed seed for reproducibility
    double[] bootstrapEstimates = new double[bootstrapIterations];
    DescriptiveStatistics resample = new DescriptiveStatistics();

    for (int i = 0; i < bootstrapIterations; i++) {
      resample.clear();
      for (int j = 0; j < samples.length; j++) {
        resample.addValue(samples[rng.nextInt(samples.length)]);
      }
      bootstrapEstimates[i] = resample.getPercentile(percentile);
    }

    Arrays.sort(bootstrapEstimates);
    double halfAlpha = alpha / 2.0;
    int lowIdx = (int) Math.floor(halfAlpha * bootstrapIterations);
    int highIdx = (int) Math.floor((1.0 - halfAlpha) * bootstrapIterations) - 1;
    lowIdx = Math.max(0, Math.min(lowIdx, bootstrapIterations - 1));
    highIdx = Math.max(0, Math.min(highIdx, bootstrapIterations - 1));

    return new double[] {bootstrapEstimates[lowIdx], bootstrapEstimates[highIdx]};
  }

  /** Kolmogorov-Smirnov test against a fitted normal distribution. */
  private double testNormality(double[] samples, double mean, double stdDev) {
    if (samples.length < 5 || stdDev <= 0) return 0;
    try {
      KolmogorovSmirnovTest ksTest = new KolmogorovSmirnovTest();
      NormalDistribution fittedNormal = new NormalDistribution(mean, stdDev);
      return ksTest.kolmogorovSmirnovTest(fittedNormal, samples);
    } catch (Exception e) {
      return 0;
    }
  }

  /** Compute mean per fork from raw data. */
  private double[] computePerForkMeans(JmhResult result) {
    if (result.rawData() == null || result.rawData().isEmpty()) {
      return new double[0];
    }
    return result.rawData().stream()
        .mapToDouble(fork -> fork.stream().mapToDouble(Double::doubleValue).average().orElse(0))
        .toArray();
  }

  /** Coefficient of variation of an array. */
  private double computeCV(double[] values) {
    if (values.length < 2) return 0;
    DescriptiveStatistics ds = new DescriptiveStatistics(values);
    double mean = ds.getMean();
    return mean > 0 ? ds.getStandardDeviation() / mean : 0;
  }

  private StatsSummary emptySummary(JmhResult result) {
    return new StatsSummary(
        result.benchmark(),
        result.params(),
        0,
        0,
        0,
        0,
        0,
        0,
        0,
        0,
        0,
        0,
        0,
        Map.of(),
        0,
        false,
        new double[0],
        0,
        true,
        result.scoreUnit());
  }
}
