package de.ulgu.fkreis.core.lyrics.stats;

import de.ulgu.fkreis.core.L;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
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
  }

  static final class Song {
    String title;
    String artist;
    int plays;
    long ms;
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
    song.ms += dt;
    data.totalMs += dt;
    currentMs += dt;
    if (!counted && currentMs >= COUNT_AFTER) {
      counted = true;
      song.plays++;
      data.plays++;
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

  public static Summary summary() {
    Song top = null;
    Song fav = null;
    Map<String, Long> artists = new LinkedHashMap<>();
    int unique = 0;
    for (Song s : data.songs.values()) {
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
    return new Summary(data.plays, unique, data.totalMs,
        top == null || top.plays == 0 ? "–" : top.title, top == null ? 0 : top.plays,
        fav == null ? "–" : fav.title, artist);
  }

  public static String duration(long ms) {
    long min = ms / 60_000;
    long h = min / 60;
    return h > 0 ? L.t("lyrics.msg.hoursMin", h, min % 60) : L.t("lyrics.msg.minutes", min);
  }
}
