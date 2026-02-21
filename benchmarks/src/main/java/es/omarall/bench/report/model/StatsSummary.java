package es.omarall.bench.report.model;

import java.util.Map;

/**
 * Descriptive statistics summary for a single benchmark result, including bootstrap confidence
 * intervals, normality assessment, and cross-fork consistency.
 *
 * @param benchmark benchmark identifier (class.method)
 * @param params parameter map for this result
 * @param sampleCount total number of raw samples
 * @param mean arithmetic mean
 * @param median p50
 * @param stdDev standard deviation
 * @param cv coefficient of variation (stdDev / mean)
 * @param min minimum value
 * @param max maximum value
 * @param p50 50th percentile
 * @param p95 95th percentile
 * @param p99 99th percentile
 * @param p999 99.9th percentile
 * @param bootstrapCIs bootstrap confidence intervals keyed by percentile name (e.g., "p50" → [low,
 *     high])
 * @param normalityPValue Kolmogorov-Smirnov test p-value against fitted normal
 * @param isNormal whether distribution appears normal (p > alpha)
 * @param perForkMeans mean per fork
 * @param forkCV coefficient of variation across fork means
 * @param forksConsistent true if forkCV ≤ 0.10 (10%)
 * @param scoreUnit unit string (e.g., "us/op")
 */
public record StatsSummary(
    String benchmark,
    Map<String, String> params,
    long sampleCount,
    double mean,
    double median,
    double stdDev,
    double cv,
    double min,
    double max,
    double p50,
    double p95,
    double p99,
    double p999,
    Map<String, double[]> bootstrapCIs,
    double normalityPValue,
    boolean isNormal,
    double[] perForkMeans,
    double forkCV,
    boolean forksConsistent,
    String scoreUnit) {}
