package de.ulgu.fkreis.core.lyrics.render;

import de.ulgu.fkreis.core.lyrics.config.Animation;
import net.labymod.api.client.gfx.pipeline.renderer.text.TextRenderingOptions;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;

/** Zeichnet eine Zeile Buchstabe fuer Buchstabe auf den Bildschirm (fuer HUD und Cinematic). */
public final class ScreenText {

  private static final int FLAGS = TextRenderingOptions.SHADOW | TextRenderingOptions.USE_FLOATING_POINT_VALUES;

  private ScreenText() {
  }

  /**
   * Kleiner Equalizer (fuer instrumentale Stellen). Die Balken sind nachgebildet, da Windows keine
   * Lautstaerkedaten liefert, bewegen sich aber im geschaetzten Tempo des Songs.
   */
  public static void visualizer(ScreenContext context, float centerX, float y, float width, float height,
      float alpha, float tempo) {
    int bars = 15;
    float gap = width / bars;
    float bw = Math.max(1F, gap * 0.6F);
    long now = System.currentTimeMillis();
    double speed = 0.6 + tempo * 0.5;
    int text = de.ulgu.fkreis.core.lyrics.LyricsModule.get().configuration().textColor().get().get() & 0xFFFFFF;
    int hl = LineStyle.highlightRgb();
    for (int i = 0; i < bars; i++) {
      double t = now / 1000.0 * speed;
      double v = 0.35 + 0.3 * Math.sin(t * 5.1 + i * 0.9) + 0.2 * Math.sin(t * 8.3 + i * 2.3) + 0.15 * Math.sin(t * 2.7 + i);
      float h = (float) Math.max(0.12, Math.min(1.0, v)) * height;
      float x = centerX - width / 2F + i * gap + (gap - bw) / 2F;
      int rgb = de.ulgu.fkreis.core.lyrics.LyricsModule.get().configuration().rainbowText().get()
          ? LineStyle.rainbow(i * 3, now) : mix(text, hl, i / (float) (bars - 1));
      context.canvas().submitRelativeRect(x, y + height - h, bw, h, ((int) (alpha * 230) << 24) | rgb);
    }
  }

  private static int mix(int a, int b, float t) {
    int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
    int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
    int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
    return (r << 16) | (g << 8) | bl;
  }

  /** Breite des Texts in GUI-Pixeln bei Groesse 1. */
  public static float width(ScreenContext context, String text, boolean bold) {
    ScreenCanvas canvas = context.canvas();
    float w = 0;
    for (int i = 0; i < text.length(); i++) {
      w += canvas.getTextWidth(String.valueOf(text.charAt(i))) + (bold ? 1 : 0);
    }
    return w;
  }

  /**
   * Zeichnet text zentriert um centerX.
   *
   * @param colors     ARGB pro Zeichen
   * @param size       Grundgroesse
   * @param alpha      Gesamt-Sichtbarkeit 0..1
   * @param animation  Animation der Zeile (oder null)
   * @param sinceStart ms seit Beginn der Zeile (fuer die Animation)
   */
  public static void drawCentered(
      ScreenContext context, String text, int[] colors,
      float centerX, float y, float size, float alpha, boolean bold,
      Animation animation, long sinceStart
  ) {
    if (text.isEmpty()) {
      return;
    }
    float scale = size;
    float lineAlpha = alpha;
    float offY = 0;
    int visible = text.length();
    if (animation != null) {
      scale *= animation.scale(sinceStart);
      lineAlpha *= animation.alpha(sinceStart);
      offY = animation.offsetY(sinceStart) * 9F;
      visible = animation.visibleChars(sinceStart, text.length());
    }
    if (lineAlpha <= 0.01F) {
      return;
    }
    float w = width(context, text, bold);
    ScreenCanvas canvas = context.canvas();
    context.pushStack();
    context.translate(centerX, y + 4.5F * size, 0);
    context.scale(scale, scale, 1F);
    float x = -w / 2F;
    for (int i = 0; i < visible; i++) {
      String c = String.valueOf(text.charAt(i));
      float cw = canvas.getTextWidth(c) + (bold ? 1 : 0);
      if (text.charAt(i) != ' ') {
        float a = lineAlpha;
        float dy = offY;
        if (animation != null) {
          a *= animation.charAlpha(sinceStart, i);
          dy += animation.charOffsetY(sinceStart, i) * 9F;
        }
        int argb = LineStyle.fade(colors[i], a);
        if (((argb >>> 24) & 255) > 4) {
          canvas.submitText(c, x, dy - 4.5F, argb, FLAGS);
          if (bold) {
            canvas.submitText(c, x + 0.75F, dy - 4.5F, argb, TextRenderingOptions.USE_FLOATING_POINT_VALUES);
          }
        }
      }
      x += cw;
    }
    context.popStack();
  }
}
