package de.ulgu.fkreis.core.tag;

import de.ulgu.fkreis.core.FkreisAddon;
import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.loot.Loot;
import de.ulgu.fkreis.core.loot.StickerShopActivity;
import de.ulgu.fkreis.core.ui.FkActivity;
import de.ulgu.fkreis.core.ui.Screens;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.render.matrix.Stack;

/**
 * Name-Tag-Farbe waehlen: oben die Vorschau mit deinem Namen, darunter die einfarbigen Eimer und die Effekt-Eimer, die du im Shop gekauft hast.
 * Ein Klick waehlt, ein zweiter Klick auf dasselbe nimmt es wieder weg.
 */
@AutoActivity
public class NameTagPickerActivity extends FkActivity {

  private int scroll;
  private int maxScroll;

  private static String choice() {
    return FkreisAddon.get().configuration().nameTag().choice().get();
  }

  private static void set(String value) {
    FkreisAddon.get().configuration().nameTag().choice().set(value);
    G.click();
  }

  private static String name() {
    String n = Laby.labyAPI().getName();
    return n == null ? "Steve" : n;
  }

  private List<Integer> owned() {
    List<Integer> out = new ArrayList<>();
    for (int i = 0; i < NameFx.COUNT; i++) {
      if (Loot.get().owned.contains("fx:" + i)) {
        out.add(i);
      }
    }
    return out;
  }

  /** Name mit Farbe oder Effekt an eine Stelle zeichnen. */
  public static void paintName(Stack s, String text, String choice, float x, float y, float scale, long now) {
    float cx = x;
    for (int i = 0; i < text.length(); i++) {
      String ch = String.valueOf(text.charAt(i));
      int rgb = NameFx.valid(choice) ? NameFx.colorAt(choice, i, text.length(), now) : 0xFFFFFF;
      G.text(s, ch, cx, y, 0xFF000000 | rgb, scale, true);
      cx += G.width(ch) * scale;
    }
  }

  public static void paintNameCentered(Stack s, String text, String choice, float cx, float y, float scale, long now) {
    paintName(s, text, choice, cx - G.width(text) * scale / 2F, y, scale, now);
  }

  private static int ownedColors() {
    int n = 0;
    for (int i = 0; i < NameFx.COLORS.length; i++) {
      if (Loot.get().owns("col:" + i)) {
        n++;
      }
    }
    return n;
  }

  /** Reihen fuer die einfarbigen Eimer (acht pro Reihe, mindestens zwei, damit sich das Layout nicht staendig verschiebt). */
  private static int colorRows() {
    return Math.max(2, (ownedColors() + 7) / 8);
  }

  private float swatch() {
    return Math.max(14F, Math.min(24F, (this.w - 60F) / 8F - 4F));
  }

