package es.omarall.bench.report.parse;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import es.omarall.bench.report.model.JmhResult;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Parses JMH JSON output into a list of {@link JmhResult} records.
 *
 * <p>Handles JMH's JSON format where the top-level element is an array of benchmark results, each
 * containing primaryMetric with rawData (per-fork sample arrays) and scorePercentiles.
 */
public final class JmhJsonParser {

  private static final Gson GSON = new Gson();

  private JmhJsonParser() {}

  /** Parse a JMH JSON results file. */
  public static List<JmhResult> parse(Path jsonFile) throws IOException {
    try (Reader reader = Files.newBufferedReader(jsonFile)) {
      return parse(reader);
    }
  }

  /** Parse JMH JSON from a reader. */
  public static List<JmhResult> parse(Reader reader) {
    JsonArray array = GSON.fromJson(reader, JsonArray.class);
    List<JmhResult> results = new ArrayList<>(array.size());
    for (JsonElement element : array) {
      results.add(parseEntry(element.getAsJsonObject()));
    }
    return results;
  }

  private static JmhResult parseEntry(JsonObject obj) {
    String benchmark = obj.get("benchmark").getAsString();
    String mode = obj.get("mode").getAsString();
    int threads = obj.get("threads").getAsInt();
    int forks = obj.get("forks").getAsInt();
    int warmupIterations = obj.get("warmupIterations").getAsInt();
    String warmupTime = obj.get("warmupTime").getAsString();
    int measureIterations = obj.get("measurementIterations").getAsInt();
    String measureTime = obj.get("measurementTime").getAsString();

    String jmhVersion = getStringOrNull(obj, "jmhVersion");
    String jvmVersion = getStringOrNull(obj, "jvmVersion");
    String jdkVersion = getStringOrNull(obj, "jdkVersion");

    // Parameters
    Map<String, String> params = new LinkedHashMap<>();
    if (obj.has("params") && !obj.get("params").isJsonNull()) {
      JsonObject paramsObj = obj.getAsJsonObject("params");
      for (var entry : paramsObj.entrySet()) {
        params.put(entry.getKey(), entry.getValue().getAsString());
      }
    }

    // Primary metric
    JsonObject primaryMetric = obj.getAsJsonObject("primaryMetric");
    String scoreUnit = primaryMetric.get("scoreUnit").getAsString();
    double primaryScore = primaryMetric.get("score").getAsDouble();
    double primaryScoreError = primaryMetric.get("scoreError").getAsDouble();

    // Confidence interval
    double[] ci = null;
    if (primaryMetric.has("scoreConfidence")
        && !primaryMetric.get("scoreConfidence").isJsonNull()) {
      JsonArray ciArray = primaryMetric.getAsJsonArray("scoreConfidence");
      ci = new double[] {ciArray.get(0).getAsDouble(), ciArray.get(1).getAsDouble()};
    }

    // Percentiles
    Map<String, Double> percentiles = new LinkedHashMap<>();
    if (primaryMetric.has("scorePercentiles")
        && !primaryMetric.get("scorePercentiles").isJsonNull()) {
      JsonObject percObj = primaryMetric.getAsJsonObject("scorePercentiles");
      for (var entry : percObj.entrySet()) {
        percentiles.put("p" + entry.getKey(), entry.getValue().getAsDouble());
      }
    }

    // Raw data (per-fork arrays of samples)
    List<List<Double>> rawData = new ArrayList<>();
    if (primaryMetric.has("rawData") && !primaryMetric.get("rawData").isJsonNull()) {
      JsonArray forkArrays = primaryMetric.getAsJsonArray("rawData");
      for (JsonElement forkElement : forkArrays) {
        List<Double> forkSamples = new ArrayList<>();
        for (JsonElement sample : forkElement.getAsJsonArray()) {
          forkSamples.add(sample.getAsDouble());
        }
        rawData.add(forkSamples);
      }
    } else if (primaryMetric.has("rawDataHistogram")
        && !primaryMetric.get("rawDataHistogram").isJsonNull()) {
      // JMH sample mode produces rawDataHistogram: [fork[iteration[[value, count], ...]]]
      JsonArray forkArrays = primaryMetric.getAsJsonArray("rawDataHistogram");
      for (JsonElement forkElement : forkArrays) {
        List<Double> forkSamples = new ArrayList<>();
        for (JsonElement iterElement : forkElement.getAsJsonArray()) {
          for (JsonElement bucket : iterElement.getAsJsonArray()) {
            JsonArray pair = bucket.getAsJsonArray();
            double value = pair.get(0).getAsDouble();
            int count = pair.get(1).getAsInt();
            for (int i = 0; i < count; i++) {
              forkSamples.add(value);
            }
          }
        }
        rawData.add(forkSamples);
      }
    }

    return new JmhResult(
        benchmark,
        mode,
        threads,
        forks,
        warmupIterations,
        warmupTime,
        measureIterations,
        measureTime,
        scoreUnit,
        params,
        primaryScore,
        primaryScoreError,
        ci,
        percentiles,
        rawData,
        jmhVersion,
        jvmVersion,
        jdkVersion);
  }

  private static String getStringOrNull(JsonObject obj, String key) {
    return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
  }
}
