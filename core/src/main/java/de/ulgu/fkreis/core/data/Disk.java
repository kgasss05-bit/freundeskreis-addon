package de.ulgu.fkreis.core.data;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Schreibt Dateien im Hintergrund, damit der Spiel-Thread nie auf die Festplatte wartet. Der Text wird schon im Spiel-Thread
 * erzeugt (nur Speicher), geschrieben wird er in der Reihenfolge der Aufrufe. Der Thread beendet sich nach kurzer Ruhe von
 * selbst und haelt das Spiel beim Beenden nicht auf.
 */
public final class Disk {

  private static final ThreadPoolExecutor EXEC = new ThreadPoolExecutor(1, 1, 3, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
    Thread t = new Thread(r, "Freundeskreis-Dateien");
    t.setDaemon(false);
    return t;
  });

  static {
    EXEC.allowCoreThreadTimeOut(true);
  }

  private Disk() {
  }

  /** Datei im Hintergrund schreiben (erst in eine Hilfsdatei, dann umbenennen, damit nie eine halbe Datei bleibt). */
  public static void write(Path file, String content) {
    EXEC.execute(() -> {
      try {
        Files.createDirectories(file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, content.getBytes(StandardCharsets.UTF_8));
        try {
          Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException e) {
          Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
      } catch (Exception e) {
        de.ulgu.fkreis.core.FkreisAddon.log().warn("Freundeskreis: Speichern fehlgeschlagen: " + e);
      }
    });
  }
}
