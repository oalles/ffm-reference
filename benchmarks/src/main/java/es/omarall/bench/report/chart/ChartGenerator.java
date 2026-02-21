package es.omarall.bench.report.chart;

import es.omarall.bench.report.model.JmhResult;
import es.omarall.bench.report.model.StatsSummary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BoxAndWhiskerRenderer;
import org.jfree.chart.renderer.category.StatisticalBarRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.statistics.DefaultBoxAndWhiskerCategoryDataset;
import org.jfree.data.statistics.DefaultStatisticalCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Generates PNG charts from benchmark results using JFreeChart. All charts use {@link ChartTheme}
 * for consistent styling.
 */
public final class ChartGenerator {

  private static final int MAX_BOXPLOT_SAMPLES = 50_000;

  private final Path chartsDir;

  public ChartGenerator(Path chartsDir) throws IOException {
    this.chartsDir = chartsDir;
    Files.createDirectories(chartsDir);
  }

  /**
   * Box-and-whisker plot: one chart per benchmark class, categories by quantity, series by
   * implementation.
   *
   * @return map of chartTitle → relative file path
   */
  public Map<String, String> generateBoxPlots(List<JmhResult> results, String implParam)
      throws IOException {
    Map<String, List<JmhResult>> byClass =
        results.stream()
            .collect(
                Collectors.groupingBy(
                    JmhResult::className, LinkedHashMap::new, Collectors.toList()));

    Map<String, String> charts = new LinkedHashMap<>();
    for (var entry : byClass.entrySet()) {
      String className = entry.getKey();
      List<JmhResult> group = entry.getValue();
      String fileName = className.toLowerCase() + "_boxplot.png";
      generateBoxPlot(group, implParam, className, fileName);
      charts.put(className + " — Latency Distribution", "charts/" + fileName);
    }
    return charts;
  }

  private void generateBoxPlot(
      List<JmhResult> results, String implParam, String title, String fileName) throws IOException {
    DefaultBoxAndWhiskerCategoryDataset dataset = new DefaultBoxAndWhiskerCategoryDataset();

    // Collect ordered impl names for coloring
    Set<String> implSet = new LinkedHashSet<>();
    for (JmhResult r : results) {
      String impl = r.param(implParam);
      if (impl != null) implSet.add(impl);
    }
    String[] implNames = implSet.toArray(String[]::new);

    // Determine quantity param name
    String qtyParam =
        results.stream()
            .flatMap(r -> r.params().keySet().stream())
            .filter(k -> !k.equals(implParam))
            .findFirst()
            .orElse("quantity");

    for (JmhResult r : results) {
      String impl = r.param(implParam);
      String qty = r.param(qtyParam);
      if (impl == null || qty == null) continue;
      String category = qtyParam + "=" + qty;
      double[] raw = r.allSamples();
      double[] capped = subsample(raw);
      List<Double> samples = new ArrayList<>(capped.length);
      for (double s : capped) samples.add(s);
      dataset.add(samples, impl, category);
    }

    JFreeChart chart =
        ChartFactory.createBoxAndWhiskerChart(
            title + " — Latency Distribution",
            "Parameters",
            "Latency (" + unitFromResults(results) + ")",
            dataset,
            true);

    applyTheme(chart);
    CategoryPlot plot = chart.getCategoryPlot();
    BoxAndWhiskerRenderer renderer = (BoxAndWhiskerRenderer) plot.getRenderer();
    renderer.setMeanVisible(false);
    renderer.setMaximumBarWidth(0.15);
    for (int i = 0; i < implNames.length; i++) {
      renderer.setSeriesPaint(i, ChartTheme.colorFor(implNames[i]));
    }

    savePng(chart, fileName);
  }

  /**
   * Bar chart with error bars: p99 comparison using bootstrap CIs.
   *
   * @return map of chartTitle → relative file path
   */
  public Map<String, String> generateP99BarCharts(List<StatsSummary> summaries, String implParam)
      throws IOException {
    Map<String, List<StatsSummary>> byBenchmark =
        summaries.stream()
            .collect(
                Collectors.groupingBy(
                    s -> classNameFromBenchmark(s.benchmark()),
                    LinkedHashMap::new,
                    Collectors.toList()));

    Map<String, String> charts = new LinkedHashMap<>();
    for (var entry : byBenchmark.entrySet()) {
      String className = entry.getKey();
      List<StatsSummary> group = entry.getValue();
      String fileName = className.toLowerCase() + "_p99_bars.png";
      generateP99BarChart(group, implParam, className, fileName);
      charts.put(className + " — p99 Comparison", "charts/" + fileName);
    }
    return charts;
  }

