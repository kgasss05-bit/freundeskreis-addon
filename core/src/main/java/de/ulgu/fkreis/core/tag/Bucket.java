package de.ulgu.fkreis.core.tag;

import de.ulgu.fkreis.core.gfx.G;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * Zeichnet den ORIGINAL-Wassereimer aus dem Spiel (textures/item/water_bucket.png) und faerbt nur das Wasser darin
 * in der gewaehlten Farbe um. u = Groesse eines Pixels, der Eimer ist 16 x 16 Pixel gross.
 */
public final class Bucket {

  private static Icon icon;

  /** Die blauen Wasserpixel im Original-Eimer: {x, y, Helligkeit 0..2 (dunkel bis hell)}. */
  private static final int[][] WATER = {
      {4, 3, 0}, {5, 3, 1}, {6, 3, 2}, {7, 3, 1}, {8, 3, 1}, {9, 3, 1}, {10, 3, 1}, {11, 3, 0},
      {3, 4, 0}, {4, 4, 2}, {5, 4, 2}, {6, 4, 2}, {7, 4, 2}, {8, 4, 1}, {9, 4, 2}, {10, 4, 1}, {11, 4, 2}, {12, 4, 0},
      {5, 5, 0}, {6, 5, 1}, {7, 5, 2}, {8, 5, 2}, {9, 5, 1}, {10, 5, 0}};

  private Bucket() {
  }

  private static int shade(int rgb, float f) {
    int r = Math.min(255, (int) (((rgb >> 16) & 255) * f)), g = Math.min(255, (int) (((rgb >> 8) & 255) * f)), b = Math.min(255, (int) ((rgb & 255) * f));
    return (r << 16) | (g << 8) | b;
  }

  public static void draw(Stack s, float x, float y, float u, String choice, int seed, long now) {
    if (icon == null) {
      icon = Icon.texture(ResourceLocation.create("minecraft", "textures/item/water_bucket.png"));
    }
    G.icon(s, icon, x, y, 16 * u, 16 * u);
    for (int[] p : WATER) {
      int rgb = NameFx.colorAt(choice, p[0] - 3, 10, now);
      G.rect(s, x + p[0] * u, y + p[1] * u, u, u, 0xFF000000 | shade(rgb, 0.75F + 0.2F * p[2]));
    }
  }
}
