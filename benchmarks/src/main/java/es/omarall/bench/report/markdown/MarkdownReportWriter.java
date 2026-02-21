package es.omarall.bench.report.markdown;

import es.omarall.bench.report.model.BenchmarkComparison;
import es.omarall.bench.report.model.JmhResult;
import es.omarall.bench.report.model.StatsSummary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Assembles a Markdown benchmark report with tables, chart references, statistical results, and
 * methodology documentation.
 */
public final class MarkdownReportWriter {

  private final double alpha;
  private final int bootstrapIterations;

  public MarkdownReportWriter(double alpha, int bootstrapIterations) {
    this.alpha = alpha;
    this.bootstrapIterations = bootstrapIterations;
  }

  /**
   * Write the complete Markdown report.
   *
   * @param outputFile path to the output .md file
   * @param results parsed JMH results
   * @param summaries per-result statistical summaries
   * @param comparisons pairwise comparisons (cross-library)
   * @param overheadComps pairwise comparisons (internal overhead VT vs PLATFORM)
   * @param chartPaths map of chart title → relative image path
   * @param inputFileName name of the input JSON file
   */
  public void write(
      Path outputFile,
      List<JmhResult> results,
      List<StatsSummary> summaries,
      List<BenchmarkComparison> comparisons,
      List<BenchmarkComparison> overheadComps,
      Map<String, String> chartPaths,
      String inputFileName)
      throws IOException {

    StringBuilder md = new StringBuilder();

    writeHeader(md, results, inputFileName);
    writeExecutiveSummary(md, comparisons, overheadComps);
    writeMethodology(md, results);

    // Cross-library sections
    writeCrossLibrarySection(
        md,
        "1",
        "Cross-Library Read Performance",
        "CrossLibraryReadBenchmark",
        results,
        summaries,
        comparisons,
        chartPaths);
    writeCrossLibrarySection(
        md,
        "2",
        "Cross-Library Write Performance",
        "CrossLibraryWriteBenchmark",
        results,
        summaries,
        comparisons,
        chartPaths);
    writeCrossLibrarySection(
        md,
        "3",
        "Concurrent Read Performance",
        "CrossLibraryReadConcurrentBenchmark",
        results,
        summaries,
        comparisons,
        chartPaths);

    // Internal overhead section
    writeOverheadSection(md, results, summaries, overheadComps, chartPaths);

    writeAppendices(md, summaries, comparisons, overheadComps, results);

    Files.writeString(outputFile, md.toString());
  }

  private void writeHeader(StringBuilder md, List<JmhResult> results, String inputFileName) {
    md.append("# Benchmark Report — Modbus TCP Client Performance Analysis\n\n");

    md.append("| Property | Value |\n|---|---|\n");
    md.append("| Date | ")
        .append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
        .append(" |\n");
    md.append("| Input file | `").append(inputFileName).append("` |\n");
    md.append("| Significance level (α) | ").append(alpha).append(" |\n");
    md.append("| Bootstrap iterations | ").append(bootstrapIterations).append(" |\n");

    results.stream()
        .findFirst()
        .ifPresent(
            r -> {
              if (r.jmhVersion() != null)
                md.append("| JMH version | ").append(r.jmhVersion()).append(" |\n");
              if (r.jdkVersion() != null)
                md.append("| JDK version | ").append(r.jdkVersion()).append(" |\n");
              if (r.jvmVersion() != null)
                md.append("| JVM version | ").append(r.jvmVersion()).append(" |\n");
            });
    md.append("\n---\n\n");
  }

