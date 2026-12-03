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

  @Override
  protected String settingsKey() {
    return "nameTag";
  }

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

  // ------------------------------------------------------------------ Fass-Raeder

  private static final float BW = 56F;      // Fass-Breite
  private static final float SP = 46F;      // Abstand der Eimer
  private static final float GRIP = 12F;    // Griffleiste neben dem Fass
  private static final float U = 2.5F;      // Pixelgroesse der Eimer (16 x 16)

  /** Drehstand beider Raeder in Eimer-Einheiten (0 = Farben, 1 = Effekte). */
  private final float[] pos = new float[2];
  private final int[] lastTick = new int[2];
  private int dragWheel = -1;
  private float dragLastY;
  /** Aufgenommener Eimer: -1 = keiner, 0 = Farbe, 1 = Effekt. */
  private int heldKind = -1;
  private String heldChoice = "";
  private long appliedAt;

  private List<Integer> colorIds() {
    List<Integer> out = new ArrayList<>();
    for (int i = 0; i < NameFx.COLORS.length; i++) {
      if (Loot.get().owns("col:" + i)) {
        out.add(i);
      }
    }
    return out;
  }

  private String choiceAt(int wheel, int idx) {
    return wheel == 0 ? NameFx.solid(NameFx.COLORS[this.colorIds().get(idx)]) : NameFx.effect(this.owned().get(idx));
  }

  private int count(int wheel) {
    return wheel == 0 ? this.colorIds().size() : this.owned().size();
  }

  private float panelW() {
    return Math.min(340F, this.w - 20F);
  }

  private float panelH() {
    return Math.min(300F, this.h - 16F);
  }

  private float panelX() {
    return this.x + (this.w - this.panelW()) / 2F;
  }

  private float panelY() {
    return this.y + (this.h - this.panelH()) / 2F;
  }

  private float[] nameBox() {
    float f = 8F;
    return new float[] {this.panelX() + f + 8, this.panelY() + f + 20, this.panelW() - 2 * f - 16, 38};
  }

  private float barrelX(int wheel) {
    float f = 8F, iw = this.panelW() - 2 * f;
    return this.panelX() + f + iw * (wheel == 0 ? 0.27F : 0.73F);
  }

  private float barrelTop() {
    return this.nameBox()[1] + 38 + 18;
  }

  private float barrelH() {
    return this.panelY() + this.panelH() - 8F - 30F - this.barrelTop();
  }

  private float winTop() {
    return this.barrelTop() + 14;
  }

  private float winH() {
    return this.barrelH() - 28;
  }

  /** Mitte eines Eimers im Fenster, Groesse 0..1 (waechst aus dem Schlitz heraus). */
  private float[] slot(int wheel, int i, int k) {
    int n = this.count(wheel);
    float d = i - this.pos[wheel];
    d -= n * (float) Math.floor((d + n / 2F) / n);
    d += k * n;
    float cy = this.winTop() + this.winH() / 2F + d * SP;
    float edge = this.winH() / 2F - Math.abs(d * SP);
    float f = Math.max(0F, Math.min(1F, edge / (SP * 0.45F)));
    return new float[] {this.barrelX(wheel), cy, f};
  }

  private float[] grip(int wheel, int side) {
    float bx = this.barrelX(wheel);
    return new float[] {side == 0 ? bx - BW / 2F - GRIP - 2 : bx + BW / 2F + 2, this.barrelTop(), GRIP, this.barrelH()};
  }

  private void drawBarrel(Stack s, int wheel, long now, float mx, float my) {
    float bx = this.barrelX(wheel) - BW / 2F, top = this.barrelTop(), bh = this.barrelH();
    // Holzdauben
    for (int k = 0; k < 4; k++) {
      float sx = bx + k * BW / 4F;
      G.rect(s, sx, top, BW / 4F, bh, k % 2 == 0 ? 0xFF8A5E2C : 0xFF7A5124);
      G.rect(s, sx, top, 1, bh, 0x40000000);
      G.rect(s, sx + 3, top, 2, bh, 0x14FFFFFF);
    }
    G.rect(s, bx, top, 3, bh, 0xFF2A1D0D);
    G.rect(s, bx + BW - 3, top, 3, bh, 0xFF2A1D0D);
    // Eisenbaender
    for (float by : new float[] {top + 4, top + bh - 10}) {
      G.rect(s, bx - 2, by, BW + 4, 6, 0xFF4A4A4F);
      G.rect(s, bx - 2, by, BW + 4, 1, 0xFF8A8A92);
    }
    // Fenster
    G.rect(s, bx + 3, this.winTop(), BW - 6, this.winH(), 0xFF14100A);
    // Griffleisten links und rechts, gleich lang wie das Fass; die Kerben laufen beim Drehen mit
    for (int side = 0; side < 2; side++) {
      float[] g = this.grip(wheel, side);
      boolean over = G.in(mx, my, g[0], g[1], g[2], g[3]) || this.dragWheel == wheel;
      G.rect(s, g[0], g[1], g[2], g[3], over ? 0xFF6E4A22 : 0xFF5A3D1C);
      G.rect(s, g[0], g[1], g[2], 2, 0xFF2A1D0D);
      G.rect(s, g[0], g[1] + g[3] - 2, g[2], 2, 0xFF2A1D0D);
      float off = ((this.pos[wheel] * SP) % 12F + 12F) % 12F;
      for (float yy = g[1] + 4 + off; yy < g[1] + g[3] - 6; yy += 12F) {
        G.rect(s, g[0] + 2, yy, g[2] - 4, 3, 0xFFC9A363);
        G.rect(s, g[0] + 2, yy + 3, g[2] - 4, 1, 0xFF2A1D0D);
      }
    }
    // Eimer (hinten nach vorne ist egal: sie liegen nie uebereinander)
    int n = this.count(wheel);
    String cur = choice();
    for (int i = 0; i < n; i++) {
      for (int k = -1; k <= 1; k++) {
        float[] sl = this.slot(wheel, i, k);
        if (sl[2] <= 0.05F) {
          continue;
        }
        String c = this.choiceAt(wheel, i);
        float u = U * sl[2], size = 16 * u;
        if (c.equals(cur)) {
          G.rect(s, sl[0] - size / 2F - 2, sl[1] - size / 2F - 2, size + 4, size + 4, 0x66F2C94C);
        }
        Bucket.draw(s, sl[0] - size / 2F, sl[1] - size / 2F, u, c, i, now);
        if (wheel == 1 && sl[2] > 0.9F && Math.abs(sl[1] - (this.winTop() + this.winH() / 2F)) < SP / 2F) {
          String label = L.raw("fkreis.ui.fx." + c.substring(2));
          G.centered(s, G.fit(label, BW + 20, 0.7F), sl[0], sl[1] + size / 2F + 1, 0xFFFFFFFF, 0.7F, true);
        }
      }
    }
    // Schlitze oben und unten, aus denen die Eimer kommen
    for (float sy : new float[] {this.winTop() - 8, this.winTop() + this.winH() - 2}) {
      G.rect(s, bx - 2, sy, BW + 4, 10, 0xFF3A3A40);
      G.rect(s, bx + 3, sy + 3, BW - 6, 4, 0xFF0A0805);
      G.rect(s, bx - 2, sy, BW + 4, 2, 0xFF8A8A92);
    }
    if (n == 0) {
      float cy = this.winTop() + this.winH() / 2F;
      int k = 0;
      for (String l : G.wrap(L.t("nametag.none"), BW - 4, 0.65F)) {
        G.centered(s, l, bx + BW / 2F, cy - 16 + k * 8, 0xFFB8A888, 0.65F, false);
        k++;
      }
    }
    // Ticken, wenn ein Eimer vorbeikommt
    int r = Math.round(this.pos[wheel]);
    if (r != this.lastTick[wheel]) {
      this.lastTick[wheel] = r;
      G.sound("block.note_block.hat", 2F);
    }
  }

  private void mcButton(Stack s, float x, float y, float w, float h, boolean over, int base) {
    int fill = over ? G.mix(base, 0xFF7D8CB9, 0.8F) : base;
    G.rect(s, x, y + 2, w, h, 0xFF222222);
    G.rect(s, x, y, w, h, fill);
    G.rect(s, x, y, w, 2, G.shade(fill, 1.45F));
    G.rect(s, x, y, 2, h, G.shade(fill, 1.45F));
    G.rect(s, x, y + h - 2, w, 2, G.shade(fill, 0.45F));
    G.rect(s, x + w - 2, y, 2, h, G.shade(fill, 0.45F));
  }

  private float[] shopBtn() {
    return new float[] {this.panelX() + this.panelW() / 2F + 4, this.panelY() + this.panelH() - 8F - 24F, this.panelW() / 2F - 20, 18};
  }

  private float[] clearBtn() {
    return new float[] {this.panelX() + 16, this.panelY() + this.panelH() - 8F - 24F, this.panelW() / 2F - 20, 18};
  }

  @Override
  protected void draw(Stack s, float mx, float my) {
    long now = System.currentTimeMillis();
    String cur = choice();
    G.rect(s, this.x, this.y, this.w, this.h, 0xF0151926);
    this.header(s, L.raw("fkreis.settings.nameTag.picker.name"), mx, my);
    float px = this.panelX(), py = this.panelY(), pw = this.panelW(), ph = this.panelH();
    de.ulgu.fkreis.core.data.WoodType wood = de.ulgu.fkreis.core.data.WoodType.parse(FkreisAddon.get().configuration().profile().wood().get());
    G.rect(s, px + 3, py + 4, pw, ph, 0x60000000);
    G.planks(s, px, py, pw, ph, wood.plank, 5);
    int edge = G.shade(wood.plank, 0.45F);
    G.outline(s, px, py, pw, ph, 1, edge);
    G.rect(s, px + 8 - 1, py + 8 - 1, pw - 14, ph - 14, edge);
    G.rect(s, px + 8, py + 8, pw - 16, ph - 16, 0xFF3A2C1A);
    float n = 3F;
    for (float[] p : new float[][] {{px + n, py + n}, {px + pw - n - 2, py + n}, {px + n, py + ph - n - 2}, {px + pw - n - 2, py + ph - n - 2}}) {
      G.rect(s, p[0], p[1], 2, 2, 0xFFB4B4B4);
      G.rect(s, p[0] + 1, p[1] + 1, 1, 1, 0xFF5A5A5A);
    }
    G.centered(s, L.raw("fkreis.settings.nameTag.picker.name"), px + pw / 2F, py + 12, 0xFFFFFFFF, 1.1F, true);

    // Name im Pixelrahmen
    float[] nb = this.nameBox();
    boolean target = this.heldKind >= 0 && G.in(mx, my, nb[0], nb[1] - 10, nb[2], nb[3] + 20);
    G.rect(s, nb[0] - 4, nb[1] - 4, nb[2] + 8, nb[3] + 8, 0xFF1A1208);
    G.rect(s, nb[0] - 2, nb[1] - 2, nb[2] + 4, nb[3] + 4, 0xFFC39A58);
    G.rect(s, nb[0], nb[1], nb[2], nb[3], 0xFF2A2F3D);
    for (float xx = nb[0]; xx < nb[0] + nb[2]; xx += 8) {
      for (float yy = nb[1]; yy < nb[1] + nb[3]; yy += 8) {
        if (((int) ((xx - nb[0]) / 8) + (int) ((yy - nb[1]) / 8)) % 2 == 0) {
          G.rect(s, xx, yy, 4, 4, 0xFF343A4E);
        }
      }
    }
    for (float[] c : new float[][] {{nb[0] - 4, nb[1] - 4}, {nb[0] + nb[2] - 4, nb[1] - 4}, {nb[0] - 4, nb[1] + nb[3] - 4}, {nb[0] + nb[2] - 4, nb[1] + nb[3] - 4}}) {
      G.rect(s, c[0], c[1], 8, 8, 0xFFD8D8DE);
      G.rect(s, c[0] + 4, c[1] + 4, 4, 4, 0xFF6A6A72);
    }
    if (target) {
      G.dashed(s, nb[0] - 4, nb[1] - 4, nb[2] + 8, nb[3] + 8, 0xFFFFFFFF);
    }
    float bump = Math.max(0F, 1F - (now - this.appliedAt) / 500F);
    paintNameCentered(s, name(), cur, nb[0] + nb[2] / 2F, nb[1] + 11 - bump * 4F, 2F, now);

    // Beschriftung + Fass-Raeder
    for (int wh = 0; wh < 2; wh++) {
      G.centered(s, L.t(wh == 0 ? "nametag.colors" : "nametag.effects"), this.barrelX(wh), this.barrelTop() - 10, 0xFFF0D9A0, 0.85F, true);
      if (this.dragWheel != wh) {
        float t = Math.round(this.pos[wh]);
        this.pos[wh] += (t - this.pos[wh]) * 0.22F;
      }
      this.drawBarrel(s, wh, now, mx, my);
    }
    // aufgenommener Eimer folgt der Maus
    if (this.heldKind >= 0) {
      Bucket.draw(s, mx - 20, my - 20, 2.5F, this.heldChoice, 0, now);
    }
    // Hinweis: nur beim allerersten Mal
    if (!Loot.get().barrelHint) {
      for (String l : G.wrap(L.t("nametag.dragHint"), pw - 30, 0.65F)) {
        G.centered(s, l, px + pw / 2F, this.barrelTop() + this.barrelH() + 2, 0xFFD7C79C, 0.65F, false);
        break;
      }
    }
    // unten: Keine Farbe + Shop
    float[] cb = this.clearBtn(), sb = this.shopBtn();
    this.mcButton(s, cb[0], cb[1], cb[2], cb[3], G.in(mx, my, cb[0], cb[1], cb[2], cb[3]), 0xFF777777);
    G.centered(s, L.t("nametag.clear"), cb[0] + cb[2] / 2F, cb[1] + 5, 0xFFFFFFFF, 0.8F, true);
    this.mcButton(s, sb[0], sb[1], sb[2], sb[3], G.in(mx, my, sb[0], sb[1], sb[2], sb[3]), 0xFF8A6A10);
    G.centered(s, L.t("nametag.shop"), sb[0] + sb[2] / 2F, sb[1] + 5, 0xFFFFF0B0, 0.8F, true);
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
    for (int wh = 0; wh < 2; wh++) {
      for (int side = 0; side < 2; side++) {
        float[] g = this.grip(wh, side);
        if (G.in(mx, my, g[0], g[1], g[2], g[3])) {
          this.dragWheel = wh;
          this.dragLastY = my;
          this.hint();
          return true;
        }
      }
      // Eimer aufnehmen
      int n = this.count(wh);
      for (int i = 0; i < n; i++) {
        for (int k = -1; k <= 1; k++) {
          float[] sl = this.slot(wh, i, k);
          float half = 16 * U * sl[2] / 2F;
          if (sl[2] > 0.6F && G.in(mx, my, sl[0] - half, sl[1] - half, half * 2, half * 2)) {
            this.heldKind = wh;
            this.heldChoice = this.choiceAt(wh, i);
            this.hint();
            G.sound("entity.item.pickup", 1.2F);
            return true;
          }
        }
      }
    }
    float[] cb = this.clearBtn(), sb = this.shopBtn();
    if (G.in(mx, my, cb[0], cb[1], cb[2], cb[3])) {
      set("");
      return true;
    }
    if (G.in(mx, my, sb[0], sb[1], sb[2], sb[3])) {
      Screens.now(StickerShopActivity.effects());
      return true;
    }
    return true;
  }

  private void hint() {
    if (!Loot.get().barrelHint) {
      Loot.get().barrelHint = true;
      Loot.get().save();
    }
  }

  @Override
  protected boolean onDrag(float mx, float my) {
    if (this.dragWheel >= 0) {
      this.pos[this.dragWheel] -= (my - this.dragLastY) / SP;
      this.dragLastY = my;
      return true;
    }
    return this.heldKind >= 0;
  }

  @Override
  protected boolean onRelease(float mx, float my) {
    boolean used = this.dragWheel >= 0 || this.heldKind >= 0;
    this.dragWheel = -1;
    if (this.heldKind >= 0) {
      float[] nb = this.nameBox();
      if (G.in(mx, my, nb[0] - 6, nb[1] - 16, nb[2] + 12, nb[3] + 32)) {
        set(this.heldChoice);
        this.appliedAt = System.currentTimeMillis();
        G.sound("entity.player.levelup", 1.6F);
      }
      this.heldKind = -1;
    }
    return used;
  }

  @Override
  protected boolean onScroll(float mx, float my, float delta) {
    int wh = mx < this.x + this.w / 2F ? 0 : 1;
    this.pos[wh] += delta < 0 ? 1 : -1;
    this.hint();
    return true;
  }
}