  private void generateP99BarChart(
      List<StatsSummary> summaries, String implParam, String title, String fileName)
      throws IOException {
    DefaultStatisticalCategoryDataset dataset = new DefaultStatisticalCategoryDataset();

    Set<String> implSet = new LinkedHashSet<>();
    for (StatsSummary s : summaries) {
      String impl = s.params() != null ? s.params().get(implParam) : null;
      if (impl != null) implSet.add(impl);
    }
    String[] implNames = implSet.toArray(String[]::new);

    String qtyParam =
        summaries.stream()
            .filter(s -> s.params() != null)
            .flatMap(s -> s.params().keySet().stream())
            .filter(k -> !k.equals(implParam))
            .findFirst()
            .orElse("quantity");

    for (StatsSummary s : summaries) {
      if (s.params() == null) continue;
      String impl = s.params().get(implParam);
      String qty = s.params().get(qtyParam);
      if (impl == null || qty == null) continue;
      String category = qtyParam + "=" + qty;

      double p99 = s.p99();
      double[] ci = s.bootstrapCIs().getOrDefault("p99", new double[] {p99, p99});
      double error = (ci[1] - ci[0]) / 2.0;

      dataset.add(p99, error, impl, category);
    }

    JFreeChart chart =
        ChartFactory.createLineChart(
            title + " — p99 Latency",
            "Parameters",
            "p99 Latency (" + unitFromSummaries(summaries) + ")",
            null,
            PlotOrientation.VERTICAL,
            true,
            true,
            false);

    // Replace with statistical bar chart
    CategoryPlot plot = new CategoryPlot();
    plot.setDataset(dataset);
    StatisticalBarRenderer renderer = new StatisticalBarRenderer();
    for (int i = 0; i < implNames.length; i++) {
      renderer.setSeriesPaint(i, ChartTheme.colorFor(implNames[i]));
    }
    plot.setRenderer(renderer);

    NumberAxis rangeAxis = new NumberAxis("p99 Latency (" + unitFromSummaries(summaries) + ")");
    rangeAxis.setLabelFont(ChartTheme.AXIS_FONT);
    rangeAxis.setTickLabelFont(ChartTheme.TICK_FONT);
    plot.setRangeAxis(rangeAxis);

    CategoryAxis domainAxis = new CategoryAxis("Parameters");
    domainAxis.setLabelFont(ChartTheme.AXIS_FONT);
    domainAxis.setTickLabelFont(ChartTheme.TICK_FONT);
    domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
    plot.setDomainAxis(domainAxis);

    plot.setBackgroundPaint(ChartTheme.PLOT_BACKGROUND);
    plot.setRangeGridlinePaint(ChartTheme.GRID_COLOR);

    chart =
        new JFreeChart(
            title + " — p99 Latency with Bootstrap CI", ChartTheme.TITLE_FONT, plot, true);
    chart.setBackgroundPaint(ChartTheme.BACKGROUND);
    chart.getLegend().setItemFont(ChartTheme.LEGEND_FONT);

    savePng(chart, fileName);
  }

  /**
   * Scaling chart: latency (p50) vs quantity per implementation.
   *
   * @return map of chartTitle → relative file path
   */
  public Map<String, String> generateScalingCharts(
      List<StatsSummary> summaries, String implParam, String qtyParam) throws IOException {
    Map<String, List<StatsSummary>> byBenchmark =
        summaries.stream()
            .collect(
                Collectors.groupingBy(
                    s -> classNameFromBenchmark(s.benchmark()),
                    LinkedHashMap::new,
                    Collectors.toList()));

    Map<String, String> charts = new LinkedHashMap<>();
    for (var entry : byBenchmark.entrySet()) {
      String className = entry.getKey();
      List<StatsSummary> group = entry.getValue();
      String fileName = className.toLowerCase() + "_scaling.png";
      generateScalingChart(group, implParam, qtyParam, className, fileName);
      charts.put(className + " — Payload Scaling", "charts/" + fileName);
    }
    return charts;
  }

  private void generateScalingChart(
      List<StatsSummary> summaries,
      String implParam,
      String qtyParam,
      String title,
      String fileName)
      throws IOException {
    XYSeriesCollection dataset = new XYSeriesCollection();

    // Group by impl
    Map<String, List<StatsSummary>> byImpl =
        summaries.stream()
            .filter(s -> s.params() != null && s.params().containsKey(implParam))
            .collect(
                Collectors.groupingBy(
                    s -> s.params().get(implParam), LinkedHashMap::new, Collectors.toList()));

    String[] implNames = byImpl.keySet().toArray(String[]::new);

    for (var entry : byImpl.entrySet()) {
      XYSeries series = new XYSeries(entry.getKey());
      for (StatsSummary s : entry.getValue()) {
        String qtyStr = s.params().get(qtyParam);
        if (qtyStr != null) {
          try {
            double qty = Double.parseDouble(qtyStr);
            series.add(qty, s.p50());
          } catch (NumberFormatException ignored) {
          }
        }
      }
      dataset.addSeries(series);
    }

    JFreeChart chart =
        ChartFactory.createXYLineChart(
            title + " — p50 Latency Scaling",
            qtyParam,
            "p50 Latency (" + unitFromSummaries(summaries) + ")",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false);

    applyTheme(chart);
    XYPlot plot = chart.getXYPlot();
    XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, true);
    for (int i = 0; i < implNames.length; i++) {
      renderer.setSeriesPaint(i, ChartTheme.colorFor(implNames[i]));
      renderer.setSeriesStroke(i, new java.awt.BasicStroke(2.0f));
    }
    plot.setRenderer(renderer);
    plot.setBackgroundPaint(ChartTheme.PLOT_BACKGROUND);
    plot.setRangeGridlinePaint(ChartTheme.GRID_COLOR);
    plot.setDomainGridlinePaint(ChartTheme.GRID_COLOR);

