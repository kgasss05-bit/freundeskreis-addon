package de.ulgu.fkreis.core.lyrics.media;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.ulgu.fkreis.core.lyrics.LyricsModule;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Liest den laufenden Song ueber die Windows-Mediensteuerung (Spotify zuerst).
 * Ein kleines PowerShell-Skript laeuft im Hintergrund und meldet alle 0,5 s eine JSON-Zeile.
 * Das Addon liest nur, es steuert die Musik nicht.
 */
public final class MediaWatcher {

  private volatile NowPlaying current = NowPlaying.NONE;
  private volatile String problem;
  private volatile boolean running;
  private Process process;

  public NowPlaying current() {
    return this.current;
  }

  /** Fehlermeldung fuer /lyrics status, sonst null. */
  public String problem() {
    return this.problem;
  }

  public void start() {
    if (this.running) {
      return;
    }
    if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
      this.problem = "Nur unter Windows verfügbar (Windows-Mediensteuerung).";
      return;
    }
    this.running = true;
    Thread thread = new Thread(this::loop, "Freundeskreis-Lyrics-Media");
    thread.setDaemon(true);
    thread.start();
  }

  public void stop() {
    this.running = false;
    Process p = this.process;
    if (p != null) {
      p.destroy();
    }
  }

  private void loop() {
    while (this.running) {
      try {
        Path script = extractScript();
        ProcessBuilder builder = new ProcessBuilder(
            "powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass",
            "-File", script.toString()
        ).redirectErrorStream(true);
        this.process = builder.start();
        this.problem = null;
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(this.process.getInputStream(), StandardCharsets.UTF_8))) {
          String line;
          while (this.running && (line = reader.readLine()) != null) {
            this.handle(line.trim());
          }
        }
      } catch (Exception e) {
        this.problem = "Mediensteuerung nicht erreichbar: " + e.getMessage();
        LyricsModule.log().warn("Mediensteuerung: {}", e.getMessage());
      }
      this.current = NowPlaying.NONE;
      if (this.process != null) {
        this.process.destroy();
      }
      sleep(3000);
    }
  }

  private void handle(String line) {
    if (!line.startsWith("{")) {
      return;
    }
    try {
      JsonElement element = JsonParser.parseString(line);
      if (!element.isJsonObject()) {
        return;
      }
      JsonObject o = element.getAsJsonObject();
      if (o.has("err")) {
        this.problem = "Windows-Mediensteuerung nicht verfügbar.";
        return;
      }
      if (!o.has("t")) {
        this.current = NowPlaying.NONE;
        return;
      }
      this.current = new NowPlaying(
          str(o, "t"), str(o, "a"), str(o, "al"),
          num(o, "pos"), num(o, "end"), num(o, "upd"),
          num(o, "st") == 4, // 4 = Playing
          str(o, "app")
      );
    } catch (Exception ignored) {
      // kaputte Zeile, naechste kommt in 0,5 s
    }
  }

  private static Path extractScript() throws Exception {
    Path dir = Path.of(System.getProperty("java.io.tmpdir"), "fkreis-lyrics");
    Files.createDirectories(dir);
    Path target = dir.resolve("media.ps1");
    try (InputStream in = MediaWatcher.class.getResourceAsStream("/assets/fkreis/lyrics/media.ps1")) {
      if (in == null) {
        throw new IllegalStateException("media.ps1 fehlt im Addon");
      }
      Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
    }
    return target;
  }

  private static String str(JsonObject o, String key) {
    JsonElement e = o.get(key);
    return e == null || e.isJsonNull() ? "" : e.getAsString().trim();
  }

  private static long num(JsonObject o, String key) {
    JsonElement e = o.get(key);
    try {
      return e == null || e.isJsonNull() ? 0L : e.getAsLong();
    } catch (Exception ex) {
      return 0L;
    }
  }

  private static void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException ignored) {
      Thread.currentThread().interrupt();
    }
  }
}
