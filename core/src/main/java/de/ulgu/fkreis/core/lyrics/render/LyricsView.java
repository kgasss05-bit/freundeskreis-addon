package de.ulgu.fkreis.core.lyrics.render;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.lrc.LyricLine;
import de.ulgu.fkreis.core.lyrics.lrc.LyricsEngine;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;

/**
 * Was gerade auf dem Bildschirm stehen soll: aktuelle Zeile (mit Farben pro Buchstabe) und
 * die naechste Zeile. Wird von HUD-Widget und Cinematic benutzt.
 */
public record LyricsView(
    String now, int[] nowColors, long nowSince, boolean animate,
    String next, int[] nextColors, boolean visualizer
) {

  public static final LyricsView EMPTY = new LyricsView("", new int[0], 0, false, "", new int[0], false);

  public boolean isEmpty() {
    return this.now.isEmpty() && this.next.isEmpty() && !this.visualizer;
  }

  public static LyricsView current() {
    LyricsEngine e = LyricsModule.get().engine();
    NowPlaying np = e.nowPlaying();
    switch (e.status()) {
      case NO_SONG:
        return EMPTY;
      case LOADING:
        return info("♪ Lyrics werden geladen …");
      case INSTRUMENTAL:
        return new LyricsView("", new int[0], 0, false, "", new int[0], true);
      case NOT_FOUND:
      case ERROR:
        return info("♪ " + LyricsEngine.label(np));
      default:
        break;
    }
    long pos = e.position();
    int index = e.lineIndex(pos);
    LyricLine line = e.line(index);
    LyricLine next = e.nextLine(index);
    String nextText = next == null ? "" : next.text;
    int[] nextColors = next == null ? new int[0] : dim(LineStyle.colors(next, pos, false));
    if (line == null || line.text.isEmpty()) {
      // vor der ersten Zeile oder in einer Pause: kleiner Equalizer
      return new LyricsView("", new int[0], 0, false, nextText, nextColors, true);
    }
    return new LyricsView(line.text, LineStyle.colors(line, pos, true),
        Math.max(0, pos - line.start), true, nextText, nextColors, false);
  }

  /** Vorschau fuer den HUD-Editor, wenn gerade nichts laeuft. */
  public static LyricsView preview() {
    String a = L.t("lyrics.msg.demo1");
    String b = L.t("lyrics.msg.demo2");
    // eine Fake-Zeile, damit man die Wort-Markierung in der Vorschau sieht
    int[] colors = LineStyle.colors(a, null, 0);
    long t = System.currentTimeMillis() % 4000L;
    int[] marked = previewHighlight(a, colors, (int) (t / 1000L));
    return new LyricsView(a, marked, 1000, false, b, dim(LineStyle.colors(b, null, 0)), false);
  }

  private static int[] previewHighlight(String text, int[] colors, int word) {
    if (!LyricsModule.get().configuration().highlightWord().get()) {
      return colors;
    }
    int[] hl = LineStyle.colors(text, null, 0);
    int[] out = colors.clone();
    int w = 0;
    int highlightRgb = LineStyle.highlightRgb();
    for (int i = 0; i < text.length(); i++) {
      if (text.charAt(i) == ' ') {
        w++;
        continue;
      }
      if (w == word) {
        out[i] = 0xFF000000 | highlightRgb;
      } else if (w > word) {
        out[i] = LineStyle.fade(hl[i], 0.72F);
      }
    }
    return out;
  }

  private static LyricsView info(String text) {
    return new LyricsView(text, dim(LineStyle.colors(text, null, 0)), 1000, false, "", new int[0], false);
  }

  private static int[] dim(int[] colors) {
    int[] out = new int[colors.length];
    for (int i = 0; i < colors.length; i++) {
      out[i] = LineStyle.fade(colors[i], 0.6F);
    }
    return out;
  }
}