    savePng(chart, fileName);
  }

  /**
   * Grouped bar chart for internal overhead: VT vs PLATFORM at each (sessions, qty) combo.
   *
   * @return map of chartTitle → relative file path
   */
  public Map<String, String> generateOverheadBarChart(List<StatsSummary> summaries)
      throws IOException {
    DefaultStatisticalCategoryDataset dataset = new DefaultStatisticalCategoryDataset();

    Set<String> modeSet = new LinkedHashSet<>();
    for (StatsSummary s : summaries) {
      String mode = s.params() != null ? s.params().get("mode") : null;
      if (mode != null) modeSet.add(mode);
    }
    String[] modeNames = modeSet.toArray(String[]::new);

    for (StatsSummary s : summaries) {
      if (s.params() == null) continue;
      String mode = s.params().get("mode");
      String sessions = s.params().get("sessions");
      String qty = s.params().get("qty");
      if (mode == null || sessions == null || qty == null) continue;

      String category = "s=" + sessions + ",q=" + qty;
      double mean = s.mean();
      double stdErr = s.sampleCount() > 0 ? s.stdDev() / Math.sqrt(s.sampleCount()) : 0;
      dataset.add(mean, stdErr, mode, category);
    }

    CategoryPlot plot = new CategoryPlot();
    plot.setDataset(dataset);
    StatisticalBarRenderer renderer = new StatisticalBarRenderer();
    for (int i = 0; i < modeNames.length; i++) {
      renderer.setSeriesPaint(i, ChartTheme.colorFor(modeNames[i]));
    }
    plot.setRenderer(renderer);

    NumberAxis rangeAxis = new NumberAxis("Mean Latency (" + unitFromSummaries(summaries) + ")");
    rangeAxis.setLabelFont(ChartTheme.AXIS_FONT);
    rangeAxis.setTickLabelFont(ChartTheme.TICK_FONT);
    plot.setRangeAxis(rangeAxis);

    CategoryAxis domainAxis = new CategoryAxis("(sessions, quantity)");
    domainAxis.setLabelFont(ChartTheme.AXIS_FONT);
    domainAxis.setTickLabelFont(ChartTheme.TICK_FONT);
    domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
    plot.setDomainAxis(domainAxis);

    plot.setBackgroundPaint(ChartTheme.PLOT_BACKGROUND);
    plot.setRangeGridlinePaint(ChartTheme.GRID_COLOR);

    JFreeChart chart =
        new JFreeChart("Internal Overhead — VT vs PLATFORM", ChartTheme.TITLE_FONT, plot, true);
    chart.setBackgroundPaint(ChartTheme.BACKGROUND);
    chart.getLegend().setItemFont(ChartTheme.LEGEND_FONT);

    String fileName = "internal_overhead_bars.png";
    savePng(chart, fileName);

    Map<String, String> result = new LinkedHashMap<>();
    result.put("Internal Overhead — VT vs PLATFORM", "charts/" + fileName);
    return result;
  }

  private static double[] subsample(double[] samples) {
    if (samples.length <= MAX_BOXPLOT_SAMPLES) return samples;
    Random rng = new Random(42);
    double[] sub = new double[MAX_BOXPLOT_SAMPLES];
    for (int i = 0; i < MAX_BOXPLOT_SAMPLES; i++) {
      sub[i] = samples[rng.nextInt(samples.length)];
    }
    return sub;
  }

  private void applyTheme(JFreeChart chart) {
    chart.setBackgroundPaint(ChartTheme.BACKGROUND);
    chart.getTitle().setFont(ChartTheme.TITLE_FONT);
    if (chart.getLegend() != null) {
      chart.getLegend().setItemFont(ChartTheme.LEGEND_FONT);
    }
  }

  private void savePng(JFreeChart chart, String fileName) throws IOException {
    Path file = chartsDir.resolve(fileName);
    ChartUtils.saveChartAsPNG(file.toFile(), chart, ChartTheme.WIDTH, ChartTheme.HEIGHT);
  }

  private String unitFromResults(List<JmhResult> results) {
    return results.stream()
        .map(JmhResult::scoreUnit)
        .filter(Objects::nonNull)
        .findFirst()
        .orElse("us/op");
  }

  private String unitFromSummaries(List<StatsSummary> summaries) {
    return summaries.stream()
        .map(StatsSummary::scoreUnit)
        .filter(Objects::nonNull)
        .findFirst()
        .orElse("us/op");
  }

  private String classNameFromBenchmark(String benchmark) {
    int dot = benchmark.lastIndexOf('.');
    String prefix = dot >= 0 ? benchmark.substring(0, dot) : benchmark;
    int dot2 = prefix.lastIndexOf('.');
    return dot2 >= 0 ? prefix.substring(dot2 + 1) : prefix;
  }
}