  @Override
  protected void draw(Stack s, float mx, float my) {
    long now = System.currentTimeMillis();
    String cur = choice();
    G.rect(s, this.x, this.y, this.w, this.h, 0xF0151926);
    this.header(s, L.raw("fkreis.settings.nameTag.picker.name"), mx, my);
    float cx = this.x + this.w / 2F, top = this.y + 44;
    // Vorschau
    G.rect(s, cx - 120, top, 240, 34, 0xFF0E1018);
    G.outline(s, cx - 120, top, 240, 34, 1, 0xFF3A4152);
    paintNameCentered(s, name(), cur, cx, top + 9, 2F, now);
    top += 44;
    // freie Farben
    G.text(s, L.t("nametag.colors"), this.x + 30, top, 0xFFB8BCC8, 0.9F, false);
    top += 12;
    float sw = this.swatch(), gap = 4F, rowW = 8 * (sw + gap) - gap, x0 = cx - rowW / 2F;
    int slot = 0;
    for (int i = 0; i < NameFx.COLORS.length; i++) {
      if (!Loot.get().owns("col:" + i)) {
        continue;
      }
      float px = x0 + (slot % 8) * (sw + gap), py = top + (slot / 8) * (sw + gap);
      slot++;
      String c = NameFx.solid(NameFx.COLORS[i]);
      boolean over = G.in(mx, my, px, py, sw, sw), on = c.equals(cur);
      G.rect(s, px - 1, py - 1, sw + 2, sw + 2, on ? 0xFFF2C94C : over ? 0xFFFFFFFF : 0xFF000000);
      G.rect(s, px, py, sw, sw, 0xFF000000 | NameFx.COLORS[i]);
    }
    if (slot == 0) {
      G.centered(s, L.t("nametag.none"), cx, top + 4, 0xFF8A90A0, 0.9F, false);
    }
    top += colorRows() * (sw + gap) + 4;
    // gekaufte Effekte
    G.text(s, L.t("nametag.effects"), this.x + 30, top, 0xFFB8BCC8, 0.9F, false);
    top += 12;
    List<Integer> mine = this.owned();
    float tw = (this.w - 60F - 12F) / 3F, th = 20F, bottom = this.y + this.h - 36F;
    int rows = Math.max(1, (int) ((bottom - top) / (th + 4F)));
    this.maxScroll = Math.max(0, (mine.size() + 2) / 3 - rows);
    this.scroll = Math.max(0, Math.min(this.maxScroll, this.scroll));
    if (mine.isEmpty()) {
      G.centered(s, L.t("nametag.noneEffects"), cx, top + 8, 0xFF8A90A0, 0.9F, false);
    }
    for (int k = this.scroll * 3; k < mine.size() && k < (this.scroll + rows) * 3; k++) {
      int id = mine.get(k);
      float px = this.x + 30 + (k % 3) * (tw + 6), py = top + (k / 3 - this.scroll) * (th + 4);
      String c = NameFx.effect(id);
      boolean over = G.in(mx, my, px, py, tw, th), on = c.equals(cur);
      G.rect(s, px - 1, py - 1, tw + 2, th + 2, on ? 0xFFF2C94C : over ? 0xFFFFFFFF : 0xFF2A3040);
      G.rect(s, px, py, tw, th, 0xFF0E1018);
      paintNameCentered(s, G.fit(name(), tw - 8, 1F), c, px + tw / 2F, py + 6, 1F, now);
    }
    if (this.maxScroll > 0) {
      G.text(s, "▲▼ " + (this.scroll + 1) + "/" + (this.maxScroll + 1), this.x + this.w - 70, top - 12, 0xFF8A90A0, 0.8F, false);
    }
    // unten: Shop-Knopf
    float bx = cx - 90, by = this.y + this.h - 28;
    boolean over = G.in(mx, my, bx, by, 180, 18);
    G.rect(s, bx, by, 180, 18, over ? 0xFFFFE08A : 0xFFF2C94C);
    G.rect(s, bx, by + 16, 180, 2, 0xFF8A6A10);
    G.centered(s, L.t("nametag.shop"), cx, by + 5, 0xFF1A1400, 0.95F, false);
    if (this.starterVisible()) {
      this.drawStarter(s, mx, my, now);
    }
  }

  // ------------------------------------------------------------------ Start-Truhe (einmalig)

  private static final long SHAKE_MS = 1100L, LID_MS = 550L, RISE_MS = 900L;
  /** Wann die Truhe geoeffnet wurde (0 = noch zu). */
  private long starterAt;
  /** Die beiden Gewinne, solange die Truhe angezeigt wird. */
  private String[] won;
  private boolean soundOpen, soundWin;

  private boolean starterVisible() {
    return !Loot.get().starterDone || this.won != null;
  }

  private float[] starterPanel() {
    float pw = Math.min(300F, this.w - 40F), ph = Math.min(230F, this.h - 50F);
    return new float[] {this.x + (this.w - pw) / 2F, this.y + (this.h - ph) / 2F + 8F, pw, ph};
  }

  private float[] starterButton() {
    float[] p = this.starterPanel();
    return new float[] {p[0] + p[2] / 2F - 70F, p[1] + p[3] - 30F, 140F, 20F};
  }

  private boolean starterFinished(long now) {
    return this.starterAt > 0 && now - this.starterAt > SHAKE_MS + LID_MS + RISE_MS;
  }

