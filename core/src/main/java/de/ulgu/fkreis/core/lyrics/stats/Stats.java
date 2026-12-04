package de.ulgu.fkreis.core.lyrics.stats;

import de.ulgu.fkreis.core.L;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hoer-Statistik: wie viele Songs, wie lange insgesamt, meistgehoerter Song, Lieblingssong und -kuenstler.
 * Ein Song zaehlt als gehoert, sobald er 30 Sekunden lief. Gespeichert in labymod-neo/configs/ulgulyrics/stats.json.
 */
public final class Stats {

  private static final long COUNT_AFTER = 30_000L;
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final Path FILE = Path.of("labymod-neo", "configs", "fkreis", "lyrics-stats.json");

  /** Gespeicherte Daten. */
  static final class Data {
    long totalMs;
    long plays;
    Map<String, Song> songs = new LinkedHashMap<>();
    /** Pro Tag (JJJJ-MM-TT) einzeln gespeichert, daraus entstehen Tages-Widget und Wochenansicht. */
    Map<String, Day> days = new LinkedHashMap<>();
    /** Live-Zaehler des Widgets: fangen nach 24 Stunden neu an, aber nur beim naechsten Spielstart. */
    long liveStart;
    Day live = new Day();
  }

  static final class Day {
    long ms;
    int plays;
    Map<String, Song> songs = new LinkedHashMap<>();
  }

  static final class Song {
    String title;
    String artist;
    int plays;
    long ms;
  }

  /** Ein Song in der Wochen-/Gesamtliste. */
  public record Top(String title, String artist, int plays) {
  }

  /** Eine Woche (Montag bis Sonntag): Minuten pro Tag, staerkster Tag und meistgehoerte Songs. */
  public record Week(LocalDate start, long totalMs, long[] dayMs, int bestDay, List<Top> top) {
  }

  public record Summary(long plays, int uniqueSongs, long totalMs, String topSong, int topPlays,
                        String favoriteSong, String favoriteArtist) {
  }

  private static Data data = new Data();
  private static String currentKey = "";
  private static long currentMs;
  private static boolean counted;
  private static long lastTick;
  private static long lastSave;
  private static boolean dirty;

  private Stats() {
  }

