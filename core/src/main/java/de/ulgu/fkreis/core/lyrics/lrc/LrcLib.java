package de.ulgu.fkreis.core.lyrics.lrc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Holt zeitgenaue Lyrics aus der freien LRCLIB-Datenbank (lrclib.net). */
final class LrcLib {

  record Result(List<LyricLine> lines, boolean instrumental) {
    static final Result NOTHING = new Result(List.of(), false);
  }

  private static final String API = "https://lrclib.net/api/";
  private static final Pattern TIME = Pattern.compile("\\[(\\d+):(\\d+)(?:[.:](\\d+))?\\]");
  private static final Pattern WORD_TIME = Pattern.compile("<(\\d+):(\\d+)(?:[.:](\\d+))?>");

  private final HttpClient http = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(6))
      .followRedirects(HttpClient.Redirect.NORMAL)
      .build();

  Result find(TitleCleaner.Query q, String album, long durationMs) throws Exception {
    if (q.karaoke()) {
      // Karaoke/Instrumental: Laenge und Album passen nicht zum Original, also direkt suchen
      return this.search(q, 0, true);
    }
    // 1. Genaue Abfrage mit Kuenstler, Titel, Album und Laenge
    StringBuilder url = new StringBuilder(API + "get?artist_name=").append(enc(q.artist()))
        .append("&track_name=").append(enc(q.title()));
    if (!album.isEmpty()) {
      url.append("&album_name=").append(enc(album));
    }
    if (durationMs > 0) {
      url.append("&duration=").append(Math.round(durationMs / 1000.0));
    }
    JsonElement exact = this.get(url.toString());
    if (exact != null && exact.isJsonObject()) {
      Result r = this.parse(exact.getAsJsonObject(), durationMs);
      if (r.instrumental() || !r.lines().isEmpty()) {
        return r;
      }
    }

    // 2. Suche, bestes Ergebnis mit Zeitstempeln und passender Laenge
    return this.search(q, durationMs, false);
  }

  private Result search(TitleCleaner.Query q, long durationMs, boolean skipInstrumental) throws Exception {
    JsonElement found = this.get(API + "search?track_name=" + enc(q.title())
        + (q.artist().isEmpty() ? "" : "&artist_name=" + enc(q.artist())));
    if (found == null || !found.isJsonArray()) {
      return Result.NOTHING;
    }
    JsonObject best = null;
    double bestScore = Double.MAX_VALUE;
    JsonArray array = found.getAsJsonArray();
    for (JsonElement e : array) {
      JsonObject o = e.getAsJsonObject();
      if (!has(o, "syncedLyrics") || (skipInstrumental && has(o, "instrumental") && o.get("instrumental").getAsBoolean())) {
        continue;
      }
      double d = has(o, "duration") ? o.get("duration").getAsDouble() * 1000 : 0;
      double score = durationMs > 0 && d > 0 ? Math.abs(d - durationMs) : 0;
      if (TitleCleaner.simple(str(o, "trackName")).equals(TitleCleaner.simple(q.title()))) {
        score -= 5000;
      }
      if (score < bestScore) {
        bestScore = score;
        best = o;
      }
    }
    return best == null ? Result.NOTHING : this.parse(best, durationMs);
  }

  private Result parse(JsonObject o, long durationMs) {
    if (has(o, "instrumental") && o.get("instrumental").getAsBoolean()) {
      return new Result(List.of(), true);
    }
    if (!has(o, "syncedLyrics")) {
      return Result.NOTHING;
    }
    record Raw(long start, String text, long[] words) {
    }
    List<Raw> raws = new ArrayList<>();
    for (String row : str(o, "syncedLyrics").split("\n")) {
      Matcher m = TIME.matcher(row);
      List<Long> times = new ArrayList<>();
      int end = 0;
      while (m.find() && m.start() == end) {
        times.add(ms(m));
        end = m.end();
      }
      if (times.isEmpty()) {
        continue;
      }
      String rest = row.substring(end);
      // Enhanced LRC: <mm:ss.xx> vor jedem Wort
      List<Long> wordTimes = new ArrayList<>();
      Matcher w = WORD_TIME.matcher(rest);
      while (w.find()) {
        wordTimes.add(ms(w));
      }
      String text = WORD_TIME.matcher(rest).replaceAll("").replaceAll("\\s+", " ").trim();
      long[] wt = wordTimes.isEmpty() ? null : wordTimes.stream().mapToLong(Long::longValue).toArray();
      for (long t : times) {
        raws.add(new Raw(t, text, wt));
      }
    }
    raws.sort((a, b) -> Long.compare(a.start(), b.start()));
    List<LyricLine> lines = new ArrayList<>();
    for (int i = 0; i < raws.size(); i++) {
      Raw r = raws.get(i);
      long next = i + 1 < raws.size() ? raws.get(i + 1).start() : (durationMs > 0 ? durationMs : r.start() + 5000);
      lines.add(LyricLine.of(r.start(), next, r.text(), r.words()));
    }
    return new Result(lines, false);
  }

  private JsonElement get(String url) throws Exception {
    HttpRequest request = HttpRequest.newBuilder(URI.create(url))
        .timeout(Duration.ofSeconds(10))
        .header("User-Agent", "ULGU-Lyrics/1.0 (LabyMod addon)")
        .GET()
        .build();
    HttpResponse<String> response = this.http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    if (response.statusCode() != 200) {
      return null;
    }
    return JsonParser.parseString(response.body());
  }

  private static long ms(Matcher m) {
    long min = Long.parseLong(m.group(1));
    long sec = Long.parseLong(m.group(2));
    String frac = m.group(3);
    long f = 0;
    if (frac != null) {
      f = Long.parseLong((frac + "00").substring(0, 3));
    }
    return min * 60_000 + sec * 1000 + f;
  }

  private static boolean has(JsonObject o, String key) {
    return o.has(key) && !o.get(key).isJsonNull();
  }

  private static String str(JsonObject o, String key) {
    return has(o, key) ? o.get(key).getAsString() : "";
  }

  private static String enc(String s) {
    return URLEncoder.encode(s, StandardCharsets.UTF_8);
  }
}
