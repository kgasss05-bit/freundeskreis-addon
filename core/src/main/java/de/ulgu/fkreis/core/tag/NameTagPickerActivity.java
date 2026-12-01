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
      if (!Loot.get().owned.contains("col:" + i)) {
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
    top += 2 * (sw + gap) + 4;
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
  }

  @Override
  protected boolean onClick(float mx, float my, boolean left) {
    if (this.headerHit(mx, my)) {
      Screens.close();
      return true;
    }
    String cur = choice();
    float cx = this.x + this.w / 2F, top = this.y + 44 + 44 + 12;
    float sw = this.swatch(), gap = 4F, rowW = 8 * (sw + gap) - gap, x0 = cx - rowW / 2F;
    int slot = 0;
    for (int i = 0; i < NameFx.COLORS.length; i++) {
      if (!Loot.get().owned.contains("col:" + i)) {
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
    top += 2 * (sw + gap) + 4 + 12;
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