  // ------------------------------------------------------------------ Original-Minecraft-Truhe in 3D

  private static final net.labymod.api.client.resources.ResourceLocation CHEST_TEX =
      net.labymod.api.client.resources.ResourceLocation.create("minecraft", "textures/entity/chest/normal.png");
  private static final java.util.Map<Integer, net.labymod.api.client.gui.icon.Icon> CHEST_ICONS = new java.util.HashMap<>();
  /** Blickwinkel: leicht von rechts und von oben, wie im Inventar. */
  private static final float YAW = (float) Math.toRadians(32), PITCH = (float) Math.toRadians(24);

  private static net.labymod.api.client.gui.icon.Icon chestPart(int x, int y, int w, int h) {
    return CHEST_ICONS.computeIfAbsent((x << 24) | (y << 16) | (w << 8) | h, k -> G.sprite(CHEST_TEX, x, y, w, h, 64, 64));
  }

  /** Bildpunkt eines Modellpunkts (x, y, z in Truhen-Pixeln, y nach oben, z zum Betrachter). */
  private static float[] project(float x, float y, float z, float cx, float bottom, float u) {
    float x1 = x * (float) Math.cos(YAW) - z * (float) Math.sin(YAW);
    float z1 = x * (float) Math.sin(YAW) + z * (float) Math.cos(YAW);
    float up = y * (float) Math.cos(PITCH) - z1 * (float) Math.sin(PITCH);
    return new float[] {cx + x1 * u, bottom - up * u};
  }

  /** Wie weit eine Richtung zum Betrachter zeigt (> 0 = Seite ist sichtbar). */
  private static float facing(float nx, float ny, float nz) {
    float z1 = nx * (float) Math.sin(YAW) + nz * (float) Math.cos(YAW);
    return z1 * (float) Math.cos(PITCH) + ny * (float) Math.sin(PITCH);
  }

  /**
   * Zeichnet ein Stueck der Truhen-Textur als Parallelogramm: o = Ecke, die zur linken oberen Ecke der Textur gehoert,
   * ex = Ende der oberen Kante, ey = Ende der linken Kante (alles schon auf dem Bildschirm). Dafuer wird die
   * Abbildung in Drehung, Streckung und Drehung zerlegt, damit es mit dem normalen 2D-Zeichnen geht.
   */
  private static void face(Stack s, net.labymod.api.client.gui.icon.Icon icon, float[] o, float[] ex, float[] ey, int shade) {
    float m00 = ex[0] - o[0], m10 = ex[1] - o[1], m01 = ey[0] - o[0], m11 = ey[1] - o[1];
    float det = m00 * m11 - m01 * m10;
    if (Math.abs(det) < 0.5F) {
      return; // steht genau seitlich, nichts zu sehen
    }
    if (det < 0) {
      // Gespiegelte Flaechen wuerden vom Spiel weggelassen (Rueckseite). Deshalb die Textur waagerecht spiegeln:
      // Holz und das mittige Schloss sehen gespiegelt genauso aus.
      face(s, icon, ex, o, new float[] {ey[0] + m00, ey[1] + m10}, shade);
      return;
    }
    float e = (m00 + m11) / 2F, f = (m00 - m11) / 2F, g = (m10 + m01) / 2F, h = (m10 - m01) / 2F;
    float q = (float) Math.sqrt(e * e + h * h), r = (float) Math.sqrt(f * f + g * g);
    float sx = q + r, sy = q - r;
    float a1 = (float) Math.atan2(g, f), a2 = (float) Math.atan2(h, e);
    float theta = (a2 - a1) / 2F, phi = (a2 + a1) / 2F;
    s.push();
    s.translate(o[0], o[1], 0F);
    s.rotate((float) Math.toDegrees(phi), 0F, 0F, 1F);
    s.scale(sx, sy, 1F);
    s.rotate((float) Math.toDegrees(theta), 0F, 0F, 1F);
    G.icon(s, icon, 0, 0, 1, 1);
    if (shade != 0) {
      G.rect(s, 0, 0, 1, 1, shade);
    }
    s.pop();
  }

