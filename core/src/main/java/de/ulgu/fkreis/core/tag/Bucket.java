package de.ulgu.fkreis.core.tag;

import de.ulgu.fkreis.core.gfx.G;
import net.labymod.api.client.render.matrix.Stack;

/** Zeichnet einen Farbeimer (wie der Wassereimer, nur mit gefaerbtem Inhalt) aus Pixeln. u = Groesse eines Pixels, das Bild ist 24 x 24 Pixel gross. */
public final class Bucket {

  private Bucket() {
  }

  private static int hash(int a, long b) {
    long h = a * 374761393L + b * 668265263L;
    h = (h ^ (h >>> 13)) * 1274126177L;
    return (int) ((h ^ (h >>> 16)) & 0x7FFFFFFF);
  }

  private static int mix(int a, int b, float t) {
    int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
    int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
    int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
    return (r << 16) | (g << 8) | bl;
  }

  private static void p(Stack s, float x, float y, float u, int px, int py, int w, int h, int argb) {
    G.rect(s, x + px * u, y + py * u, w * u, h * u, argb);
  }

  public static void draw(Stack s, float x, float y, float u, String choice, int seed, long now) {
    int top = NameFx.colorAt(choice, 1, 8, now), bot = NameFx.colorAt(choice, 6, 8, now);
    int iron = 0xFF9A9AA2, dark = 0xFF5C5C66, hi = 0xFFD0D0D8;
    p(s, x, y, u, 6, 3, 12, 1, dark);
    p(s, x, y, u, 5, 4, 1, 1, dark);
    p(s, x, y, u, 18, 4, 1, 1, dark);
    p(s, x, y, u, 4, 5, 1, 2, dark);
    p(s, x, y, u, 19, 5, 1, 2, dark);
    p(s, x, y, u, 4, 8, 16, 1, hi);
    for (int row = 9; row < 20; row++) {
      int inset = (row - 9) / 5;
      p(s, x, y, u, 4 + inset, row, 1, 1, iron);
      p(s, x, y, u, 19 - inset, row, 1, 1, dark);
      p(s, x, y, u, 5 + inset, row, 14 - 2 * inset, 1, 0xFF000000 | mix(top, bot, (row - 9) / 10F));
    }
    p(s, x, y, u, 5, 9, 14, 1, 0xFF000000 | mix(top, 0xFFFFFF, 0.35F));
    p(s, x, y, u, 6, 20, 12, 1, dark);
    p(s, x, y, u, 6, 10, 1, 8, 0x40FFFFFF);
    int fx = NameFx.effectId(choice);
    if (fx >= 0 && NameFx.mode(fx) == NameFx.MODE_SPARKLE) {
      for (int k = 0; k < 5; k++) {
        if (hash(k + seed, now / 200) % 3 == 0) {
          p(s, x, y, u, 6 + hash(k, seed) % 12, 10 + hash(seed, k) % 9, 1, 1, 0xFFFFFFFF);
        }
      }
    }
    if (fx >= 0 && NameFx.mode(fx) == NameFx.MODE_SHINE) {
      int sx = (int) ((now / 90) % 30) - 6;
      if (sx >= 5 && sx <= 17) {
        p(s, x, y, u, sx, 10, 2, 9, 0x8CFFFFFF);
      }
    }
  }
}
