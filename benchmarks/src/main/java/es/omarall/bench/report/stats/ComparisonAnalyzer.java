package es.omarall.bench.report.stats;

import es.omarall.bench.report.model.BenchmarkComparison;
import es.omarall.bench.report.model.JmhResult;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.commons.math3.stat.inference.MannWhitneyUTest;
import org.apache.commons.math3.stat.inference.TTest;

/**
 * Pairwise comparison between benchmark implementations using both parametric and non-parametric
 * tests with effect sizes and Bonferroni correction.
 */
public final class ComparisonAnalyzer {

  private static final int MAX_COMPARISON_SAMPLES = 50_000;

  private final double alpha;

  public ComparisonAnalyzer(double alpha) {
    this.alpha = alpha;
  }

  /**
   * Generate all pairwise comparisons for results sharing the same benchmark method. Groups by
   * (benchmark, non-impl params), then compares each pair of implementations.
   *
   * @param results all JMH results
   * @param implParamName the parameter name that identifies the implementation (e.g., "impl" or
   *     "mode")
   * @return list of pairwise comparisons
   */
  public List<BenchmarkComparison> compareAll(List<JmhResult> results, String implParamName) {
    // Group by (benchmark method, other params excluding implParamName)
    Map<String, List<JmhResult>> groups =
        results.stream().collect(Collectors.groupingBy(r -> groupKey(r, implParamName)));

    // Count total comparisons for Bonferroni correction
    int totalComparisons = 0;
    for (List<JmhResult> group : groups.values()) {
      Set<String> impls =
          group.stream()
              .map(r -> r.param(implParamName))
              .filter(Objects::nonNull)
              .collect(Collectors.toCollection(TreeSet::new));
      totalComparisons += impls.size() * (impls.size() - 1) / 2;
    }
    int bonferroniDivisor = Math.max(1, totalComparisons);

    List<BenchmarkComparison> comparisons = new ArrayList<>();

    for (var entry : groups.entrySet()) {
      List<JmhResult> group = entry.getValue();
      Map<String, JmhResult> byImpl = new LinkedHashMap<>();
      for (JmhResult r : group) {
        String impl = r.param(implParamName);
        if (impl != null) byImpl.put(impl, r);
      }

      List<String> impls = new ArrayList<>(byImpl.keySet());
      for (int i = 0; i < impls.size(); i++) {
        for (int j = i + 1; j < impls.size(); j++) {
          JmhResult a = byImpl.get(impls.get(i));
          JmhResult b = byImpl.get(impls.get(j));
          comparisons.add(
              compare(a, b, impls.get(i), impls.get(j), implParamName, bonferroniDivisor));
        }
      }
    }

    return comparisons;
  }

  private BenchmarkComparison compare(
      JmhResult a,
      JmhResult b,
      String implA,
      String implB,
      String implParamName,
      int bonferroniDivisor) {
    double[] samplesA = a.allSamples();
    double[] samplesB = b.allSamples();

    // Full samples for descriptive stats (O(n), fast)
    DescriptiveStatistics dsA = new DescriptiveStatistics(samplesA);
    DescriptiveStatistics dsB = new DescriptiveStatistics(samplesB);
    double meanA = dsA.getMean();
    double meanB = dsB.getMean();
    double diffPercent = meanA > 0 ? ((meanB - meanA) / meanA) * 100.0 : 0;

    // Subsample for expensive statistical tests (histogram expansion can produce >1M samples)
    double[] testA = subsample(samplesA);
    double[] testB = subsample(samplesB);

    // Welch's t-test
    double welchP = welchTTest(testA, testB);

    // Mann-Whitney U test
    double mwP = mannWhitneyU(testA, testB);

    // Cohen's d (pooled) — uses full descriptive stats, no n*m cost
    double cohensD = computeCohensD(dsA, dsB);
    String cohensMag = cohensMagnitude(Math.abs(cohensD));

    // Cliff's delta — O(n*m), must use subsampled data
    double cliffsDelta = computeCliffsDelta(testA, testB);
    String cliffsMag = cliffsMagnitude(Math.abs(cliffsDelta));

    // Bonferroni-corrected alpha
    double adjustedAlpha = alpha / bonferroniDivisor;

    // Significance: at least one test below adjusted alpha
    boolean significant = welchP < adjustedAlpha || mwP < adjustedAlpha;

    // Agreement: both tests agree on significance direction
    boolean testsAgree = (welchP < adjustedAlpha) == (mwP < adjustedAlpha);

    // Build param key (non-impl params)
    String paramKey = buildParamKey(a, implParamName);

    return new BenchmarkComparison(
        a.benchmark(),
        paramKey,
        implA,
        implB,
        meanA,
        meanB,
        diffPercent,
        welchP,
        mwP,
        cohensD,
        cliffsDelta,
        adjustedAlpha,
        significant,
        cohensMag,
        cliffsMag,
        testsAgree,
        a.scoreUnit());
  }

