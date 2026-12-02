package de.ulgu.fkreis.core.tutorial;

import de.ulgu.fkreis.core.gfx.G;
import java.util.HashMap;
import java.util.Map;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * Der eigene Spieler als Figur aus seinem Skin (64 x 64, sonst Steve). Jedes Koerperteil ist ein Quader, von dem je
 * nach Drehung Vorder- oder Rueckseite und eine Seite zu sehen sind. Arme, Beine und Kopf lassen sich in der
 * Bildebene um Schulter, Huefte und Hals schwenken – damit winkt, zeigt und redet die Figur.
 */
final class Figure {

  /** Haltung: Winkel in Grad (positiv = im Uhrzeigersinn auf dem Bildschirm). */
  static final class Pose {
    float yaw;      // Drehung um die eigene Achse in Bogenmass (0 = schaut zum Betrachter)
    float head;     // Kopf neigen
    float armLeft;  // Arm auf der linken Bildschirmseite
    float armRight; // Arm auf der rechten Bildschirmseite (zeigt zum Hologramm)
    float legLeft;
    float legRight;
    float bob;      // Hoch/runter in Skin-Pixeln
  }

  private static final ResourceLocation STEVE = ResourceLocation.create("minecraft", "textures/entity/player/wide/steve.png");
  private static ResourceLocation skin = STEVE;
  private static final Map<Integer, Icon> SPRITES = new HashMap<>();

  private Figure() {
  }

  /** Der Skin des eigenen Spielers (faellt auf Steve zurueck, solange keiner geladen ist). */
  static ResourceLocation ownSkin() {
    try {
      var p = net.labymod.api.Laby.labyAPI().minecraft().getClientPlayer();
      ResourceLocation r = p == null ? null : p.skinTexture();
      return r != null ? r : STEVE;
    } catch (Throwable t) {
      return STEVE;
    }
  }

  private static Icon sprite(int x, int y, int w, int h) {
    return SPRITES.computeIfAbsent((x << 24) | (y << 16) | (w << 8) | h, k -> G.sprite(skin, x, y, w, h, 64, 64));
  }

  private static void quad(Stack c, int tx, int ty, int tw, int th, float left, float right, float y, float h, int shade) {
    float w = right - left;
    if (w < 0.4F) {
      return;
    }
    G.icon(c, sprite(tx, ty, tw, th), left, y, w, h);
    if (shade != 0) {
      G.rect(c, left, y, w, h, shade);
    }
  }

  /** Quader: w breit, h hoch, d tief, Textur ab (ox, oy). grow blaeht ihn fuer die zweite Skin-Ebene auf. */
  private static void box(Stack c, float cx, float y, int w, int h, int d, int ox, int oy, float a, float u, float grow) {
    float cos = (float) Math.cos(a);
    float sin = (float) Math.sin(a);
    float hw = (w / 2F + grow) * u;
    float hd = (d / 2F + grow) * u;
    float hh = (h + 2 * grow) * u;
    y -= grow * u;
    boolean base = grow == 0F;
    if (cos > 0) {
      quad(c, ox + d, oy + d, w, h, cx - hw * cos + hd * sin, cx + hw * cos + hd * sin, y, hh, 0);
    } else {
      quad(c, ox + 2 * d + w, oy + d, w, h, cx + hw * cos - hd * sin, cx - hw * cos - hd * sin, y, hh, base ? 0x22000000 : 0);
    }
    if (sin < 0) {
      quad(c, ox + d + w, oy + d, d, h, cx + hw * cos + hd * sin, cx + hw * cos - hd * sin, y, hh, base ? 0x40000000 : 0);
    } else {
      quad(c, ox, oy + d, d, h, cx - hw * cos - hd * sin, cx - hw * cos + hd * sin, y, hh, base ? 0x40000000 : 0);
    }
  }

  /** Ein Koerperteil (beide Skin-Ebenen), geschwenkt um den Punkt (Mitte, pivotY). */
  private static void part(Stack c, float cx, float y, float px, int w, int h, int d, int ox, int oy, int ox2, int oy2,
      float a, float u, float deg, float pivotY) {
    float x = cx + px * (float) Math.cos(a) * u;
    boolean turn = Math.abs(deg) > 0.05F;
    if (turn) {
      G.push(c);
      G.rotate(c, deg, x, pivotY);
    }
    box(c, x, y, w, h, d, ox, oy, a, u, 0F);
    box(c, x, y, w, h, d, ox2, oy2, a, u, 0.3F);
    if (turn) {
      G.pop(c);
    }
  }

  /**
   * @param cx Mitte der Figur
   * @param y  Oberkante des Kopfes
   * @param u  Groesse eines Skin-Pixels
   */
  static void draw(Stack c, float cx, float y, float u, Pose p) {
    ResourceLocation now = ownSkin();
    if (!now.equals(skin)) {
      skin = now;
      SPRITES.clear();
    }
    float a = p.yaw;
    float ground = y + 31 * u;
    y += p.bob * u;
    G.rect(c, cx - 9 * u, ground, 18 * u, 2 * u, 0x40000000); // Schatten bleibt am Boden
    boolean plusFar = Math.sin(a) > 0;
    float shoulder = y + 10 * u, hip = y + 20 * u;
    for (int pass = 0; pass < 2; pass++) {
      boolean plus = pass == 0 ? plusFar : !plusFar;
      if (pass == 1) {
        part(c, cx, y + 8 * u, 0, 8, 12, 4, 16, 16, 16, 32, a, u, 0, 0); // Rumpf
      }
      if (plus) {
        part(c, cx, y + 20 * u, 2, 4, 12, 4, 16, 48, 0, 48, a, u, p.legRight, hip);
        part(c, cx, y + 8 * u, 6, 4, 12, 4, 32, 48, 48, 48, a, u, p.armRight, shoulder);
      } else {
        part(c, cx, y + 20 * u, -2, 4, 12, 4, 0, 16, 0, 32, a, u, p.legLeft, hip);
        part(c, cx, y + 8 * u, -6, 4, 12, 4, 40, 16, 40, 32, a, u, p.armLeft, shoulder);
      }
    }
    // Kopf neigt sich um den Hals
    G.push(c);
    G.rotate(c, p.head, cx, y + 8 * u);
    box(c, cx, y, 8, 8, 8, 0, 0, a, u, 0F);
    box(c, cx, y, 8, 8, 8, 32, 0, a, u, 0.5F);
    G.pop(c);
  }
}