  private void writeExecutiveSummary(
      StringBuilder md,
      List<BenchmarkComparison> comparisons,
      List<BenchmarkComparison> overheadComps) {
    md.append("## Executive Summary\n\n");

    if (comparisons.isEmpty() && overheadComps.isEmpty()) {
      md.append(
          "No pairwise comparisons were generated (single implementation or insufficient data).\n\n");
      return;
    }

    // Summarize significant findings
    List<BenchmarkComparison> significant =
        comparisons.stream().filter(BenchmarkComparison::significant).toList();

    if (significant.isEmpty()) {
      md.append("No statistically significant differences were found between implementations ");
      md.append("after Bonferroni correction at α = ").append(alpha).append(".\n\n");
    } else {
      md.append("**Key findings** (statistically significant after Bonferroni correction):\n\n");
      for (BenchmarkComparison c : significant) {
        boolean invert = isHigherBetter(c.scoreUnit());
        String faster = (c.diffPercent() < 0) != invert ? c.implB() : c.implA();
        String slower = (c.diffPercent() < 0) != invert ? c.implA() : c.implB();
        double absDiff = Math.abs(c.diffPercent());
        md.append(
            String.format(
                "- **%s** [%s]: %s is %.1f%% faster than %s "
                    + "(Cohen's d: %s, Cliff's δ: %s, tests %s)%n",
                classNameFromBenchmark(c.benchmark()),
                c.paramKey(),
                faster,
                absDiff,
                slower,
                c.cohensMagnitude(),
                c.cliffsMagnitude(),
                c.testsAgree() ? "agree" : "disagree — see discussion"));
      }
      md.append("\n");
    }

    if (!overheadComps.isEmpty()) {
      List<BenchmarkComparison> sigOverhead =
          overheadComps.stream().filter(BenchmarkComparison::significant).toList();
      if (!sigOverhead.isEmpty()) {
        md.append("**Internal overhead** (VT vs PLATFORM):\n\n");
        for (BenchmarkComparison c : sigOverhead) {
          boolean invert = isHigherBetter(c.scoreUnit());
          String faster = (c.diffPercent() < 0) != invert ? c.implB() : c.implA();
          double absDiff = Math.abs(c.diffPercent());
          md.append(
              String.format(
                  "- [%s]: %s mode is %.1f%% faster (%s effect)%n",
                  c.paramKey(), faster, absDiff, c.cohensMagnitude()));
        }
        md.append("\n");
      }
    }

    md.append("---\n\n");
  }

  private void writeMethodology(StringBuilder md, List<JmhResult> results) {
    md.append("## Methodology\n\n");
    md.append("### Benchmark Configuration\n\n");

    // Build config table from first result of each benchmark class
    Map<String, JmhResult> byClass = new LinkedHashMap<>();
    for (JmhResult r : results) {
      byClass.putIfAbsent(r.className(), r);
    }

    md.append("| Benchmark | Mode | Forks | Warmup | Measurement | Threads |\n");
    md.append("|---|---|---|---|---|---|\n");
    for (var entry : byClass.entrySet()) {
      JmhResult r = entry.getValue();
      md.append(
          String.format(
              "| %s | %s | %d | %d × %s | %d × %s | %d |%n",
              entry.getKey(),
              r.mode(),
              r.forks(),
              r.warmupIterations(),
              r.warmupTime(),
              r.measureIterations(),
              r.measureTime(),
              r.threads()));
    }

    md.append("\n### Statistical Methods\n\n");
    md.append("| Test | Type | Purpose |\n|---|---|---|\n");
    md.append("| Welch's t-test | Parametric | Tests mean difference significance |\n");
    md.append(
        "| Mann-Whitney U | Non-parametric | Tests stochastic dominance (robust to skew) |\n");
    md.append("| Cohen's d | Parametric effect size | Quantifies magnitude of difference |\n");
    md.append(
        "| Cliff's delta | Non-parametric effect size | Ordinal effect size (robust to skew) |\n");
    md.append("| Bonferroni correction | Multiple testing | Controls family-wise error rate |\n");
    md.append(
        "| Kolmogorov-Smirnov | Normality test | Assesses parametric assumption validity |\n");
    md.append(
        String.format(
            "| Bootstrap (percentile method) | Resampling | %,d iterations for p50/p95/p99/p99.9 CIs |%n",
            bootstrapIterations));

    md.append("\n**Dual testing protocol**: when parametric and non-parametric tests agree, ");
    md.append(
        "the conclusion is robust. When they disagree, the distribution shape is discussed.\n\n");
    md.append("**Effect size thresholds**:\n");
    md.append("- Cohen's d: |d| < 0.2 negligible, < 0.5 small, < 0.8 medium, ≥ 0.8 large\n");
    md.append(
        "- Cliff's δ: |δ| < 0.147 negligible, < 0.33 small, < 0.474 medium, ≥ 0.474 large\n\n");
    md.append("---\n\n");
  }

