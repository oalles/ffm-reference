package es.omarall.bench.report;

import es.omarall.bench.report.chart.ChartGenerator;
import es.omarall.bench.report.markdown.MarkdownReportWriter;
import es.omarall.bench.report.model.BenchmarkComparison;
import es.omarall.bench.report.model.JmhResult;
import es.omarall.bench.report.model.StatsSummary;
import es.omarall.bench.report.parse.JmhJsonParser;
import es.omarall.bench.report.stats.ComparisonAnalyzer;
import es.omarall.bench.report.stats.DistributionAnalyzer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Main entry point: parses JMH JSON, runs statistical analysis, generates charts (PNG), and outputs
 * a Markdown report.
 *
 * <p>Usage:
 *
 * <pre>
 * java --enable-preview -Djava.awt.headless=true \
 *      -cp benchmarks/target/benchmarks.jar \
 *      es.omarall.bench.report.BenchmarkReportGenerator \
 *      --input results.json --output report/
 * </pre>
 */
public final class BenchmarkReportGenerator {

  private static final double DEFAULT_ALPHA = 0.05;
  private static final int DEFAULT_BOOTSTRAP = 10_000;

  public static void main(String[] args) throws Exception {
    // Parse CLI arguments
    Path inputFile = null;
    Path outputDir = null;
    double alpha = DEFAULT_ALPHA;
    int bootstrapIterations = DEFAULT_BOOTSTRAP;

    for (int i = 0; i < args.length; i++) {
      switch (args[i]) {
        case "--input" -> inputFile = Path.of(args[++i]);
        case "--output" -> outputDir = Path.of(args[++i]);
        case "--alpha" -> alpha = Double.parseDouble(args[++i]);
        case "--bootstrap-iterations" -> bootstrapIterations = Integer.parseInt(args[++i]);
        default -> {
          if (args[i].startsWith("--")) {
            System.err.println("Unknown option: " + args[i]);
            printUsage();
            System.exit(1);
          }
        }
      }
    }

    if (inputFile == null || outputDir == null) {
      printUsage();
      System.exit(1);
      return;
    }

    if (!Files.exists(inputFile)) {
      System.err.println("Input file not found: " + inputFile);
      System.exit(1);
      return;
    }

    new BenchmarkReportGenerator().generate(inputFile, outputDir, alpha, bootstrapIterations);
  }

  /** Run the full report generation pipeline. */
  public void generate(Path inputFile, Path outputDir, double alpha, int bootstrapIterations)
      throws IOException {
    Files.createDirectories(outputDir);

    System.out.println("[1/5] Parsing JMH JSON: " + inputFile);
    List<JmhResult> results = JmhJsonParser.parse(inputFile);
    System.out.println("      Parsed " + results.size() + " benchmark results");

    // Partition results: cross-library vs internal overhead
    List<JmhResult> crossLibrary = results.stream().filter(r -> r.param("impl") != null).toList();
    List<JmhResult> internal =
        results.stream().filter(r -> r.param("mode") != null && r.param("impl") == null).toList();

    System.out.println("[2/5] Running statistical analysis...");
    DistributionAnalyzer distAnalyzer = new DistributionAnalyzer(alpha, bootstrapIterations);
    List<StatsSummary> allSummaries = distAnalyzer.analyzeAll(results);
    System.out.println("      Computed " + allSummaries.size() + " statistical summaries");

    ComparisonAnalyzer compAnalyzer = new ComparisonAnalyzer(alpha);
    List<BenchmarkComparison> crossLibComps =
        crossLibrary.isEmpty() ? List.of() : compAnalyzer.compareAll(crossLibrary, "impl");
    List<BenchmarkComparison> overheadComps =
        internal.isEmpty() ? List.of() : compAnalyzer.compareAll(internal, "mode");
    System.out.println("      Generated " + crossLibComps.size() + " cross-library comparisons");
    System.out.println(
        "      Generated " + overheadComps.size() + " internal overhead comparisons");

    System.out.println("[3/5] Generating charts...");
    Map<String, String> allCharts = new LinkedHashMap<>();
    ChartGenerator chartGen = new ChartGenerator(outputDir.resolve("charts"));

    if (!crossLibrary.isEmpty()) {
      allCharts.putAll(chartGen.generateBoxPlots(crossLibrary, "impl"));

      List<StatsSummary> crossSummaries =
          allSummaries.stream()
              .filter(s -> s.params() != null && s.params().containsKey("impl"))
              .toList();
      allCharts.putAll(chartGen.generateP99BarCharts(crossSummaries, "impl"));

      // Determine the quantity param name
      String qtyParam =
          crossLibrary.stream()
              .flatMap(r -> r.params().keySet().stream())
              .filter(k -> !k.equals("impl"))
              .findFirst()
              .orElse("quantity");
      allCharts.putAll(chartGen.generateScalingCharts(crossSummaries, "impl", qtyParam));
    }

    if (!internal.isEmpty()) {
      List<StatsSummary> internalSummaries =
          allSummaries.stream()
              .filter(
                  s ->
                      s.params() != null
                          && s.params().containsKey("mode")
                          && !s.params().containsKey("impl"))
              .toList();
      allCharts.putAll(chartGen.generateOverheadBarChart(internalSummaries));
    }
    System.out.println("      Generated " + allCharts.size() + " charts");

    System.out.println("[4/5] Writing Markdown report...");
    MarkdownReportWriter writer = new MarkdownReportWriter(alpha, bootstrapIterations);
    Path reportFile = outputDir.resolve("BENCHMARK_REPORT.md");
    writer.write(
        reportFile,
        results,
        allSummaries,
        crossLibComps,
        overheadComps,
        allCharts,
        inputFile.getFileName().toString());

    System.out.println("[5/5] Done!");
    System.out.println("      Report: " + reportFile);
    System.out.println("      Charts: " + outputDir.resolve("charts"));

    // Print quick summary
    printQuickSummary(crossLibComps, overheadComps, alpha);
  }

