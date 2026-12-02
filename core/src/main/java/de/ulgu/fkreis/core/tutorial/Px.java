package de.ulgu.fkreis.core.tutorial;

import de.ulgu.fkreis.core.gfx.G;
import java.util.HashMap;
import java.util.Map;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * Kleine Zeichenflaeche fuer die Tutorial-Szenen: 320 x 180 Pixel, die auf die echte Groesse skaliert werden.
 * Farben werden als CSS-Text angegeben ("#f2c94c", "#0008"), damit die Szenen genauso aussehen wie auf der Testseite.
 */
final class Px {

  static final float W = 320;
  static final float H = 180;
  private static final ResourceLocation SKIN = ResourceLocation.create("fkreis", "textures/tutorial/horst.png");
  private static final Map<String, Integer> COLORS = new HashMap<>();

  Stack s;
  boolean de;
  float alpha = 1F;
  private int depth;

  void begin(Stack s, float x, float y, float scale, boolean de) {
    this.s = s;
    this.de = de;
    this.alpha = 1F;
    this.depth = 0;
    s.push();
    s.translate(x, y, 0F);
    s.scale(scale, scale, 1F);
  }

  void end() {
    this.s.pop();
  }

  String t(String de, String en) {
    return this.de ? de : en;
  }

  // ---------------------------------------------------------------- Farben

  static int c(String css) {
    Integer v = COLORS.get(css);
    if (v != null) {
      return v;
    }
    String h = css.substring(1);
    int a = 255, r, g, b;
    if (h.length() == 3 || h.length() == 4) {
      r = Integer.parseInt(h.substring(0, 1), 16) * 17;
      g = Integer.parseInt(h.substring(1, 2), 16) * 17;
      b = Integer.parseInt(h.substring(2, 3), 16) * 17;
      if (h.length() == 4) {
        a = Integer.parseInt(h.substring(3, 4), 16) * 17;
      }
    } else {
      r = Integer.parseInt(h.substring(0, 2), 16);
      g = Integer.parseInt(h.substring(2, 4), 16);
      b = Integer.parseInt(h.substring(4, 6), 16);
      if (h.length() == 8) {
        a = Integer.parseInt(h.substring(6, 8), 16);
      }
    }
    int out = (a << 24) | (r << 16) | (g << 8) | b;
    COLORS.put(css, out);
    return out;
  }