  /** Punkt am Deckel: um die hintere Kante (y = 10, z = -7) um den Winkel a aufgeklappt. */
  private static float[] lidPoint(float x, float y, float z, float a, float cx, float bottom, float u) {
    float dy = y - 10F, dz = z + 7F;
    float ry = dz * (float) Math.sin(a) + dy * (float) Math.cos(a);
    float rz = dz * (float) Math.cos(a) - dy * (float) Math.sin(a);
    return project(x, 10F + ry, rz - 7F, cx, bottom, u);
  }

  /**
   * Die echte Minecraft-Truhe (Textur aus dem Spiel) schraeg von oben; der Deckel klappt wie im Spiel nach hinten auf.
   * Die Truhen-Textur liegt im Spiel kopfueber, deshalb gehoert ihre obere Kante bei den Seiten nach unten.
   * lid = 0 (zu) bis 1 (ganz offen, 90 Grad).
   */
  private static void chest(Stack s, float cx, float bottom, float u, float lid) {
    float a = (float) Math.toRadians(90F * lid);
    final int TOP = 0, FRONT = 0x30000000, SIDE = 0x58000000;
    // Innenraum (nur sichtbar, wenn offen; der Deckel deckt ihn sonst zu)
    face(s, chestPart(28, 19, 14, 14), project(-7, 10, -7, cx, bottom, u), project(7, 10, -7, cx, bottom, u),
        project(-7, 10, 7, cx, bottom, u), 0);
    // Deckel
    float topFacing = facing(0, (float) Math.cos(a), -(float) Math.sin(a));
    if (topFacing > 0) { // Oberseite
      face(s, chestPart(28, 0, 14, 14), lidPoint(-7, 15, -7, a, cx, bottom, u), lidPoint(7, 15, -7, a, cx, bottom, u),
          lidPoint(-7, 15, 7, a, cx, bottom, u), TOP);
    } else { // Unterseite (innen dunkel)
      face(s, chestPart(14, 0, 14, 14), lidPoint(-7, 10, -7, a, cx, bottom, u), lidPoint(7, 10, -7, a, cx, bottom, u),
          lidPoint(-7, 10, 7, a, cx, bottom, u), 0);
    }
    // rechte Seite des Deckels
    face(s, chestPart(28, 14, 14, 5), lidPoint(7, 10, 7, a, cx, bottom, u), lidPoint(7, 10, -7, a, cx, bottom, u),
        lidPoint(7, 15, 7, a, cx, bottom, u), SIDE);
    // Vorderseite des Deckels (sieht man, solange sie zum Betrachter zeigt)
    if (facing(0, (float) Math.sin(a), (float) Math.cos(a)) > 0) {
      face(s, chestPart(42, 14, 14, 5), lidPoint(-7, 10, 7, a, cx, bottom, u), lidPoint(7, 10, 7, a, cx, bottom, u),
          lidPoint(-7, 15, 7, a, cx, bottom, u), FRONT);
    }
    // Korpus: rechte Seite und Vorderseite
    face(s, chestPart(28, 33, 14, 10), project(7, 0, 7, cx, bottom, u), project(7, 0, -7, cx, bottom, u),
        project(7, 10, 7, cx, bottom, u), SIDE);
    face(s, chestPart(42, 33, 14, 10), project(-7, 0, 7, cx, bottom, u), project(7, 0, 7, cx, bottom, u),
        project(-7, 10, 7, cx, bottom, u), FRONT);
    // Schloss (haengt am Deckel)
    face(s, chestPart(0, 1, 1, 4), lidPoint(1, 8, 8, a, cx, bottom, u), lidPoint(1, 8, 7, a, cx, bottom, u),
        lidPoint(1, 12, 8, a, cx, bottom, u), SIDE);
    face(s, chestPart(1, 1, 2, 4), lidPoint(-1, 8, 8, a, cx, bottom, u), lidPoint(1, 8, 8, a, cx, bottom, u),
        lidPoint(-1, 12, 8, a, cx, bottom, u), FRONT);
  }

