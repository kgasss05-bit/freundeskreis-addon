package de.ulgu.fkreis.core.lyrics.render;

/** Teilt zu lange Zeilen in zwei Zeilen, an einem Leerzeichen moeglichst in der Mitte. */
public final class Wrap {

  private Wrap() {
  }

  /**
   * @return Index des Leerzeichens, an dem getrennt wird, oder -1, wenn die Zeile kurz genug ist
   */
  public static int splitPoint(String text, int maxChars) {
    if (text.length() <= maxChars) {
      return -1;
    }
    int mid = text.length() / 2;
    int best = -1;
    for (int i = 1; i < text.length() - 1; i++) {
      if (text.charAt(i) == ' ' && (best < 0 || Math.abs(i - mid) < Math.abs(best - mid))) {
        best = i;
      }
    }
    return best;
  }

  public static String first(String text, int split) {
    return split < 0 ? text : text.substring(0, split);
  }

  public static String second(String text, int split) {
    return split < 0 ? "" : text.substring(split + 1);
  }

  public static int[] firstColors(int[] colors, int split) {
    return split < 0 ? colors : java.util.Arrays.copyOfRange(colors, 0, Math.min(split, colors.length));
  }

  public static int[] secondColors(int[] colors, int split) {
    return split < 0 ? new int[0] : java.util.Arrays.copyOfRange(colors, Math.min(split + 1, colors.length), colors.length);
  }
}
