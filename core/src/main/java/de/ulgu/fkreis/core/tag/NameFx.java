package de.ulgu.fkreis.core.tag;

import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.TextColor;

/**
 * Farben und Farbeffekte fuer den Name-Tag. Einfache Farben sind frei, die Effekte gibt es in der dritten Grotte des Shops.
 * Auswahl als Text: "" = keine, "c:RRGGBB" = eine Farbe, "f:N" = Effekt Nummer N (Nummer = Reihenfolge in der Tabelle unten).
 * Die Namen der Effekte stehen in den Sprachdateien unter fkreis.ui.fx.N.
 */
public final class NameFx {

  /** Alle einfarbigen Eimer. Neue Farben immer hinten anhaengen, die Nummern sind gespeichert. */
  public static final int[] COLORS = {0xE53935, 0xFB8C00, 0xFDD835, 0x7CB342, 0x2E7D32, 0x00ACC1, 0x1E88E5, 0x3949AB, 0x8E24AA, 0xD81B60, 0xF48FB1,
      0xFFFFFF, 0xB0BEC5, 0x6D4C41, 0x80DEEA, 0xCE93D8, 0x1E1E1E};

  /** Von Anfang an freigeschaltet: Rot, Blau, Gruen, Gelb, Schwarz, Weiss. */
  public static final int[] BASE = {0, 6, 3, 2, 16, 11};

  public static boolean isBase(int colorIndex) {
    for (int b : BASE) {
      if (b == colorIndex) {
        return true;
      }
    }
    return false;
  }

  public static final int MODE_GRADIENT = 0, MODE_FLOW = 1, MODE_SWITCH = 2, MODE_SHINE = 3, MODE_SPARKLE = 4, MODE_RAINBOW = 5;
  /** Preise in Holy-Coins pro Stufe (Stufe 0 bis 5). */
  private static final int[] PRICES = {40, 60, 90, 130, 190, 300};

  private static final class Fx {
    final int tier;
    final int mode;
    final int[] colors;

    Fx(int tier, int mode, int[] colors) {
      this.tier = tier;
      this.mode = mode;
      this.colors = colors;
    }
  }