  private void writeCrossLibrarySection(
      StringBuilder md,
      String sectionNum,
      String title,
      String benchmarkClassName,
      List<JmhResult> allResults,
      List<StatsSummary> allSummaries,
      List<BenchmarkComparison> allComparisons,
      Map<String, String> chartPaths) {
    List<StatsSummary> summaries =
        allSummaries.stream()
            .filter(s -> classNameFromBenchmark(s.benchmark()).equals(benchmarkClassName))
            .toList();
    List<BenchmarkComparison> comparisons =
        allComparisons.stream()
            .filter(c -> classNameFromBenchmark(c.benchmark()).equals(benchmarkClassName))
            .toList();

    if (summaries.isEmpty()) return;

    md.append("## ").append(sectionNum).append(". ").append(title).append("\n\n");

    // Box plot chart
    writeChartRef(md, chartPaths, benchmarkClassName + " — Latency Distribution");

    // Latency distribution table
    md.append("### ").append(sectionNum).append(".1 Latency Distribution\n\n");
    md.append("| Impl | Params | n | p50 | p95 | p99 | p99.9 | Mean ± StdDev | Unit |\n");
    md.append("|---|---|---:|---:|---:|---:|---:|---|---|\n");
    for (StatsSummary s : summaries) {
      String impl = s.params() != null ? s.params().getOrDefault("impl", "—") : "—";
      String paramStr = paramString(s.params(), "impl");
      md.append(
          String.format(
              "| %s | %s | %,d | %.2f | %.2f | %.2f | %.2f | %.2f ± %.2f | %s |%n",
              impl,
              paramStr,
              s.sampleCount(),
              s.p50(),
              s.p95(),
              s.p99(),
              s.p999(),
              s.mean(),
              s.stdDev(),
              s.scoreUnit()));
    }
    md.append("\n");

    // Statistical comparison table
    if (!comparisons.isEmpty()) {
      md.append("### ").append(sectionNum).append(".2 Statistical Comparison\n\n");
      md.append("| Params | ")
          .append(comparisons.getFirst().implA())
          .append(" (mean) | ")
          .append(comparisons.getFirst().implB())
          .append(" (mean) | Diff% | Welch p | MW p | Cohen's d | Cliff's δ | Sig? | Agree? |\n");
      md.append("|---|---:|---:|---:|---:|---:|---:|---:|---|---|\n");
      for (BenchmarkComparison c : comparisons) {
        md.append(
            String.format(
                "| %s | %.2f | %.2f | %+.1f%% | %.2e | %.2e | %.3f (%s) | %.3f (%s) | %s | %s |%n",
                c.paramKey(),
                c.meanA(),
                c.meanB(),
                c.diffPercent(),
                c.welchPValue(),
                c.mannWhitneyPValue(),
                c.cohensD(),
                c.cohensMagnitude(),
                c.cliffsDelta(),
                c.cliffsMagnitude(),
                c.significant() ? "**YES**" : "no",
                c.testsAgree() ? "yes" : "**NO**"));
      }
      md.append("\n*Adjusted α (Bonferroni) = ")
          .append(String.format("%.4f", comparisons.getFirst().adjustedAlpha()));
      md.append("*\n\n");
    }

    // p99 bar chart
    writeChartRef(md, chartPaths, benchmarkClassName + " — p99 Comparison");

    // Bootstrap CI table
    md.append("### ").append(sectionNum).append(".3 Percentile Analysis (Bootstrap CIs)\n\n");
    md.append("| Impl | Params | Percentile | Value | 95% CI Low | 95% CI High |\n");
    md.append("|---|---|---|---:|---:|---:|\n");
    for (StatsSummary s : summaries) {
      String impl = s.params() != null ? s.params().getOrDefault("impl", "—") : "—";
      String paramStr = paramString(s.params(), "impl");
      for (var ciEntry : s.bootstrapCIs().entrySet()) {
        double[] ci = ciEntry.getValue();
        double value =
            switch (ciEntry.getKey()) {
              case "p50" -> s.p50();
              case "p95" -> s.p95();
              case "p99" -> s.p99();
              case "p99.9" -> s.p999();
              default -> 0;
            };
        md.append(
            String.format(
                "| %s | %s | %s | %.2f | %.2f | %.2f |%n",
                impl, paramStr, ciEntry.getKey(), value, ci[0], ci[1]));
      }
    }
    md.append("\n");

    // Scaling chart
    writeChartRef(md, chartPaths, benchmarkClassName + " — Payload Scaling");

    md.append("### ").append(sectionNum).append(".4 Payload Scaling\n\n");
    md.append("See scaling chart above for p50 latency vs payload size per implementation.\n\n");

    // Cross-fork consistency
    md.append("### ").append(sectionNum).append(".5 Cross-Fork Consistency\n\n");
    md.append("| Impl | Params | Fork Means | CV | Consistent? |\n");
    md.append("|---|---|---|---:|---|\n");
    for (StatsSummary s : summaries) {
      String impl = s.params() != null ? s.params().getOrDefault("impl", "—") : "—";
      String paramStr = paramString(s.params(), "impl");
      String forkMeansStr =
          Arrays.stream(s.perForkMeans())
              .mapToObj(v -> String.format("%.2f", v))
              .collect(Collectors.joining(", "));
      md.append(
          String.format(
              "| %s | %s | [%s] | %.3f | %s |%n",
              impl,
              paramStr,
              forkMeansStr,
              s.forkCV(),
              s.forksConsistent() ? "yes" : "**NO — unstable**"));
    }
    md.append("\n---\n\n");
  }

