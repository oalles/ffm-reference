package es.omarall.bench.report.model;

import java.util.List;
import java.util.Map;

/**
 * Parsed JMH JSON entry representing a single benchmark result (one benchmark method × one
 * parameter combination).
 *
 * @param benchmark fully-qualified benchmark method name
 * @param mode JMH mode (e.g., "sample", "avgt")
 * @param threads number of threads
 * @param forks number of forks
 * @param warmupIterations warmup iterations
 * @param warmupTime warmup time per iteration (e.g., "1 s")
 * @param measureIterations measurement iterations
 * @param measureTime measurement time per iteration (e.g., "3 s")
 * @param scoreUnit unit of the primary score (e.g., "us/op")
 * @param params benchmark parameters (e.g., impl→J2MOD, quantity→32)
 * @param primaryScore primary metric score (mean)
 * @param primaryScoreError score error (±)
 * @param primaryScoreCI confidence interval [low, high]
 * @param percentiles percentile map (e.g., "p0.50"→123.4)
 * @param rawData per-fork raw sample data; outer list = forks, inner list = samples
 * @param jmhVersion JMH version string
 * @param jvmVersion JVM version string
 * @param jdkVersion JDK version string
 */
public record JmhResult(
    String benchmark,
    String mode,
    int threads,
    int forks,
    int warmupIterations,
    String warmupTime,
    int measureIterations,
    String measureTime,
    String scoreUnit,
    Map<String, String> params,
    double primaryScore,
    double primaryScoreError,
    double[] primaryScoreCI,
    Map<String, Double> percentiles,
    List<List<Double>> rawData,
    String jmhVersion,
    String jvmVersion,
    String jdkVersion) {

  /** Returns the short benchmark name (method name only). */
  public String shortName() {
    int dot = benchmark.lastIndexOf('.');
    return dot >= 0 ? benchmark.substring(dot + 1) : benchmark;
  }

  /** Returns the benchmark class simple name. */
  public String className() {
    int dot = benchmark.lastIndexOf('.');
    String prefix = dot >= 0 ? benchmark.substring(0, dot) : benchmark;
    int dot2 = prefix.lastIndexOf('.');
    return dot2 >= 0 ? prefix.substring(dot2 + 1) : prefix;
  }

  /** Returns a specific param value, or null if not present. */
  public String param(String key) {
    return params != null ? params.get(key) : null;
  }

  /** Returns all raw samples flattened across forks. */
  public double[] allSamples() {
    if (rawData == null) return new double[0];
    return rawData.stream()
        .flatMapToDouble(fork -> fork.stream().mapToDouble(Double::doubleValue))
        .toArray();
  }
}
