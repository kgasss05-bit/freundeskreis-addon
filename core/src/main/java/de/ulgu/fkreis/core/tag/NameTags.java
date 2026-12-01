package de.ulgu.fkreis.core.tag;

import de.ulgu.fkreis.core.FkreisAddon;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Welche Name-Tag-Farbe andere Addon-Nutzer gerade haben. Alles nur im Speicher (nichts wird gespeichert):
 * Wer seine Farbe teilt, schickt sie ueber LabyConnect an die Spieler auf demselben Server; wer eine Weile nichts schickt, verschwindet wieder.
 */
public final class NameTags {

  private static final long KEEP_MS = 150_000L;
  private final Map<UUID, String[]> seen = new ConcurrentHashMap<>(); // uuid -> {auswahl, zeit}

  /** Eine Farbe kam an. Nur gueltige Auswahlen werden angenommen. */
  public void onReceive(UUID from, String payload) {
    if (!FkreisAddon.get().configuration().nameTag().showOthers().get()) {
      return;
    }
    if (payload == null || payload.isEmpty()) {
      this.seen.remove(from);
      return;
    }
    if (NameFx.valid(payload)) {
      this.seen.put(from, new String[] {payload, String.valueOf(System.currentTimeMillis())});
    }
  }

  /** Auswahl eines Spielers (leer = keine). Eigene Auswahl zaehlt immer, auch wenn sie nicht geteilt wird. */
  public String choiceOf(UUID uuid) {
    FkreisAddon addon = FkreisAddon.get();
    if (addon == null || !addon.on()) {
      return "";
    }
    if (uuid.equals(de.ulgu.fkreis.core.net.Net.self())) {
      return addon.configuration().nameTag().choice().get();
    }
    if (!addon.configuration().nameTag().showOthers().get()) {
      return "";
    }
    String[] e = this.seen.get(uuid);
    if (e == null) {
      return "";
    }
    if (System.currentTimeMillis() - Long.parseLong(e[1]) > KEEP_MS) {
      this.seen.remove(uuid);
      return "";
    }
    return e[0];
  }
}