  private double welchTTest(double[] a, double[] b) {
    if (a.length < 2 || b.length < 2) return 1.0;
    try {
      return new TTest().tTest(a, b);
    } catch (Exception e) {
      return 1.0;
    }
  }

  private double mannWhitneyU(double[] a, double[] b) {
    if (a.length < 2 || b.length < 2) return 1.0;
    try {
      return new MannWhitneyUTest().mannWhitneyUTest(a, b);
    } catch (Exception e) {
      return 1.0;
    }
  }

  /**
   * Cohen's d using pooled standard deviation: d = (meanA - meanB) / s_pooled s_pooled =
   * sqrt(((n_A-1)*s_A^2 + (n_B-1)*s_B^2) / (n_A + n_B - 2))
   */
  private double computeCohensD(DescriptiveStatistics dsA, DescriptiveStatistics dsB) {
    long nA = dsA.getN();
    long nB = dsB.getN();
    if (nA < 2 || nB < 2) return 0;

    double sA = dsA.getStandardDeviation();
    double sB = dsB.getStandardDeviation();
    double pooledVar = ((nA - 1) * sA * sA + (nB - 1) * sB * sB) / (nA + nB - 2);
    double sPooled = Math.sqrt(pooledVar);
    if (sPooled == 0) return 0;

    return (dsA.getMean() - dsB.getMean()) / sPooled;
  }

  /**
   * Cliff's delta: proportion of pairs where A > B minus proportion where A < B. δ = (#(a_i > b_j)
   * - #(a_i < b_j)) / (n_A × n_B)
   */
  private double computeCliffsDelta(double[] a, double[] b) {
    if (a.length == 0 || b.length == 0) return 0;
    long more = 0, less = 0;
    for (double ai : a) {
      for (double bj : b) {
        if (ai > bj) more++;
        else if (ai < bj) less++;
      }
    }
    return (double) (more - less) / ((long) a.length * b.length);
  }

  /** Cohen's d magnitude thresholds. */
  private String cohensMagnitude(double absD) {
    if (absD < 0.2) return "negligible";
    if (absD < 0.5) return "small";
    if (absD < 0.8) return "medium";
    return "large";
  }

  /** Cliff's delta magnitude thresholds. */
  private String cliffsMagnitude(double absDelta) {
    if (absDelta < 0.147) return "negligible";
    if (absDelta < 0.33) return "small";
    if (absDelta < 0.474) return "medium";
    return "large";
  }

  /** Subsample large arrays to cap computational cost of pairwise tests. */
  private static double[] subsample(double[] samples) {
    if (samples.length <= MAX_COMPARISON_SAMPLES) return samples;
    Random rng = new Random(42);
    double[] sub = new double[MAX_COMPARISON_SAMPLES];
    for (int i = 0; i < MAX_COMPARISON_SAMPLES; i++) {
      sub[i] = samples[rng.nextInt(samples.length)];
    }
    return sub;
  }

  /** Grouping key: benchmark name + all params except the impl param. */
  private String groupKey(JmhResult r, String implParamName) {
    StringBuilder sb = new StringBuilder(r.benchmark());
    if (r.params() != null) {
      r.params().entrySet().stream()
          .filter(e -> !e.getKey().equals(implParamName))
          .sorted(Map.Entry.comparingByKey())
          .forEach(e -> sb.append('|').append(e.getKey()).append('=').append(e.getValue()));
    }
    return sb.toString();
  }

  private String buildParamKey(JmhResult r, String implParamName) {
    if (r.params() == null) return "";
    return r.params().entrySet().stream()
        .filter(e -> !e.getKey().equals(implParamName))
        .sorted(Map.Entry.comparingByKey())
        .map(e -> e.getKey() + "=" + e.getValue())
        .collect(Collectors.joining(", "));
  }
}