  private static final Fx[] TABLE = {
      new Fx(0, 0, new int[] {0xE53935, 0x1E88E5}),
      new Fx(0, 0, new int[] {0x43A047, 0xFDD835}),
      new Fx(0, 0, new int[] {0x8E24AA, 0xF06292}),
      new Fx(0, 0, new int[] {0xFB8C00, 0xFFEE58}),
      new Fx(0, 0, new int[] {0x26C6DA, 0x1565C0}),
      new Fx(0, 0, new int[] {0xF8BBD0, 0xB3E5FC}),
      new Fx(0, 0, new int[] {0xFFFFFF, 0x4FC3F7}),
      new Fx(0, 0, new int[] {0xB71C1C, 0xFF9800}),
      new Fx(0, 0, new int[] {0x80CBC4, 0xB39DDB}),
      new Fx(0, 0, new int[] {0xFF8A65, 0xFFE0B2}),
      new Fx(1, 1, new int[] {0x0D47A1, 0x29B6F6, 0xB2EBF2}),
      new Fx(1, 1, new int[] {0x1B5E20, 0x66BB6A, 0xC5E1A5}),
      new Fx(1, 1, new int[] {0x6A1B9A, 0xE53935, 0xFFB300}),
      new Fx(1, 1, new int[] {0x5E35B1, 0xB39DDB, 0xF3E5F5}),
      new Fx(1, 1, new int[] {0x6D4C41, 0xFFB74D, 0xFFF3E0}),
      new Fx(1, 1, new int[] {0xEC407A, 0xFFEE58, 0x26C6DA}),
      new Fx(1, 1, new int[] {0x880E4F, 0xC2185B, 0x7B1FA2}),
      new Fx(1, 1, new int[] {0xF9A825, 0xC0CA33, 0xFF7043}),
      new Fx(1, 1, new int[] {0x00897B, 0x80CBC4, 0xE0F2F1}),
      new Fx(1, 1, new int[] {0xAD1457, 0xF48FB1, 0xFFCDD2}),
      new Fx(2, 2, new int[] {0xE53935, 0xFDD835, 0x43A047}),
      new Fx(2, 2, new int[] {0x00E5FF, 0xFF00E5, 0x76FF03}),
      new Fx(2, 2, new int[] {0x7F0000, 0xFF1744, 0x7F0000}),
      new Fx(2, 2, new int[] {0x0D47A1, 0x81D4FA, 0x0D47A1}),
      new Fx(2, 2, new int[] {0xE53935, 0xFB8C00, 0xFDD835, 0x43A047, 0x1E88E5, 0x8E24AA}),
      new Fx(2, 2, new int[] {0xF8BBD0, 0xFFE0B2, 0xC8E6C9, 0xB3E5FC, 0xE1BEE7}),
      new Fx(2, 2, new int[] {0x4FC3F7, 0xFFFFFF, 0xFF7043, 0xFFFFFF}),
      new Fx(2, 2, new int[] {0xFFD54F, 0xECEFF1, 0xFFD54F, 0xB0BEC5}),
      new Fx(2, 2, new int[] {0x004D40, 0x1DE9B6, 0x004D40}),
      new Fx(2, 2, new int[] {0x4A148C, 0xE040FB, 0x4A148C}),
      new Fx(3, 3, new int[] {0xFFB300, 0xFFD54F}),
      new Fx(3, 3, new int[] {0x90A4AE, 0xCFD8DC}),
      new Fx(3, 3, new int[] {0x4DD0E1, 0xB2EBF2}),
      new Fx(3, 3, new int[] {0xBF6B3A, 0xE8A26B}),
      new Fx(3, 3, new int[] {0x7E57C2, 0xB39DDB}),
      new Fx(3, 3, new int[] {0xC62828, 0xEF5350}),
      new Fx(3, 3, new int[] {0x2E7D32, 0x66BB6A}),
      new Fx(3, 3, new int[] {0x1565C0, 0x64B5F6}),
      new Fx(3, 3, new int[] {0xE0A090, 0xFFD6C9}),
      new Fx(3, 3, new int[] {0x311B92, 0x7E57C2}),
      new Fx(4, 4, new int[] {0xFFE082, 0xFFF8E1}),
      new Fx(4, 4, new int[] {0x81D4FA, 0xE1F5FE}),
      new Fx(4, 4, new int[] {0xFF6F00, 0xFFD54F}),
      new Fx(4, 4, new int[] {0x558B2F, 0xC6FF00}),
      new Fx(4, 4, new int[] {0x7C4DFF, 0xE040FB}),
      new Fx(4, 4, new int[] {0xF06292, 0x4DD0E1, 0xFFD54F}),
      new Fx(4, 4, new int[] {0x0277BD, 0x4DD0E1}),
      new Fx(4, 4, new int[] {0xF48FB1, 0xCE93D8, 0xFFF59D}),
      new Fx(5, 5, new int[] {}),
      new Fx(5, 1, new int[] {0x0D1B4A, 0x5C3A8C, 0xE8604C, 0xFF9F43, 0xFFE08A}),
      new Fx(5, 1, new int[] {0x00E676, 0x1DE9B6, 0x29B6F6, 0x7C4DFF, 0x00E676}),
      new Fx(5, 1, new int[] {0x1A0B3D, 0x5E35B1, 0xE040FB, 0x29B6F6, 0x1A0B3D}),
      new Fx(5, 1, new int[] {0x3E0A00, 0xD50000, 0xFF6D00, 0xFFD740, 0xD50000}),
      new Fx(5, 1, new int[] {0x01132B, 0x0D47A1, 0x00B8D4, 0x76FF03, 0x0D47A1}),
      new Fx(5, 1, new int[] {0x311B92, 0xD500F9, 0xFF4081, 0xD500F9, 0x311B92}),
      new Fx(5, 1, new int[] {0x4A148C, 0x7B1FA2, 0xFFD54F, 0x7B1FA2, 0x4A148C}),
  };