  private void drawStarter(Stack s, float mx, float my, long now) {
    G.rect(s, this.x, this.y, this.w, this.h, 0xC0000000);
    float[] p = this.starterPanel();
    G.rect(s, p[0] + 3, p[1] + 4, p[2], p[3], 0x60000000);
    G.rect(s, p[0], p[1], p[2], p[3], 0xF01C1F28);
    G.outline(s, p[0], p[1], p[2], p[3], 1, 0xFF3A4152);
    G.rect(s, p[0], p[1], p[2], 2, 0xFFF2C94C);
    float cx = p[0] + p[2] / 2F;
    G.centered(s, L.t("nametag.starter.title"), cx, p[1] + 10, 0xFFF2C94C, 1.3F, true);
    float u = 4.6F, chestBottom = p[1] + 132F;
    long t = this.starterAt == 0 ? 0 : now - this.starterAt;

    if (this.starterAt == 0) {
      // wartet: Truhe wippt leicht
      float bob = (float) Math.sin(now / 300.0) * 2F;
      chest(s, cx, chestBottom + bob, u, 0F);
      G.centered(s, L.t("nametag.starter.text"), cx, p[1] + 145, 0xFFD8DCE6, 0.9F, false);
    } else {
      float shake = t < SHAKE_MS ? (float) Math.sin(t / 28.0) * 2.5F * (t / (float) SHAKE_MS) : 0F;
      float lk = t < SHAKE_MS ? 0F : Math.min(1F, (t - SHAKE_MS) / (float) LID_MS);
      float lid = 1F - (1F - lk) * (1F - lk) * (1F - lk); // wie im Spiel: schnell auf, sanft auslaufen
      if (t >= SHAKE_MS && !this.soundOpen) {
        this.soundOpen = true;
        G.sound("block.chest.open", 1.0F);
      }
      // Lichtschein aus der Truhe
      if (lid > 0) {
        float glow = Math.min(1F, lid * 1.2F);
        for (int k = 0; k < 6; k++) {
          float gw = 14 * u * (1F + k * 0.25F), gh = 60F + k * 12F;
          G.rect(s, cx - gw / 2F, chestBottom - 10 * u - gh, gw, gh, G.alpha(0x14FFE9A0, glow));
        }
      }
      chest(s, cx + shake, chestBottom, u, lid);
      // die beiden Eimer steigen auf und wandern nach links und rechts
      float rise = t < SHAKE_MS + LID_MS * 0.5F ? -1F : Math.min(1F, (t - SHAKE_MS - LID_MS * 0.5F) / (float) RISE_MS);
      if (rise >= 0 && this.won != null) {
        float e = G.easeBack(rise);
        for (int k = 0; k < 2; k++) {
          String key = this.won[k];
          if (key == null || key.isEmpty()) {
            continue;
          }
          float side = k == 0 ? -1F : 1F;
          float bu = 2.6F + 0.8F * e, size = 16 * bu;
          float bx = cx + side * 70F * e - size / 2F, by = chestBottom - 9 * u - 10F - 62F * e - size / 2F;
          String choice = NameFx.bucketChoice(key);
          boolean rare = NameFx.rarity(key) > 0;
          if (rare) { // Funkeln um seltene Gewinne
            for (int q = 0; q < 8; q++) {
              double a = q * Math.PI / 4 + now / 500.0;
              float r = size * 0.75F + (float) Math.sin(now / 200.0 + q) * 3F;
              G.rect(s, bx + size / 2F + (float) Math.cos(a) * r - 1.5F, by + size / 2F + (float) Math.sin(a) * r - 1.5F, 3, 3,
                  G.alpha(0xFFFFF59D, e));
            }
          }
          Bucket.draw(s, bx, by, bu, choice, k, now);
          if (rise >= 1F) {
            String label = rare ? L.raw("fkreis.ui.fx." + key.substring(3)) : L.t("nametag.bucket");
            G.centered(s, label, bx + size / 2F, by + size + 4, rare ? 0xFFFFE08A : 0xFFFFFFFF, 0.9F, true);
            String rar = L.t("nametag.rar" + NameFx.rarity(key));
            G.centered(s, rar, bx + size / 2F, by + size + 15, rare ? 0xFFF2C94C : 0xFF8A90A0, 0.75F, false);
          }
        }
      }
      if (rise >= 1F && !this.soundWin) {
        this.soundWin = true;
        boolean anyRare = this.won != null && (NameFx.rarity(this.won[0]) > 0 || NameFx.rarity(this.won[1]) > 0);
        G.sound(anyRare ? "ui.toast.challenge_complete" : "entity.player.levelup", 1.3F);
      }
    }
    // Knopf: Oeffnen bzw. am Ende Super
    boolean ready = this.starterAt == 0 || this.starterFinished(now);
    if (ready) {
      float[] b = this.starterButton();
      boolean over = G.in(mx, my, b[0], b[1], b[2], b[3]);
      G.rect(s, b[0], b[1], b[2], b[3], over ? 0xFFFFE08A : 0xFFF2C94C);
      G.rect(s, b[0], b[1] + b[3] - 2, b[2], 2, 0xFF8A6A10);
      G.centered(s, L.t(this.starterAt == 0 ? "nametag.starter.open" : "nametag.starter.done"), b[0] + b[2] / 2F, b[1] + 6, 0xFF1A1400, 0.95F, false);
    }
  }