  private void writeOverheadSection(
      StringBuilder md,
      List<JmhResult> allResults,
      List<StatsSummary> allSummaries,
      List<BenchmarkComparison> overheadComps,
      Map<String, String> chartPaths) {
    List<StatsSummary> summaries =
        allSummaries.stream()
            .filter(s -> classNameFromBenchmark(s.benchmark()).equals("InternalOverheadBenchmark"))
            .toList();

    if (summaries.isEmpty()) return;

    md.append("## 4. Internal Overhead — mymodbus (VT vs PLATFORM)\n\n");

    writeChartRef(md, chartPaths, "Internal Overhead — VT vs PLATFORM");

    md.append("### 4.1 Latency by Configuration\n\n");
    md.append("| Mode | Sessions | Qty | n | Mean | Median | p99 | StdDev | Unit |\n");
    md.append("|---|---|---|---:|---:|---:|---:|---:|---|\n");
    for (StatsSummary s : summaries) {
      Map<String, String> p = s.params() != null ? s.params() : Map.of();
      md.append(
          String.format(
              "| %s | %s | %s | %,d | %.2f | %.2f | %.2f | %.2f | %s |%n",
              p.getOrDefault("mode", "—"),
              p.getOrDefault("sessions", "—"),
              p.getOrDefault("qty", "—"),
              s.sampleCount(),
              s.mean(),
              s.median(),
              s.p99(),
              s.stdDev(),
              s.scoreUnit()));
    }
    md.append("\n");

    if (!overheadComps.isEmpty()) {
      md.append("### 4.2 VT vs PLATFORM Comparison\n\n");
      md.append(
          "| Params | VT (mean) | PLATFORM (mean) | Diff% | Welch p | MW p | Cohen's d | Sig? |\n");
      md.append("|---|---:|---:|---:|---:|---:|---:|---|\n");
      for (BenchmarkComparison c : overheadComps) {
        md.append(
            String.format(
                "| %s | %.2f | %.2f | %+.1f%% | %.2e | %.2e | %.3f (%s) | %s |%n",
                c.paramKey(),
                c.meanA(),
                c.meanB(),
                c.diffPercent(),
                c.welchPValue(),
                c.mannWhitneyPValue(),
                c.cohensD(),
                c.cohensMagnitude(),
                c.significant() ? "**YES**" : "no"));
      }
      md.append("\n");
    }

    md.append("---\n\n");
  }