  public static void load() {
    try {
      if (Files.exists(FILE)) {
        Data d = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class);
        if (d != null) {
          data = d;
          if (data.songs == null) {
            data.songs = new LinkedHashMap<>();
          }
          if (data.days == null) {
            data.days = new LinkedHashMap<>();
          }
          if (data.live == null) {
            data.live = new Day();
          }
          // Ist das Fenster aelter als 24 Stunden, faengt das Live-Widget beim Start neu an.
          // Wer durchgehend online bleibt, zaehlt einfach weiter (es wird nur hier beim Laden geprueft).
          if (System.currentTimeMillis() - data.liveStart > 24L * 3_600_000L) {
            data.live = new Day();
            data.liveStart = System.currentTimeMillis();
          }
        }
      }
    } catch (Exception e) {
      LyricsModule.log().warn("Statistik konnte nicht geladen werden: {}", e.getMessage());
    }
  }

  /** Jeden Tick: Hoerzeit zaehlen. */
  public static void tick(NowPlaying np) {
    long now = System.currentTimeMillis();
    long dt = lastTick == 0 ? 0 : Math.min(1000, now - lastTick);
    lastTick = now;
    if (!np.hasTrack() || !np.playing()) {
      saveIfDue(now);
      return;
    }
    String key = np.key();
    if (!key.equals(currentKey)) {
      currentKey = key;
      currentMs = 0;
      counted = false;
    }
    Song song = data.songs.computeIfAbsent(key, k -> {
      Song s = new Song();
      s.title = np.title();
      s.artist = np.artist();
      return s;
    });
    if (data.liveStart == 0) {
      data.liveStart = now;
    }
    Day day = data.days.computeIfAbsent(today(now), k -> new Day());
    Song daySong = day.songs.computeIfAbsent(key, k -> {
      Song s = new Song();
      s.title = np.title();
      s.artist = np.artist();
      return s;
    });
    Song liveSong = data.live.songs.computeIfAbsent(key, k -> {
      Song s = new Song();
      s.title = np.title();
      s.artist = np.artist();
      return s;
    });
    song.ms += dt;
    data.totalMs += dt;
    day.ms += dt;
    daySong.ms += dt;
    data.live.ms += dt;
    liveSong.ms += dt;
    currentMs += dt;
    if (!counted && currentMs >= COUNT_AFTER) {
      counted = true;
      song.plays++;
      data.plays++;
      day.plays++;
      daySong.plays++;
      data.live.plays++;
      liveSong.plays++;
    }
    dirty = true;
    saveIfDue(now);
  }

  private static void saveIfDue(long now) {
    if (dirty && now - lastSave > 30_000L) {
      save();
    }
  }

  public static void save() {
    lastSave = System.currentTimeMillis();
    dirty = false;
    try {
      // im Hintergrund schreiben, nie im Spiel-Thread (Laby-Richtlinie 1.1)
      de.ulgu.fkreis.core.data.Disk.write(FILE, GSON.toJson(data));
    } catch (Exception e) {
      LyricsModule.log().warn("Statistik konnte nicht gespeichert werden: {}", e.getMessage());
    }
  }

  private static String dayKey = "";
  private static long dayKeyAt;

  /** Heutiges Datum als Text; nur einmal pro Minute neu berechnet (kein Objekt pro Tick). */
  private static String today(long now) {
    if (now - dayKeyAt > 60_000L || dayKey.isEmpty()) {
      dayKeyAt = now;
      dayKey = LocalDate.now().toString();
    }
    return dayKey;
  }

  /** Live-Widget: die letzten 24 Stunden seit dem Start des Zaehlfensters; wer online bleibt, zaehlt weiter. */
  public static Summary today() {
    Day d = data.live;
    return d == null ? new Summary(0, 0, 0, "–", 0, "–", "–") : summarize(d.songs.values(), d.plays, d.ms);
  }

  /** Gesamte Aufzeichnung (inkl. der Zeit vor der Tagesaufzeichnung). */
  public static Summary summary() {
    return summarize(data.songs.values(), data.plays, data.totalMs);
  }

  private static Summary summarize(java.util.Collection<Song> songs, long plays, long totalMs) {
    Song top = null;
    Song fav = null;
    Map<String, Long> artists = new LinkedHashMap<>();
    int unique = 0;
    for (Song s : songs) {
      if (s.plays > 0) {
        unique++;
      }
      if (top == null || s.plays > top.plays) {
        top = s;
      }
      if (fav == null || s.ms > fav.ms) {
        fav = s;
      }
      if (s.artist != null && !s.artist.isEmpty()) {
        artists.merge(s.artist, s.ms, Long::sum);
      }
    }
    String artist = artists.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("–");
    return new Summary(plays, unique, totalMs,
        top == null || top.plays == 0 ? "–" : top.title, top == null ? 0 : top.plays,
        fav == null ? "–" : fav.title, artist);
  }

  /** Montag der Woche; offset 0 = diese Woche, -1 = letzte Woche usw. */
  public static LocalDate weekStart(int offset) {
    return LocalDate.now().with(DayOfWeek.MONDAY).plusWeeks(offset);
  }

  /** Wochenansicht. Der Ablauf wird nur beim Oeffnen/Blaettern des Menues berechnet. */
  public static Week week(int offset) {
    LocalDate start = weekStart(offset);
    long[] ms = new long[7];
    long total = 0;
    int best = -1;
    Map<String, Top> sum = new LinkedHashMap<>();
    for (int i = 0; i < 7; i++) {
      Day d = data.days.get(start.plusDays(i).toString());
      if (d == null) {
        continue;
      }
      ms[i] = d.ms;
      total += d.ms;
      if (d.ms > 0 && (best < 0 || d.ms > ms[best])) {
        best = i;
      }
      for (Map.Entry<String, Song> e : d.songs.entrySet()) {
        Song s = e.getValue();
        Top old = sum.get(e.getKey());
        sum.put(e.getKey(), new Top(s.title, s.artist, (old == null ? 0 : old.plays()) + s.plays));
      }
    }
    List<Top> top = new ArrayList<>(sum.values());
    top.removeIf(t -> t.plays() <= 0);
    top.sort((a, b) -> Integer.compare(b.plays(), a.plays()));
    return new Week(start, total, ms, best, top.size() > 3 ? new ArrayList<>(top.subList(0, 3)) : top);
  }

  /** Aelteste Woche mit Daten (als Versatz zu dieser Woche, <= 0); begrenzt das Zurueckblaettern. */
  public static int oldestWeekOffset() {
    LocalDate thisWeek = weekStart(0);
    int min = 0;
    for (String k : data.days.keySet()) {
      try {
        LocalDate d = LocalDate.parse(k).with(DayOfWeek.MONDAY);
        int off = (int) java.time.temporal.ChronoUnit.WEEKS.between(thisWeek, d);
        min = Math.min(min, off);
      } catch (Exception ignored) {
        // kaputter Eintrag
      }
    }
    return min;
  }

  /** Die meistgehoerten Songs insgesamt. */
  public static List<Top> allTimeTop(int limit) {
    List<Top> list = new ArrayList<>();
    for (Song s : data.songs.values()) {
      if (s.plays > 0) {
        list.add(new Top(s.title, s.artist, s.plays));
      }
    }
    list.sort((a, b) -> Integer.compare(b.plays(), a.plays()));
    return list.size() > limit ? new ArrayList<>(list.subList(0, limit)) : list;
  }

  public static String duration(long ms) {
    long min = ms / 60_000;
    long h = min / 60;
    return h > 0 ? L.t("lyrics.msg.hoursMin", h, min % 60) : L.t("lyrics.msg.minutes", min);
  }
}
