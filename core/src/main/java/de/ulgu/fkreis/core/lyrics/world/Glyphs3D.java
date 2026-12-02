package de.ulgu.fkreis.core.lyrics.world;

import de.ulgu.fkreis.core.lyrics.config.Animation;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.laby3d.render.queue.SubmissionCollector;
import net.labymod.api.laby3d.render.queue.submissions.IconSubmission.DisplayMode;

/**
 * Pixel-Schrift fuer die 3D-Anzeige (Monocraft-Font, 6x9 Pixel pro Buchstabe) mit echter Tiefe:
 * Vorderseite, Rueckseite und Seitenflaechen jedes Pixels.
 */
final class Glyphs3D {

  static final float HEIGHT = 9F;
  private static final float SPACE = 4F;
  /** Etwas mehr Abstand zwischen den Buchstaben, damit sie besser lesbar sind. */
  private static final float TRACKING = 0.6F;
  /** true = neuer Stil (Umriss + Abstand), false = alter 3D-Text. Wird vor dem Zeichnen gesetzt. */
  static volatile boolean outlined;

  private static final int[] CODES = {
      33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56,
      57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80,
      81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 101, 102, 103,
      104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122,
      123, 124, 125, 126, 176, 196, 214, 220, 223, 228, 246, 252, 8364};
  private static final int[] W = {
      2, 4, 6, 6, 6, 6, 2, 4, 4, 4, 6, 3, 6, 2, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 2, 3, 5, 6, 5, 6, 6,
      6, 6, 6, 6, 6, 6, 6, 6, 4, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 4, 6, 4, 6, 6, 3,
      6, 6, 6, 6, 6, 5, 6, 6, 5, 6, 5, 5, 6, 6, 6, 6, 6, 6, 6, 5, 6, 6, 6, 6, 6, 6, 5, 2, 5, 6, 5, 6,
      6, 6, 6, 6, 6, 6, 6};
  private static final int[] OFF = {
      2, 1, 0, 0, 0, 0, 2, 1, 1, 1, 0, 1, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 1, 0, 0, 1, 0, 0,
      0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 0, 1,
      0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 2, 1, 0, 0, 0,
      0, 0, 0, 0, 0, 0, 0};

  private static final Map<Integer, Integer> INDEX = new HashMap<>();
  private static final ResourceLocation ATLAS = ResourceLocation.create("fkreis", "textures/lyrics/font/glyphs.png");
  private static final Icon[] ICONS = new Icon[CODES.length];
  private static Icon white;

  static {
    for (int i = 0; i < CODES.length; i++) {
      INDEX.put(CODES[i], i);
    }
  }

  private Glyphs3D() {
  }