  static int rgba(int r, int g, int b, float a) {
    return (Math.round(Math.max(0, Math.min(1, a)) * 255) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
  }

  static int hsl(float h, float s, float l, float a) {
    h = ((h % 360) + 360) % 360 / 360F;
    s /= 100F;
    l /= 100F;
    float q = l < 0.5F ? l * (1 + s) : l + s - l * s, p = 2 * l - q;
    return rgba((int) (hue(p, q, h + 1F / 3) * 255), (int) (hue(p, q, h) * 255), (int) (hue(p, q, h - 1F / 3) * 255), a);
  }

  private static float hue(float p, float q, float t) {
    if (t < 0) {
      t += 1;
    }
    if (t > 1) {
      t -= 1;
    }
    if (t < 1F / 6) {
      return p + (q - p) * 6 * t;
    }
    if (t < 0.5F) {
      return q;
    }
    if (t < 2F / 3) {
      return p + (q - p) * (2F / 3 - t) * 6;
    }
    return p;
  }

  private static int clamp(int v) {
    return Math.max(0, Math.min(255, v));
  }

  private int fade(int argb) {
    if (this.alpha >= 1F) {
      return argb;
    }
    int a = Math.round((argb >>> 24) * Math.max(0, this.alpha));
    return (a << 24) | (argb & 0xFFFFFF);
  }

  // ---------------------------------------------------------------- Formen

  void r(float x, float y, float w, float h, int argb) {
    if (this.depth == 0) {
      // ohne Drehung/Skalierung auf die Szene beschneiden
      float x2 = Math.min(W, x + w), y2 = Math.min(H, y + h);
      x = Math.max(0, x);
      y = Math.max(0, y);
      w = x2 - x;
      h = y2 - y;
    }
    if (w > 0 && h > 0) {
      G.rect(this.s, x, y, w, h, this.fade(argb));
    }
  }

  void r(float x, float y, float w, float h, String css) {
    this.r(x, y, w, h, c(css));
  }

  void stroke(float x, float y, float w, float h, String css) {
    this.r(x, y, w, 1, css);
    this.r(x, y + h - 1, w, 1, css);
    this.r(x, y, 1, h, css);
    this.r(x + w - 1, y, 1, h, css);
  }

  void dashed(float x, float y, float w, float h, String css) {
    for (float i = 0; i < w; i += 5) {
      this.r(x + i, y, Math.min(3, w - i), 1, css);
      this.r(x + i, y + h - 1, Math.min(3, w - i), 1, css);
    }
    for (float i = 0; i < h; i += 5) {
      this.r(x, y + i, 1, Math.min(3, h - i), css);
      this.r(x + w - 1, y + i, 1, Math.min(3, h - i), css);
    }
  }

  /** Gefuellter Kreis aus waagerechten Streifen. */
  void circle(float cx, float cy, float rad, int argb) {
    if (rad <= 0) {
      return;
    }
    float step = Math.max(0.5F, rad / 24F);
    for (float y = -rad; y < rad; y += step) {
      float m = y + step / 2;
      float hw = (float) Math.sqrt(Math.max(0, rad * rad - m * m));
      this.r(cx - hw, cy + y, 2 * hw, step, argb);
    }
  }

  void circle(float cx, float cy, float rad, String css) {
    this.circle(cx, cy, rad, c(css));
  }

  /** Ring zwischen zwei Radien. */
  void ring(float cx, float cy, float outer, float inner, int argb) {
    float step = Math.max(0.5F, outer / 30F);
    for (float y = -outer; y < outer; y += step) {
      float m = y + step / 2;
      float ho = (float) Math.sqrt(Math.max(0, outer * outer - m * m));
      float hi = Math.abs(m) < inner ? (float) Math.sqrt(inner * inner - m * m) : 0;
      if (hi <= 0) {
        this.r(cx - ho, cy + y, 2 * ho, step, argb);
      } else {
        this.r(cx - ho, cy + y, ho - hi, step, argb);
        this.r(cx + hi, cy + y, ho - hi, step, argb);
      }
    }
  }

  /** Tortenstueck von a0 bis a1 (Bogenmass), aus duennen Strahlen. */
  void wedge(float cx, float cy, float rad, float a0, float a1, int argb) {
    int n = Math.max(2, (int) (Math.abs(a1 - a0) * rad / 1.6F));
    float da = (a1 - a0) / n;
    float thick = rad * Math.abs(da) + 1.2F;
    for (int i = 0; i <= n; i++) {
      float a = a0 + i * da;
      this.push();
      this.rot(a, cx, cy);
      this.r(cx, cy - thick / 2, rad, thick, argb);
      this.pop();
    }
  }

  /** Dreieck nach unten (Zeiger). */
  void pointer(float cx, float top, float w, float h, String css) {
    for (float i = 0; i < h; i += 0.5F) {
      float hw = w / 2 * (1 - i / h);
      this.r(cx - hw, top + i, 2 * hw, 0.5F, css);
    }
  }

  // ---------------------------------------------------------------- Transform

  void push() {
    this.s.push();
    this.depth++;
  }

  void pop() {
    this.s.pop();
    this.depth--;
  }

  void translate(float x, float y) {
    this.s.translate(x, y, 0F);
  }

  void scale(float sx, float sy) {
    this.s.scale(sx, sy, 1F);
  }

  /** Drehung in Bogenmass um (cx, cy). */
  void rot(float rad, float cx, float cy) {
    this.s.translate(cx, cy, 0F);
    this.s.rotate((float) Math.toDegrees(rad), 0F, 0F, 1F);
    this.s.translate(-cx, -cy, 0F);
  }

  // ---------------------------------------------------------------- Text

  /** sz wie auf der Testseite (Pixel bei 320 x 180). al: 0 links, 1 Mitte, 2 rechts. */
  void text(String t, float x, float y, float sz, String css, int al, boolean shadow) {
    this.text(t, x, y, sz, c(css), al, shadow);
  }

  void text(String t, float x, float y, float sz, int argb, int al, boolean shadow) {
    float sc = sz / 10.5F;
    float w = G.width(t) * sc;
    float xx = al == 1 ? x - w / 2 : al == 2 ? x - w : x;
    G.text(this.s, t, xx, y, this.fade(argb), sc, shadow);
  }

  void t(String t, float x, float y, float sz, String css) {
    this.text(t, x, y, sz, css, 0, false);
  }

  void tc(String t, float x, float y, float sz, String css) {
    this.text(t, x, y, sz, css, 1, false);
  }

  /** Mit Schatten (wie TS auf der Testseite). */
  void ts(String t, float x, float y, float sz, String css, int al) {
    this.text(t, x, y, sz, css, al, true);
  }

  static float width(String t, float sz) {
    return G.width(t) * sz / 10.5F;
  }

  // ---------------------------------------------------------------- Bilder

  void skin(int sx, int sy, int w, int h, float x, float y, float dw, float dh) {
    this.sprite(SKIN, sx, sy, w, h, 64, 64, x, y, dw, dh);
  }

  /** Ausschnitt aus einer Textur (z. B. ein Minecraft-Skin). */
  void sprite(ResourceLocation loc, int sx, int sy, int w, int h, int texW, int texH, float x, float y, float dw, float dh) {
    G.icon(this.s, G.sprite(loc, sx, sy, w, h, texW, texH), x, y, dw, dh);
  }

  /** Ganze Textur (Spawn-Ei, Block, Muenze, ...). */
  void icon(Icon icon, float x, float y, float w, float h) {
    if (icon != null && w > 0 && h > 0) {
      G.icon(this.s, icon, x, y, w, h);
    }
  }
}
