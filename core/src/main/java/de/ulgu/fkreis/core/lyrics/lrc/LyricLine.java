package de.ulgu.fkreis.core.lyrics.lrc;

import java.util.ArrayList;
import java.util.List;

/**
 * Eine Zeile mit Startzeit und den Woertern samt (geschaetztem) Zeitpunkt.
 * Gibt die Datenbank nur Zeilenzeiten her, werden die Woerter nach ihrer Laenge auf die Zeile
 * verteilt, so wie man sie ungefaehr singt.
 */
public final class LyricLine {

  public final long start;
  public final String text;
  public final List<Word> words;

  public record Word(String text, int charStart, long start, long end) {
  }

  private LyricLine(long start, String text, List<Word> words) {
    this.start = start;
    this.text = text;
    this.words = words;
  }

  /** Index des Worts, das zur Zeit pos gesungen wird (-1 vor dem ersten, words.size() nach dem letzten). */
  public int wordAt(long pos) {
    if (this.words.isEmpty() || pos < this.words.get(0).start) {
      return -1;
    }
    for (int i = 0; i < this.words.size(); i++) {
      if (pos < this.words.get(i).end) {
        return i;
      }
    }
    return this.words.size();
  }

  /**
   * Baut eine Zeile.
   *
   * @param timedWords Wortzeiten aus "Enhanced LRC" (&lt;mm:ss.xx&gt;), sonst null
   * @param end        Beginn der naechsten Zeile (oder Songende)
   */
  static LyricLine of(long start, long end, String text, long[] timedWords) {
    List<Word> words = new ArrayList<>();
    List<int[]> spans = split(text);
    if (spans.isEmpty()) {
      return new LyricLine(start, text, words);
    }
    if (timedWords != null && timedWords.length >= spans.size()) {
      for (int i = 0; i < spans.size(); i++) {
        long ws = timedWords[i];
        long we = i + 1 < spans.size() ? timedWords[i + 1] : Math.max(ws + 300, Math.min(end, ws + 900));
        int[] s = spans.get(i);
        words.add(new Word(text.substring(s[0], s[1]), s[0], ws, we));
      }
      return new LyricLine(start, text, words);
    }

    // Geschaetzt: gesungen wird etwa 85 % der Zeit bis zur naechsten Zeile, hoechstens ~110 ms pro Zeichen.
    int chars = 0;
    for (int[] s : spans) {
      chars += (s[1] - s[0]) + 1;
    }
    long available = Math.max(400, end - start);
    long sung = Math.max(400, Math.min((long) (available * 0.85F), chars * 110L));
    long t = start;
    for (int[] s : spans) {
      long d = sung * ((s[1] - s[0]) + 1) / chars;
      words.add(new Word(text.substring(s[0], s[1]), s[0], t, t + d));
      t += d;
    }
    return new LyricLine(start, text, words);
  }

  private static List<int[]> split(String text) {
    List<int[]> spans = new ArrayList<>();
    int i = 0;
    while (i < text.length()) {
      while (i < text.length() && text.charAt(i) == ' ') {
        i++;
      }
      int s = i;
      while (i < text.length() && text.charAt(i) != ' ') {
        i++;
      }
      if (i > s) {
        spans.add(new int[]{s, i});
      }
    }
    return spans;
  }
}