  /** Ersetzt Zeichen, die der Font nicht kennt (é -> e, ’ -> ' usw.). */
  static String sanitize(String text) {
    StringBuilder sb = new StringBuilder(text.length());
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c == ' ' || INDEX.containsKey((int) c)) {
        sb.append(c);
        continue;
      }
      switch (c) {
        case '’', '‘', '´', '`' -> sb.append('\'');
        case '“', '”', '„' -> sb.append('"');
        case '–', '—' -> sb.append('-');
        case '…' -> sb.append('.');
        case '♪', '♫' -> sb.append('*');
        default -> {
          String base = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
          char b = base.isEmpty() ? '?' : base.charAt(0);
          sb.append(INDEX.containsKey((int) b) ? b : (Character.isLetterOrDigit(c) ? '?' : ' '));
        }
      }
    }
    return sb.toString();
  }

  static float width(String text) {
    float w = 0;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      w += c == ' ' ? SPACE : W[index(c)] + (outlined ? TRACKING : 0F);
    }
    return w;
  }

  /**
   * Zeichnet text ab (x, y) in Glyph-Einheiten.
   *
   * @param colors ARGB pro Zeichen (Alpha wird mit alpha multipliziert)
   * @param depth  Dicke in Glyph-Einheiten (0 = flach)
   */
  static void draw(
      Stack stack, SubmissionCollector out, String text, int[] colors,
      float x, float y, float alpha, float depth, Animation animation, long since
  ) {
    int visible = animation == null ? text.length() : animation.visibleChars(since, text.length());
    float cx = x;
    for (int i = 0; i < visible; i++) {
      char c = text.charAt(i);
      if (c == ' ') {
        cx += SPACE;
        continue;
      }
      int idx = index(c);
      float a = alpha;
      float dy = 0;
      if (animation != null) {
        a *= animation.charAlpha(since, i);
        dy = animation.charOffsetY(since, i) * HEIGHT;
      }
      int argb = colors[Math.min(i, colors.length - 1)];
      int al = (int) (((argb >>> 24) & 255) * Math.max(0F, Math.min(1F, a)));
      if (al > 4) {
        drawGlyph(stack, out, idx, cx - OFF[idx], y + dy, argb & 0xFFFFFF, al << 24, depth);
      }
      cx += W[idx] + (outlined ? TRACKING : 0F);
    }
  }

  private static void drawGlyph(Stack stack, SubmissionCollector out, int idx, float gx, float gy,
      int rgb, int alpha, float depth) {
    if (depth > 0.01F) {
      // Rueckseite
      stack.push();
      stack.translate(0, 0, depth);
      out.submitIcon(stack, icon(idx), DisplayMode.NORMAL, gx, gy, 6F, 9F, alpha | darken(rgb, 0.42F));
      stack.pop();
      // Seiten: links/rechts etwas dunkler, oben hell, unten dunkel
      byte[] faces = GlyphFaces.FACES[idx];
      for (int f = 0; f + 3 < faces.length; f += 4) {
        int type = faces[f];
        float fx = gx + faces[f + 1];
        float fy = gy + faces[f + 2];
        int len = faces[f + 3];
        float shade = switch (type) {
          case 0 -> 0.72F;
          case 1 -> 0.6F;
          case 2 -> 0.86F;
          default -> 0.5F;
        };
        side(stack, out, fx, fy, depth, len, type <= 1, alpha | darken(rgb, shade));
      }
    }
    if (!outlined) {
      out.submitIcon(stack, icon(idx), DisplayMode.NORMAL, gx, gy, 6F, 9F, alpha | rgb);
      return;
    }
    // Dunkler Umriss direkt hinter der Vorderseite: macht die Schrift auf jedem Hintergrund lesbar
    int rim = alpha | darken(rgb, 0.16F);
    stack.push();
    stack.translate(0, 0, 0.04F);
    out.submitIcon(stack, icon(idx), DisplayMode.NORMAL, gx - 0.55F, gy, 6F, 9F, rim);
    out.submitIcon(stack, icon(idx), DisplayMode.NORMAL, gx + 0.55F, gy, 6F, 9F, rim);
    out.submitIcon(stack, icon(idx), DisplayMode.NORMAL, gx, gy - 0.55F, 6F, 9F, rim);
    out.submitIcon(stack, icon(idx), DisplayMode.NORMAL, gx, gy + 0.55F, 6F, 9F, rim);
    stack.pop();
    out.submitIcon(stack, icon(idx), DisplayMode.NORMAL, gx, gy, 6F, 9F, alpha | rgb);
  }

  /** Eine Seitenflaeche, beidseitig (damit sie aus jeder Richtung sichtbar ist). */
  private static void side(Stack stack, SubmissionCollector out, float x, float y, float depth, int len,
      boolean vertical, int argb) {
    for (int k = 0; k < 2; k++) {
      float dir = k == 0 ? 1F : -1F;
      stack.push();
      stack.translate(x, y, 0);
      if (vertical) {
        stack.rotate(-90F * dir, 0, 1, 0);
        out.submitIcon(stack, white(), DisplayMode.NORMAL, k == 0 ? 0 : -depth, 0, depth, len, argb);
      } else {
        stack.rotate(90F * dir, 1, 0, 0);
        out.submitIcon(stack, white(), DisplayMode.NORMAL, 0, k == 0 ? 0 : -depth, len, depth, argb);
      }
      stack.pop();
    }
  }

  private static int index(char c) {
    Integer i = INDEX.get((int) c);
    return i == null ? INDEX.get((int) '?') : i;
  }

  private static Icon icon(int idx) {
    Icon icon = ICONS[idx];
    if (icon == null) {
      icon = Icon.sprite(ATLAS, (idx % 16) * 6, (idx / 16) * 9, 6, 9, 96, 64);
      ICONS[idx] = icon;
    }
    return icon;
  }

  private static Icon white() {
    if (white == null) {
      white = Icon.texture(ResourceLocation.create("fkreis", "textures/lyrics/white.png"));
    }
    return white;
  }

  private static int darken(int rgb, float f) {
    int r = (int) (((rgb >> 16) & 255) * f);
    int g = (int) (((rgb >> 8) & 255) * f);
    int b = (int) ((rgb & 255) * f);
    return (r << 16) | (g << 8) | b;
  }
}