  public static final int COUNT = TABLE.length;
  public static final int TIERS = PRICES.length;

  private NameFx() {
  }

  public static int tier(int id) {
    return TABLE[Math.max(0, Math.min(COUNT - 1, id))].tier;
  }

  public static int price(int id) {
    return PRICES[tier(id)];
  }

  // ------------------------------------------------------------------ Eimer im Shop

  /** Preis eines Eimers: "col:N" = einfarbig (10 bis 25), "fx:N" = Effekt. */
  public static int bucketPrice(String key) {
    try {
      if (key.startsWith("col:")) {
        int i = Integer.parseInt(key.substring(4));
        return isBase(i) ? 0 : 10 + (i / 4) * 5;
      }
      if (key.startsWith("fx:")) {
        return price(Integer.parseInt(key.substring(3)));
      }
    } catch (NumberFormatException e) {
      // faellt unten auf "nicht kaufbar"
    }
    return Integer.MAX_VALUE;
  }

  /** Auswahltext zu einem Eimer ("c:RRGGBB" oder "f:N"). */
  public static String bucketChoice(String key) {
    if (key.startsWith("col:")) {
      return solid(COLORS[Math.max(0, Math.min(COLORS.length - 1, Integer.parseInt(key.substring(4))))]);
    }
    return effect(Integer.parseInt(key.substring(3)));
  }

  /** Seltenheit: 0 = einfarbig, 1 = Farbverlauf, 2 = Animation. */
  public static int rarity(String key) {
    if (key.startsWith("col:")) {
      return 0;
    }
    return TABLE[Math.max(0, Math.min(COUNT - 1, Integer.parseInt(key.substring(3))))].mode == MODE_GRADIENT ? 1 : 2;
  }

  /** Die vier Eimer des Tages: drei einfarbige, der vierte mit etwas Glueck ein Verlauf (22 %) oder eine Animation (8 %). */
  public static String[] dailyBuckets() {
    java.util.Random rnd = new java.util.Random(java.time.LocalDate.now().toEpochDay() * 0x9E3779B97F4A7C15L + 0xC0105L);
    java.util.List<Integer> cols = new java.util.ArrayList<>();
    for (int i = 0; i < COLORS.length; i++) {
      if (!isBase(i)) { // die Grundfarben hat jeder schon
        cols.add(i);
      }
    }
    java.util.Collections.shuffle(cols, rnd);
    String[] out = new String[4];
    for (int i = 0; i < 3; i++) {
      out[i] = "col:" + cols.get(i);
    }
    float r = rnd.nextFloat();
    java.util.List<Integer> grad = new java.util.ArrayList<>(), anim = new java.util.ArrayList<>();
    for (int i = 0; i < COUNT; i++) {
      (TABLE[i].mode == MODE_GRADIENT ? grad : anim).add(i);
    }
    if (r < 0.08F) {
      out[3] = "fx:" + anim.get(rnd.nextInt(anim.size()));
    } else if (r < 0.30F) {
      out[3] = "fx:" + grad.get(rnd.nextInt(grad.size()));
    } else {
      out[3] = "col:" + cols.get(3);
    }
    return out;
  }

  // ------------------------------------------------------------------ Auswahl als Text

  public static String solid(int rgb) {
    return "c:" + String.format("%06X", rgb & 0xFFFFFF);
  }

  public static String effect(int id) {
    return "f:" + id;
  }

  /** Gueltige Auswahl? (Wird auch fuer Nachrichten anderer Spieler benutzt, deshalb streng.) */
  public static boolean valid(String choice) {
    if (choice == null) {
      return false;
    }
    if (choice.length() == 8 && choice.startsWith("c:")) {
      for (int i = 2; i < 8; i++) {
        if (Character.digit(choice.charAt(i), 16) < 0) {
          return false;
        }
      }
      return true;
    }
    if (choice.startsWith("f:") && choice.length() <= 5) {
      try {
        int id = Integer.parseInt(choice.substring(2));
        return id >= 0 && id < COUNT;
      } catch (NumberFormatException e) {
        return false;
      }
    }
    return false;
  }

