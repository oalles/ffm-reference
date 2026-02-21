package es.omarall.bench.report.model;

/**
 * Pairwise comparison result between two benchmark implementations.
 *
 * @param benchmark benchmark name (class.method)
 * @param paramKey parameter combination string (e.g., "quantity=32")
 * @param implA first implementation name
 * @param implB second implementation name
 * @param meanA mean of implementation A
 * @param meanB mean of implementation B
 * @param diffPercent relative difference: (meanB - meanA) / meanA × 100
 * @param welchPValue Welch's t-test p-value (parametric)
 * @param mannWhitneyPValue Mann-Whitney U test p-value (non-parametric)
 * @param cohensD Cohen's d effect size (parametric)
 * @param cliffsDelta Cliff's delta effect size (ordinal, non-parametric)
 * @param adjustedAlpha Bonferroni-corrected significance threshold
 * @param significant whether at least one test is significant after correction
 * @param cohensMagnitude effect size label for Cohen's d (negligible/small/medium/large)
 * @param cliffsMagnitude effect size label for Cliff's delta
 * @param testsAgree whether parametric and non-parametric tests agree on significance
 * @param scoreUnit unit string (e.g., "us/op")
 */
public record BenchmarkComparison(
    String benchmark,
    String paramKey,
    String implA,
    String implB,
    double meanA,
    double meanB,
    double diffPercent,
    double welchPValue,
    double mannWhitneyPValue,
    double cohensD,
    double cliffsDelta,
    double adjustedAlpha,
    boolean significant,
    String cohensMagnitude,
    String cliffsMagnitude,
    boolean testsAgree,
    String scoreUnit) {}