  private void printQuickSummary(
      List<BenchmarkComparison> crossLibComps,
      List<BenchmarkComparison> overheadComps,
      double alpha) {
    long sigCross = crossLibComps.stream().filter(BenchmarkComparison::significant).count();
    long sigOverhead = overheadComps.stream().filter(BenchmarkComparison::significant).count();

    System.out.println();
    System.out.println("=== Quick Summary ===");
    System.out.printf(
        "Cross-library: %d/%d comparisons significant (α=%.2f with Bonferroni)%n",
        sigCross, crossLibComps.size(), alpha);
    System.out.printf(
        "Internal overhead: %d/%d comparisons significant%n", sigOverhead, overheadComps.size());

    // Show most notable comparisons
    crossLibComps.stream()
        .filter(BenchmarkComparison::significant)
        .sorted(Comparator.comparingDouble(c -> -Math.abs(c.diffPercent())))
        .limit(3)
        .forEach(
            c -> {
              boolean invert = isHigherBetter(c.scoreUnit());
              String faster = (c.diffPercent() < 0) != invert ? c.implB() : c.implA();
              System.out.printf(
                  "  %s [%s]: %s faster by %.1f%% (d=%.2f)%n",
                  classNameFromBenchmark(c.benchmark()),
                  c.paramKey(),
                  faster,
                  Math.abs(c.diffPercent()),
                  Math.abs(c.cohensD()));
            });
  }

  private static boolean isHigherBetter(String scoreUnit) {
    return scoreUnit != null && (scoreUnit.contains("ops/") || scoreUnit.endsWith("op/s"));
  }

  private static String classNameFromBenchmark(String benchmark) {
    int dot = benchmark.lastIndexOf('.');
    String prefix = dot >= 0 ? benchmark.substring(0, dot) : benchmark;
    int dot2 = prefix.lastIndexOf('.');
    return dot2 >= 0 ? prefix.substring(dot2 + 1) : prefix;
  }

  private static void printUsage() {
    System.err.println("Usage: BenchmarkReportGenerator --input <results.json> --output <dir/>");
    System.err.println();
    System.err.println("Options:");
    System.err.println("  --input <file>               JMH JSON results file (required)");
    System.err.println(
        "  --output <dir>               Output directory for report + charts (required)");
    System.err.println("  --alpha <value>              Significance level (default: 0.05)");
    System.err.println("  --bootstrap-iterations <n>   Bootstrap iterations (default: 10000)");
  }
}
