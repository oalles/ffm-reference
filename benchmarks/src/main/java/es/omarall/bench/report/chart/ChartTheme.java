package es.omarall.bench.report.chart;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Consistent color palette, fonts, and dimensions for all benchmark charts. */
public final class ChartTheme {

  /** Default chart width in pixels. */
  public static final int WIDTH = 900;

  /** Default chart height in pixels. */
  public static final int HEIGHT = 500;

  /** Title font. */
  public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 16);

  /** Axis label font. */
  public static final Font AXIS_FONT = new Font("SansSerif", Font.PLAIN, 13);

  /** Legend font. */
  public static final Font LEGEND_FONT = new Font("SansSerif", Font.PLAIN, 12);

  /** Tick label font. */
  public static final Font TICK_FONT = new Font("SansSerif", Font.PLAIN, 11);

  /** Chart background color. */
  public static final Color BACKGROUND = Color.WHITE;

  /** Plot background color. */
  public static final Color PLOT_BACKGROUND = new Color(245, 245, 245);

  /** Grid line color. */
  public static final Color GRID_COLOR = new Color(220, 220, 220);

  /** Implementation color palette — consistent across all charts. */
  private static final Map<String, Color> IMPL_COLORS = new LinkedHashMap<>();

  static {
    IMPL_COLORS.put("J2MOD", new Color(70, 130, 180)); // steel blue
    IMPL_COLORS.put("MODBUS4J", new Color(250, 128, 114)); // coral/salmon
    IMPL_COLORS.put("MYMODBUS_FFM", new Color(60, 179, 113)); // medium sea green (legacy)
    IMPL_COLORS.put("MYMODBUS_FFM_VT", new Color(60, 179, 113)); // medium sea green
    IMPL_COLORS.put("MYMODBUS_FFM_PT", new Color(255, 165, 0)); // orange
    IMPL_COLORS.put("VT", new Color(100, 149, 237)); // cornflower blue
    IMPL_COLORS.put("PLATFORM", new Color(255, 165, 0)); // orange
  }

  /** Fallback colors for unknown implementations. */
  private static final Color[] FALLBACK_COLORS = {
    new Color(147, 112, 219), // medium purple
    new Color(255, 99, 71), // tomato
    new Color(0, 206, 209), // dark turquoise
    new Color(255, 215, 0), // gold
    new Color(144, 238, 144), // light green
  };

  private ChartTheme() {}

  /** Get the color for an implementation name. */
  public static Color colorFor(String implName) {
    Color c = IMPL_COLORS.get(implName);
    if (c != null) return c;
    // Deterministic fallback based on hash
    int idx = Math.floorMod(implName.hashCode(), FALLBACK_COLORS.length);
    return FALLBACK_COLORS[idx];
  }

  /** Get the color at a given series index from ordered impl names. */
  public static Color colorForIndex(String[] implNames, int index) {
    if (index >= 0 && index < implNames.length) {
      return colorFor(implNames[index]);
    }
    return FALLBACK_COLORS[Math.floorMod(index, FALLBACK_COLORS.length)];
  }
}
