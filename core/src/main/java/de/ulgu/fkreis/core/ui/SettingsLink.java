package de.ulgu.fkreis.core.ui;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.net.Net;

/** Das Zahnrad in den Menues: bringt dich zu den Einstellungen genau dieses Menues. */
public final class SettingsLink {

  private SettingsLink() {
  }

  public static void open(String key) {
    G.click();
    // Direkter Sprung in die LabyMod-Einstellungen: noch nicht eingebaut, bis dahin der Weg als Hinweis.
    Net.notify(L.t("gear.title"), L.t("gear.path", L.t("gear.k." + key)), null);
  }
}
