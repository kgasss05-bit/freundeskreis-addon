package de.ulgu.fkreis.core.lyrics.config;

import de.ulgu.fkreis.core.lyrics.LyricsSettings;
import de.ulgu.fkreis.core.lyrics.Toasts;
import net.labymod.api.util.Color;

/**
 * Theme-Pakete: Ein Klick auf "Theme anwenden" stellt alles passend ein, von der Textfarbe
 * bis zur Animation. "Alles zuruecksetzen" stellt den Auslieferungszustand wieder her.
 */
public enum Theme {

  STANDARD,
  KATI,
  HORST,
  AXOLOTL,
  REGENBOGEN,
  WEIHNACHTEN,
  HALLOWEEN;

  public static void apply(LyricsSettings c, Theme theme) {
    c.rainbowText().set(false);
    c.snowParticles().set(false);
    c.highlightWord().set(true);
    switch (theme) {
      case KATI -> {
        // Kati-Lila #A8A8E9, das gesungene Wort deutlich heller
        colors(c, 0xA8A8E9, 0xE2E2FF);
        c.animation().set(Animation.WELLE);
      }
      case HORST -> {
        // Schwarz und Gold wie in der Kirche, Smaragdgruen als Akzent
        colors(c, 0xFFC93C, 0x2EE87A);
        c.animation().set(Animation.EINBLENDEN);
        c.cinematic().goldShimmer().set(true);
      }
      case AXOLOTL -> {
        colors(c, 0xFFB3D1, 0xFF4D94);
        c.animation().set(Animation.AUFPOPPEN);
      }
      case REGENBOGEN -> {
        colors(c, 0xFFFFFF, 0xFFFFFF);
        c.rainbowText().set(true);
        c.animation().set(Animation.WELLE);
      }
      case WEIHNACHTEN -> {
        colors(c, 0xFFFFFF, 0xE8303A);
        c.snowParticles().set(true);
        c.animation().set(Animation.REGEN);
      }
      case HALLOWEEN -> {
        colors(c, 0xFF8C1A, 0xB65CFF);
        c.animation().set(Animation.ZUFALL);
      }
      default -> {
        colors(c, 0xFFFFFF, 0xFFC93C);
        c.animation().set(Animation.AUFPOPPEN);
      }
    }
    Toasts.show("Lyrics", "Theme „" + name(theme) + "“ angewendet");
  }

  /** Alles auf Auslieferungszustand, auch Unterseiten. */
  public static void resetAll(LyricsSettings c) {
    c.songToast().reset();
    c.hideInMenus().reset();
    c.offsetMs().reset();
    c.theme().reset();
    c.textColor().reset();
    c.highlightWord().reset();
    c.highlightColor().reset();
    c.animation().reset();
    c.rainbowText().reset();
    c.snowParticles().reset();
    World3DConfig w = c.world3d();
    w.enabled().reset();
    w.placement().reset();
    w.size().reset();
    w.distance().reset();
    w.thickness().reset();
    w.style().reset();
    w.height().reset();
    CinematicConfig ci = c.cinematic();
    ci.cameraSpeed().reset();
    ci.textSize().reset();
    ci.introCard().reset();
    ci.notes().reset();
    ci.goldShimmer().reset();
    Toasts.show("Lyrics", "Alle Einstellungen zurückgesetzt (Tasten bleiben)");
  }

  private static void colors(LyricsSettings c, int text, int highlight) {
    c.textColor().set(Color.of(0xFF000000 | text));
    c.highlightColor().set(Color.of(0xFF000000 | highlight));
  }


  private static String name(Theme t) {
    return switch (t) {
      case KATI -> "Kati";
      case HORST -> "Horst";
      case AXOLOTL -> "Axolotl";
      case REGENBOGEN -> "Regenbogen";
      case WEIHNACHTEN -> "Weihnachten";
      case HALLOWEEN -> "Halloween";
      default -> "Standard";
    };
  }
}