  /** Klicks, solange die Truhe angezeigt wird. Liefert true, wenn die Truhe den Klick bekommen hat. */
  private boolean clickStarter(float mx, float my) {
    if (!this.starterVisible()) {
      return false;
    }
    long now = System.currentTimeMillis();
    float[] b = this.starterButton();
    if (G.in(mx, my, b[0], b[1], b[2], b[3])) {
      if (this.starterAt == 0) {
        this.won = Loot.get().openStarter();
        if (this.won == null) {
          this.won = new String[] {"", ""};
        }
        this.starterAt = now;
        G.click();
      } else if (this.starterFinished(now)) {
        this.won = null;
        G.click();
      }
    }
    return true; // solange die Truhe offen ist, geht nichts dahinter
  }

  @Override
  protected boolean onClick(float mx, float my, boolean left) {
    if (this.clickStarter(mx, my)) {
      return true;
    }
    if (this.headerHit(mx, my)) {
      Screens.close();
      return true;
    }
    String cur = choice();
    float cx = this.x + this.w / 2F, top = this.y + 44 + 44 + 12;
    float sw = this.swatch(), gap = 4F, rowW = 8 * (sw + gap) - gap, x0 = cx - rowW / 2F;
    int slot = 0;
    for (int i = 0; i < NameFx.COLORS.length; i++) {
      if (!Loot.get().owns("col:" + i)) {
        continue;
      }
      float px = x0 + (slot % 8) * (sw + gap), py = top + (slot / 8) * (sw + gap);
      slot++;
      if (G.in(mx, my, px, py, sw, sw)) {
        String c = NameFx.solid(NameFx.COLORS[i]);
        set(c.equals(cur) ? "" : c);
        return true;
      }
    }
    top += colorRows() * (sw + gap) + 4 + 12;
    List<Integer> mine = this.owned();
    float tw = (this.w - 60F - 12F) / 3F, th = 20F, bottom = this.y + this.h - 36F;
    int rows = Math.max(1, (int) ((bottom - top) / (th + 4F)));
    for (int k = this.scroll * 3; k < mine.size() && k < (this.scroll + rows) * 3; k++) {
      float px = this.x + 30 + (k % 3) * (tw + 6), py = top + (k / 3 - this.scroll) * (th + 4);
      if (G.in(mx, my, px, py, tw, th)) {
        String c = NameFx.effect(mine.get(k));
        set(c.equals(cur) ? "" : c);
        return true;
      }
    }
    if (G.in(mx, my, cx - 90, this.y + this.h - 28, 180, 18)) {
      Screens.now(StickerShopActivity.effects());
      return true;
    }
    return true;
  }

  @Override
  protected boolean onScroll(float mx, float my, float delta) {
    this.scroll = Math.max(0, Math.min(this.maxScroll, this.scroll + (delta < 0 ? 1 : -1)));
    return true;
  }
}