  private void writeAppendices(
      StringBuilder md,
      List<StatsSummary> summaries,
      List<BenchmarkComparison> comparisons,
      List<BenchmarkComparison> overheadComps,
      List<JmhResult> results) {
    // Appendix A: Raw data summary
    md.append("## Appendix A: Raw Data Summary\n\n");
    md.append("| Benchmark | Params | Samples | Mean | Median | StdDev | Min | Max | Normal? |\n");
    md.append("|---|---|---:|---:|---:|---:|---:|---:|---|\n");
    for (StatsSummary s : summaries) {
      md.append(
          String.format(
              "| %s | %s | %,d | %.2f | %.2f | %.2f | %.2f | %.2f | %s |%n",
              classNameFromBenchmark(s.benchmark()),
              fullParamString(s.params()),
              s.sampleCount(),
              s.mean(),
              s.median(),
              s.stdDev(),
              s.min(),
              s.max(),
              s.isNormal() ? "yes" : "no (p=" + String.format("%.2e", s.normalityPValue()) + ")"));
    }
    md.append("\n");

    // Appendix B: All pairwise comparisons
    md.append("## Appendix B: All Pairwise Comparisons\n\n");
    List<BenchmarkComparison> allComps = new ArrayList<>(comparisons);
    allComps.addAll(overheadComps);
    if (allComps.isEmpty()) {
      md.append("No pairwise comparisons available.\n\n");
    } else {
      md.append(
          "| Benchmark | Params | A | B | Mean A | Mean B | Diff% | Welch p | MW p | Cohen's d | Cliff's δ | α_adj | Sig? |\n");
      md.append("|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---|\n");
      for (BenchmarkComparison c : allComps) {
        md.append(
            String.format(
                "| %s | %s | %s | %s | %.2f | %.2f | %+.1f%% | %.2e | %.2e | %.3f | %.3f | %.4f | %s |%n",
                classNameFromBenchmark(c.benchmark()),
                c.paramKey(),
                c.implA(),
                c.implB(),
                c.meanA(),
                c.meanB(),
                c.diffPercent(),
                c.welchPValue(),
                c.mannWhitneyPValue(),
                c.cohensD(),
                c.cliffsDelta(),
                c.adjustedAlpha(),
                c.significant() ? "YES" : "no"));
      }
      md.append("\n");
    }

    // Appendix C: Environment notes
    md.append("## Appendix C: Environment Notes\n\n");
    results.stream()
        .findFirst()
        .ifPresent(
            r -> {
              if (r.jdkVersion() != null)
                md.append("- **JDK**: ").append(r.jdkVersion()).append("\n");
              if (r.jvmVersion() != null)
                md.append("- **JVM**: ").append(r.jvmVersion()).append("\n");
              if (r.jmhVersion() != null)
                md.append("- **JMH**: ").append(r.jmhVersion()).append("\n");
            });
    md.append("- **Analysis alpha**: ").append(alpha).append("\n");
    md.append("- **Bootstrap iterations**: ").append(bootstrapIterations).append("\n");
    md.append("\n---\n\n");
    md.append("*Report generated by `es.omarall.bench.report.BenchmarkReportGenerator`*\n");
  }

  private void writeChartRef(StringBuilder md, Map<String, String> chartPaths, String chartTitle) {
    String path = chartPaths.get(chartTitle);
    if (path != null) {
      md.append("![").append(chartTitle).append("](").append(path).append(")\n\n");
    }
  }

  private String paramString(Map<String, String> params, String excludeKey) {
    if (params == null) return "—";
    return params.entrySet().stream()
        .filter(e -> !e.getKey().equals(excludeKey))
        .map(e -> e.getKey() + "=" + e.getValue())
        .collect(Collectors.joining(", "));
  }

  private String fullParamString(Map<String, String> params) {
    if (params == null || params.isEmpty()) return "—";
    return params.entrySet().stream()
        .map(e -> e.getKey() + "=" + e.getValue())
        .collect(Collectors.joining(", "));
  }

  /**
   * Returns true if a higher score value means better performance (e.g., throughput: ops/s,
   * ops/us). Returns false for latency units where lower is better (e.g., us/op, ms/op).
   */
  private static boolean isHigherBetter(String scoreUnit) {
    return scoreUnit != null && (scoreUnit.contains("ops/") || scoreUnit.endsWith("op/s"));
  }

  private String classNameFromBenchmark(String benchmark) {
    int dot = benchmark.lastIndexOf('.');
    String prefix = dot >= 0 ? benchmark.substring(0, dot) : benchmark;
    int dot2 = prefix.lastIndexOf('.');
    return dot2 >= 0 ? prefix.substring(dot2 + 1) : prefix;
  }
}
