package es.omarall.bench.report;

import static org.assertj.core.api.Assertions.assertThat;

import es.omarall.bench.report.markdown.MarkdownReportWriter;
import es.omarall.bench.report.model.BenchmarkComparison;
import es.omarall.bench.report.model.JmhResult;
import es.omarall.bench.report.model.StatsSummary;
import es.omarall.bench.report.parse.JmhJsonParser;
import es.omarall.bench.report.stats.ComparisonAnalyzer;
import es.omarall.bench.report.stats.DistributionAnalyzer;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for the benchmark report pipeline: parse → analyze → compare → write. */
class BenchmarkReportPipelineTest {

  @Test
  void parsesSyntheticJson() {
    List<JmhResult> results = parseSyntheticResults();
    assertThat(results).isNotEmpty();
    assertThat(results.getFirst().benchmark()).contains("CrossLibraryReadBenchmark");
    assertThat(results.getFirst().scoreUnit()).isEqualTo("us/op");
    assertThat(results.getFirst().params()).containsKey("impl");
  }

  @Test
  void jmhResult_shortNameAndClassName() {
    List<JmhResult> results = parseSyntheticResults();
    JmhResult first = results.getFirst();
    assertThat(first.shortName()).isEqualTo("readHolding");
    assertThat(first.className()).isEqualTo("CrossLibraryReadBenchmark");
  }

  @Test
  void jmhResult_allSamples_flattensForks() {
    List<JmhResult> results = parseSyntheticResults();
    JmhResult first = results.getFirst();
    double[] samples = first.allSamples();
    assertThat(samples).isNotEmpty();
    // Each fork has samples, total should be sum of fork sizes
    int expected = first.rawData().stream().mapToInt(List::size).sum();
    assertThat(samples).hasSize(expected);
  }

  @Test
  void distributionAnalyzer_producesSummary() {
    List<JmhResult> results = parseSyntheticResults();
    DistributionAnalyzer analyzer =
        new DistributionAnalyzer(0.05, 100); // fewer iterations for speed
    StatsSummary summary = analyzer.analyze(results.getFirst());

    assertThat(summary.sampleCount()).isGreaterThan(0);
    assertThat(summary.mean()).isGreaterThan(0);
    assertThat(summary.median()).isGreaterThan(0);
    assertThat(summary.p50()).isGreaterThan(0);
    assertThat(summary.p95()).isGreaterThanOrEqualTo(summary.p50());
    assertThat(summary.p99()).isGreaterThanOrEqualTo(summary.p95());
    assertThat(summary.bootstrapCIs()).containsKeys("p50", "p95", "p99", "p99.9");
    assertThat(summary.scoreUnit()).isEqualTo("us/op");
  }

  @Test
  void distributionAnalyzer_crossForkConsistency() {
    List<JmhResult> results = parseSyntheticResults();
    DistributionAnalyzer analyzer = new DistributionAnalyzer(0.05, 100);
    StatsSummary summary = analyzer.analyze(results.getFirst());

    // Synthetic data has consistent forks
    assertThat(summary.perForkMeans()).hasSizeGreaterThan(0);
    assertThat(summary.forksConsistent()).isTrue();
  }

  @Test
  void comparisonAnalyzer_pairwiseComparisons() {
    List<JmhResult> results = parseSyntheticResults();
    DistributionAnalyzer distAnalyzer = new DistributionAnalyzer(0.05, 100);
    List<StatsSummary> summaries = distAnalyzer.analyzeAll(results);

    ComparisonAnalyzer compAnalyzer = new ComparisonAnalyzer(0.05);
    List<BenchmarkComparison> comparisons = compAnalyzer.compareAll(results, "impl");

    // Should produce pairwise comparisons for each impl pair at each quantity
    assertThat(comparisons).isNotEmpty();
    for (BenchmarkComparison c : comparisons) {
      assertThat(c.implA()).isNotEqualTo(c.implB());
      assertThat(c.meanA()).isGreaterThan(0);
      assertThat(c.meanB()).isGreaterThan(0);
    }
  }

  @Test
  void markdownReportWriter_producesOutput(@TempDir Path tempDir) throws Exception {
    List<JmhResult> results = parseSyntheticResults();
    DistributionAnalyzer distAnalyzer = new DistributionAnalyzer(0.05, 100);
    List<StatsSummary> summaries = distAnalyzer.analyzeAll(results);

    ComparisonAnalyzer compAnalyzer = new ComparisonAnalyzer(0.05);
    List<BenchmarkComparison> comparisons = compAnalyzer.compareAll(results, "impl");

    MarkdownReportWriter writer = new MarkdownReportWriter(0.05, 100);
    Path reportFile = tempDir.resolve("report.md");
    writer.write(
        reportFile, results, summaries, comparisons, List.of(), Map.of(), "synthetic-results.json");

    assertThat(reportFile).exists();
    String content = Files.readString(reportFile);
    assertThat(content).contains("Benchmark Report");
    assertThat(content).contains("Cross-Library Read Performance");
    assertThat(content).contains("synthetic-results.json");
  }

  // --- helpers ---

  private List<JmhResult> parseSyntheticResults() {
    try (var reader =
        new InputStreamReader(getClass().getResourceAsStream("/synthetic-results.json"))) {
      return JmhJsonParser.parse(reader);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
