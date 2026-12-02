package de.ulgu.fkreis.core.lyrics.render;

import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.LyricsSettings;
import de.ulgu.fkreis.core.lyrics.lrc.LyricLine;

/**
 * Farben fuer jeden Buchstaben einer Zeile: Textfarbe (frei gewaehlt, beim Regenbogen-Theme bunt)
 * und das gerade gesungene Wort in der Markierungsfarbe. Gilt fuer HUD, 3D und Cinematic gleich.
 */
public final class LineStyle {

  private LineStyle() {
  }

  /**
   * @param line die Zeile
   * @param pos  aktuelle Songposition (ms)
   * @param live true = diese Zeile wird gerade gesungen (sonst ohne Markierung)
   * @return ARGB pro Zeichen
   */
  public static int[] colors(LyricLine line, long pos, boolean live) {
    return colors(line.text, live ? line : null, pos);
  }

  /** Wie oben, fuer freien Text; timing == null bedeutet ohne Markierung. */
  public static int[] colors(String text, LyricLine timing, long pos) {
    LyricsSettings c = LyricsModule.get().configuration();
    int base = c.textColor().get().get() & 0xFFFFFF;
    boolean rainbow = c.rainbowText().get();
    boolean mark = c.highlightWord().get() && timing != null;
    int hl = c.highlightColor().get().get() & 0xFFFFFF;
    long now = System.currentTimeMillis();

    int n = text.length();
    int[] out = new int[n];
    int current = mark ? timing.wordAt(pos) : -1;
    for (int i = 0; i < n; i++) {
      int rgb = rainbow ? rainbow(i, now) : base;
      int alpha = 255;
      if (mark) {
        int w = wordOf(timing, i);
        if (w >= 0 && w == current) {
          rgb = hl;
        } else if (w > current) {
          alpha = 185; // kommt noch: etwas blasser
        }
      }
      out[i] = (alpha << 24) | rgb;
    }
    return out;
  }

  /** Regenbogen, der langsam durch die Buchstaben wandert. */
  public static int rainbow(int index, long now) {
    float hue = (index * 0.045F + (now % 4000L) / 4000F) % 1F;
    return hsv(hue, 0.65F, 1F);
  }

  /** Farbton (0..1), Saettigung, Helligkeit -> RGB. */
  public static int hsv(float h, float s, float v) {
    float hh = (h - (float) Math.floor(h)) * 6F;
    int i = (int) hh;
    float f = hh - i;
    float p = v * (1 - s);
    float q = v * (1 - s * f);
    float t = v * (1 - s * (1 - f));
    float r;
    float g;
    float b;
    switch (i) {
      case 0 -> { r = v; g = t; b = p; }
      case 1 -> { r = q; g = v; b = p; }
      case 2 -> { r = p; g = v; b = t; }
      case 3 -> { r = p; g = q; b = v; }
      case 4 -> { r = t; g = p; b = v; }
      default -> { r = v; g = p; b = q; }
    }
    return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
  }

  public static int highlightRgb() {
    return LyricsModule.get().configuration().highlightColor().get().get() & 0xFFFFFF;
  }

  private static int wordOf(LyricLine line, int charIndex) {
    for (int i = 0; i < line.words.size(); i++) {
      LyricLine.Word w = line.words.get(i);
      if (charIndex >= w.charStart() && charIndex < w.charStart() + w.text().length()) {
        return i;
      }
    }
    return -1;
  }

  /** Alpha eines ARGB-Werts mit einem Faktor multiplizieren. */
  public static int fade(int argb, float factor) {
    int a = (int) (((argb >>> 24) & 255) * Math.max(0F, Math.min(1F, factor)));
    return (a << 24) | (argb & 0xFFFFFF);
  }
}
