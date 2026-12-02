package de.ulgu.fkreis.core.lyrics.lrc;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.Toasts;
import de.ulgu.fkreis.core.lyrics.media.MediaWatcher;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Verbindet Musik und Lyrics: merkt Songwechsel, laedt die Lyrics im Hintergrund und weiss,
 * welche Zeile und welches Wort gerade dran ist. Alle Anzeigen (HUD, 3D, Cinematic) lesen nur hier.
 */
public final class LyricsEngine {

  public enum Status { NO_SONG, LOADING, READY, NOT_FOUND, INSTRUMENTAL, ERROR }

  private final MediaWatcher media;
  private final LrcLib lrcLib = new LrcLib();
  private final Map<String, LrcLib.Result> cache = new ConcurrentHashMap<>();
  private final ExecutorService fetcher = Executors.newSingleThreadExecutor(r -> {
    Thread t = new Thread(r, "ULGU-Lyrics-Fetch");
    t.setDaemon(true);
    return t;
  });

  private volatile NowPlaying playing = NowPlaying.NONE;
  private volatile Status status = Status.NO_SONG;
  private volatile List<LyricLine> lines = List.of();
  private volatile java.util.Set<String> refrain = java.util.Set.of();
  private volatile String songKey = "";
  private volatile long songChangedAt;

  public LyricsEngine(MediaWatcher media) {
    this.media = media;
  }

  public void tick() {
    NowPlaying now = this.media.current();
    this.playing = now;
    if (!now.hasTrack()) {
      if (!this.songKey.isEmpty()) {
        this.songKey = "";
        this.lines = List.of();
        this.status = Status.NO_SONG;
      }
      return;
    }
    String key = now.key();
    if (key.equals(this.songKey)) {
      return;
    }
    this.songKey = key;
    this.songChangedAt = System.currentTimeMillis();
    this.lines = List.of();
    this.refrain = java.util.Set.of();
    LrcLib.Result cached = this.cache.get(key);
    if (cached != null) {
      this.apply(key, cached, now, false);
      return;
    }
    this.status = Status.LOADING;
    if (LyricsModule.get().configuration().songToast().get()) {
      Toasts.show("♪ " + label(now), L.t("lyrics.status.loading"));
    }
    this.fetcher.submit(() -> this.fetch(key, now));
  }

  /** Lyrics fuer den aktuellen Song neu laden (/lyrics reload). */
  public void reload() {
    this.cache.remove(this.songKey);
    this.songKey = "";
  }

  private void fetch(String key, NowPlaying now) {
    try {
      TitleCleaner.Query q = TitleCleaner.clean(now.artist(), now.title(), now.isSpotify());
      LrcLib.Result result = this.lrcLib.find(q, now.isSpotify() ? now.album() : "", now.durationMs());
      this.cache.put(key, result);
      this.apply(key, result, now, true);
    } catch (Exception e) {
      LyricsModule.log().warn("Lyrics laden fehlgeschlagen: {}", e.getMessage());
      if (key.equals(this.songKey)) {
        this.status = Status.ERROR;
        Toasts.showIf("♪ " + label(now), L.t("lyrics.msg.loadFailed"));
      }
    }
  }

  private void apply(String key, LrcLib.Result result, NowPlaying now, boolean toast) {
    if (!key.equals(this.songKey)) {
      return; // inzwischen laeuft ein anderer Song
    }
    if (result.instrumental()) {
      this.status = Status.INSTRUMENTAL;
    } else if (result.lines().isEmpty()) {
      this.status = Status.NOT_FOUND;
    } else {
      this.lines = result.lines();
      this.refrain = findRefrain(result.lines());
      this.status = Status.READY;
    }
    if (toast) {
      String msg = switch (this.status) {
        case READY -> L.t("lyrics.msg.readyGo");
        case INSTRUMENTAL -> L.t("lyrics.msg.instrumental");
        default -> L.t("lyrics.msg.notFound");
      };
      Toasts.showIf("♪ " + label(now), msg);
    }
  }

  // ---------------- Abfragen fuer die Anzeigen ----------------

  public Status status() {
    return this.status;
  }

  public NowPlaying nowPlaying() {
    return this.playing;
  }

  public List<LyricLine> lines() {
    return this.lines;
  }

  /** Zeitpunkt, an dem der aktuelle Song erkannt wurde (fuer Titel-Einblendungen). */
  public long songChangedAt() {
    return this.songChangedAt;
  }

  /** Songposition in ms inklusive Zeitversatz aus den Einstellungen. */
  public long position() {
    return this.playing.currentPosition() + LyricsModule.get().configuration().offsetMs().get();
  }

  /** Index der Zeile, die gerade dran ist, oder -1. */
  public int lineIndex(long pos) {
    List<LyricLine> l = this.lines;
    int found = -1;
    for (int i = 0; i < l.size(); i++) {
      if (l.get(i).start <= pos) {
        found = i;
      } else {
        break;
      }
    }
    return found;
  }

  public LyricLine line(int index) {
    List<LyricLine> l = this.lines;
    return index >= 0 && index < l.size() ? l.get(index) : null;
  }

  /** Naechste Zeile mit Text (leere Zwischenzeilen werden uebersprungen). */
  public LyricLine nextLine(int index) {
    List<LyricLine> l = this.lines;
    for (int i = index + 1; i < l.size(); i++) {
      if (!l.get(i).text.isEmpty()) {
        return l.get(i);
      }
    }
    return null;
  }

  /** Zeilen, die mindestens dreimal vorkommen, gehoeren sehr wahrscheinlich zum Refrain. */
  private static java.util.Set<String> findRefrain(List<LyricLine> lines) {
    Map<String, Integer> count = new java.util.HashMap<>();
    for (LyricLine l : lines) {
      String k = normalize(l.text);
      if (k.length() > 3) {
        count.merge(k, 1, Integer::sum);
      }
    }
    java.util.Set<String> out = new java.util.HashSet<>();
    count.forEach((k, v) -> {
      if (v >= 3) {
        out.add(k);
      }
    });
    return out;
  }

  private static String normalize(String s) {
    return s.toLowerCase(java.util.Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
  }

  /** Laeuft gerade der Refrain? */
  public boolean isRefrain(LyricLine line) {
    return line != null && this.refrain.contains(normalize(line.text));
  }

  /**
   * Tempo des Songs, geschaetzt aus den Lyrics: gesungene Woerter pro Sekunde rund um die aktuelle Stelle.
   * Typisch 1 (ruhig) bis 4 (schnell, Rap). Ohne Lyrics 2.
   */
  public float tempo(long pos) {
    List<LyricLine> l = this.lines;
    if (l.isEmpty()) {
      return 2F;
    }
    int words = 0;
    long from = pos - 10_000;
    long to = pos + 2_000;
    for (LyricLine line : l) {
      for (LyricLine.Word w : line.words) {
        if (w.start() >= from && w.start() <= to) {
          words++;
        }
      }
    }
    return Math.max(0.5F, Math.min(5F, words / 12F));
  }

  public void shutdown() {
    this.fetcher.shutdownNow();
  }

  public static String label(NowPlaying np) {
    return np.artist().isEmpty() ? np.title() : np.title() + " – " + np.artist();
  }
}