  public static int mode(int id) {
    return TABLE[Math.max(0, Math.min(COUNT - 1, id))].mode;
  }

  /** Nummer des Effekts oder -1, wenn die Auswahl eine Farbe oder leer ist. */
  public static int effectId(String choice) {
    return valid(choice) && choice.startsWith("f:") ? Integer.parseInt(choice.substring(2)) : -1;
  }

  // ------------------------------------------------------------------ Farben berechnen

  private static int lerp(int a, int b, float t) {
    int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
    int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
    int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
    return (r << 16) | (g << 8) | bl;
  }

  /** Punkt auf dem Farbband; cyclic = nach der letzten Farbe geht es wieder zur ersten. */
  private static int sample(int[] c, float t, boolean cyclic) {
    if (c.length == 1) {
      return c[0];
    }
    int n = cyclic ? c.length : c.length - 1;
    float p = cyclic ? ((t % 1F) + 1F) % 1F * n : Math.max(0F, Math.min(1F, t)) * n;
    int i = (int) p;
    if (i >= n) {
      i = n - 1;
    }
    return lerp(c[i], c[(i + 1) % c.length], p - i);
  }

  private static int hsv(float h) {
    return java.awt.Color.HSBtoRGB(((h % 1F) + 1F) % 1F, 0.75F, 1F) & 0xFFFFFF;
  }

  private static int hash(int a, long b) {
    long h = a * 73856093L ^ b * 19349663L;
    h ^= h >>> 13;
    h *= 0x5bd1e995L;
    return (int) ((h ^ (h >>> 15)) & 0x7FFFFFFF);
  }

  /** Farbe (RGB) des Zeichens index von len zur Zeit now (Millisekunden). */
  public static int colorAt(String choice, int index, int len, long now) {
    if (!valid(choice)) {
      return 0xFFFFFF;
    }
    if (choice.startsWith("c:")) {
      return Integer.parseInt(choice.substring(2), 16);
    }
    Fx fx = TABLE[Integer.parseInt(choice.substring(2))];
    float pos = len <= 1 ? 0F : index / (float) (len - 1);
    float sec = now / 1000F;
    switch (fx.mode) {
      case MODE_GRADIENT:
        return sample(fx.colors, pos, false);
      case MODE_FLOW:
        return sample(fx.colors, pos * 0.8F - sec * 0.18F, true);
      case MODE_SWITCH:
        return sample(fx.colors, sec * 0.22F, true);
      case MODE_SHINE: {
        int base = sample(fx.colors, pos, false);
        float spot = (sec * 7F) % (len + 8) - 4F, d = Math.abs(index - spot);
        return d < 3F ? lerp(base, 0xFFFFFF, (1F - d / 3F) * 0.85F) : base;
      }
      case MODE_SPARKLE: {
        int base = sample(fx.colors, pos * 0.8F - sec * 0.10F, true);
        return hash(index, now / 140) % 7 == 0 ? lerp(base, 0xFFFFFF, 0.9F) : base;
      }
      default:
        return hsv(pos * 0.9F - sec * 0.25F);
    }
  }

  /** Der Name als Chat-Text, jedes Zeichen in seiner eigenen Farbe. */
  public static Component render(String name, String choice, long now) {
    if (name == null || name.isEmpty() || !valid(choice)) {
      return null;
    }
    int len = name.length();
    if (choice.startsWith("c:")) {
      return Component.text(name, TextColor.color(colorAt(choice, 0, len, now)));
    }
    Component out = Component.text("");
    for (int i = 0; i < len; i++) {
      out = out.append(Component.text(String.valueOf(name.charAt(i)), TextColor.color(colorAt(choice, i, len, now))));
    }
    return out;
  }
}
