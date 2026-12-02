package de.ulgu.fkreis.core.tutorial;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.loot.Loot;
import de.ulgu.fkreis.core.ui.FkActivity;
import de.ulgu.fkreis.core.ui.Screens;
import java.util.List;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * Das Freundeskreis-Tutorial wie auf der Testseite: oben eine animierte Pixel-Szene, darunter erklaert
 * Priester Horst, unten Zurueck / Fortschritt / Weiter. Auf Seite 10, 20, 30, 40 und am Ende gibt es
 * beim ersten Durchgang je 2 Holy-Coins.
 */
@AutoActivity
public class TutorialActivity extends FkActivity {

  private static final int GOLD = 0xFFF2C94C;
  private static final ResourceLocation SKIN = ResourceLocation.create("fkreis", "textures/tutorial/horst.png");

  private static final Icon PLANKS = de.ulgu.fkreis.core.gfx.Grotto.block("dark_oak_planks");
  private static final Icon HOLY = G.tex("ui/holy_coin.png");
  private final Scenes scenes = new Scenes();
  private int errors;
  private final long openedAt = System.currentTimeMillis();
  private final boolean german = "de".equals(L.t("diary.locale"));
  private int page;
  private long pageAt = System.currentTimeMillis();
  private long rewardAt;
  private int rewardTotal;
  private float hoverPrev;
  private float hoverNext;

  public TutorialActivity() {
    G.click();
    de.ulgu.fkreis.core.FkreisAddon.log().info("Tutorial geoeffnet");
  }

  // ---------------------------------------------------------------- Aufteilung

  private float pw() {
    return Math.min(this.w - 16, 440);
  }

  private float px() {
    return this.x + (this.w - this.pw()) / 2F;
  }

  /** Szene: x, y, Breite, Hoehe (16:9). */
  private float[] stage() {
    float pw = this.pw();
    float sh = Math.min(pw * 9F / 16F, this.h - 16 - 30 - 128);
    sh = Math.max(60, sh);
    float sw = sh * 16F / 9F;
    float top = this.y + Math.max(8, (this.h - (sh + 30 + 128)) / 2F) + 16;
    return new float[] {this.px() + (pw - sw) / 2F, top, sw, sh};
  }

  private float[] navPrev() {
    float[] st = this.stage();
    return new float[] {this.px() + 8, st[1] + st[3] + 104, 64, 18};
  }

  private float[] navNext() {
    float[] st = this.stage();
    return new float[] {this.px() + this.pw() - 72, st[1] + st[3] + 104, 64, 18};
  }

  private float[] skipRect() {
    String s = L.t("tutorial.skip");
    float w = G.width(s) * 0.75F;
    float[] st = this.stage();
    return new float[] {this.px() + this.pw() - w - 6, st[1] - 13, w, 9};
  }

  // ---------------------------------------------------------------- Zeichnen

  @Override
  protected void draw(Stack s, float mx, float my) {
    try {
      this.drawSafe(s, mx, my);
    } catch (Throwable t) {
      // Nie den ganzen Bildschirm verlieren: Fehler einmal ins Log schreiben und weiterzeichnen
      if (this.errors++ == 0) {
        de.ulgu.fkreis.core.FkreisAddon.log().error("Tutorial: Fehler beim Zeichnen von Seite " + (this.page + 1), t);
      }
    }
  }

  private static void tile(Stack s, Icon tex, float x, float y, float w, float h, float size) {
    for (float yy = y; yy < y + h; yy += size) {
      for (float xx = x; xx < x + w; xx += size) {
        G.icon(s, tex, xx, yy, Math.min(size, x + w - xx) + 0.3F, Math.min(size, y + h - yy) + 0.3F);
      }
    }
  }

  private void drawSafe(Stack s, float mx, float my) {
    G.rect(s, this.x, this.y, this.w, this.h, 0xC0000000);
    float[] st = this.stage();
    float px = this.px(), pw = this.pw();
    float top = st[1] - 16, bottom = st[1] + st[3] + 128;
    // Rahmen aus echten Schwarzeichen-Brettern (wie die Holz-Hintergruende im Addon)
    G.rect(s, px - 2, top - 2, pw + 8, bottom - top + 8, 0x70000000);
    tile(s, PLANKS, px - 5, top - 5, pw + 10, bottom - top + 10, 24);
    G.rect(s, px - 5, top - 5, pw + 10, bottom - top + 10, 0x50000000);
    G.outline(s, px - 5, top - 5, pw + 10, bottom - top + 10, 1, 0xFF1A120A);

    // Kopfzeile: Titel, Holy-Coins aus dem Tutorial, Ueberspringen
    G.text(s, "Freundeskreis – Tutorial", px + 2, top + 3, GOLD, 0.85F, true);
    float[] sk = this.skipRect();
    boolean overSkip = G.in(mx, my, sk[0], sk[1] - 2, sk[2], sk[3] + 4);
    if (this.page < Pages.SCENE.length - 1) {
      G.text(s, L.t("tutorial.skip"), sk[0], sk[1], overSkip ? 0xFFFFFFFF : 0xFFD8CFC0, 0.75F, true);
      G.rect(s, sk[0], sk[1] + 7, sk[2], 1, overSkip ? 0xFFFFFFFF : 0xFFA09080);
    }
    if (!Loot.get().tutorialDone) {
      String c = Tutorial.earned() + " / 10";
      float cw = G.width(c) * 0.8F;
      float cx = sk[0] - cw - 24;
      G.icon(s, HOLY, cx - 12, top + 2, 10, 10);
      G.text(s, c, cx, top + 3, GOLD, 0.8F, true);
    }

    // Szene
    G.rect(s, st[0] - 2, st[1] - 2, st[2] + 4, st[3] + 4, 0xFF1A120A);
    G.rect(s, st[0], st[1], st[2], st[3], 0xFF000000);
    try {
      this.scenes.draw(Pages.SCENE[this.page], s, st[0], st[1], st[2] / Px.W, this.german,
          System.currentTimeMillis() - this.pageAt);
    } catch (Throwable t) {
      if (this.errors++ == 0) {
        de.ulgu.fkreis.core.FkreisAddon.log().error("Tutorial: Fehler in der Szene " + Pages.SCENE[this.page], t);
      }
    }
    String chap = L.t("tutorial.ch." + Pages.CHAPTER[this.page]);
    float chw = G.width(chap) * 0.75F + 8;
    G.rect(s, st[0] + 4, st[1] + 4, chw, 11, 0xA0000000);
    G.text(s, chap, st[0] + 8, st[1] + 6, GOLD, 0.75F, false);
    this.drawReward(s, st);

    // Text auf Papier (unsere Papier-Textur wie bei den Notizen), Horst daneben
    float ty = st[1] + st[3] + 6;
    G.icon(s, G.PAPER, px, ty - 3, pw, 98);
    G.rect(s, px + 6, ty, 28, 28, 0xFF6B4A2E);
    G.icon(s, G.sprite(SKIN, 8, 8, 8, 8, 64, 64), px + 8, ty + 2, 24, 24);
    G.icon(s, G.sprite(SKIN, 40, 8, 8, 8, 64, 64), px + 8, ty + 2, 24, 24);
    String key = "tutorial.p" + (this.page + 1);
    G.text(s, L.t(key + ".title"), px + 42, ty, 0xFF6B2A1A, 1.1F, false);
    float ly = ty + 13, maxW = pw - 50, sc = 0.78F;
    for (String para : L.t(key + ".text").split("\n")) {
      boolean tip = para.startsWith("> ");
      boolean bullet = para.startsWith("• ");
      String txt = tip ? para.substring(2) : para;
      float indent = bullet ? 6 : tip ? 5 : 0;
      List<String> lines = G.wrap(bullet ? txt.substring(2) : txt, maxW - indent, sc);
      if (tip) {
        G.rect(s, px + 42, ly - 1, 2, lines.size() * 8.5F + 1, 0xFFB8902E);
        G.rect(s, px + 44, ly - 1, maxW - 2, lines.size() * 8.5F + 1, 0x30B8902E);
      }
      for (int i = 0; i < lines.size(); i++) {
        if (bullet && i == 0) {
          G.text(s, "•", px + 42, ly, 0xFF8A5A2B, sc, false);
        }
        G.text(s, lines.get(i), px + 42 + indent, ly, tip ? 0xFF5A4410 : 0xFF3A2A1A, sc, false);
        ly += 8.5F;
      }
      ly += 2;
    }

    // Navigation
    float[] pv = this.navPrev(), nx = this.navNext();
    boolean first = this.page == 0, last = this.page == Pages.SCENE.length - 1;
    this.hoverPrev = G.lerp(this.hoverPrev, !first && G.in(mx, my, pv[0], pv[1], pv[2], pv[3]) ? 1F : 0F, 0.3F);
    this.hoverNext = G.lerp(this.hoverNext, G.in(mx, my, nx[0], nx[1], nx[2], nx[3]) ? 1F : 0F, 0.3F);
    G.rect(s, pv[0], pv[1], pv[2], pv[3], first ? 0x603A2A1A : G.mix(0xFF4A3420, 0xFF6B4A2E, this.hoverPrev));
    G.rect(s, pv[0], pv[1] + pv[3] - 2, pv[2], 2, 0xFF1A120A);
    G.centered(s, L.t("tutorial.prev"), pv[0] + pv[2] / 2F, pv[1] + 5, first ? 0x60EEF0F6 : 0xFFEEF0F6, 0.9F, true);
    G.rect(s, nx[0], nx[1], nx[2], nx[3], G.mix(GOLD, 0xFFFFE08A, this.hoverNext));
    G.rect(s, nx[0], nx[1] + nx[3] - 2, nx[2], 2, 0xFF8A6A10);
    G.centered(s, L.t(last ? "tutorial.done" : "tutorial.next"), nx[0] + nx[2] / 2F, nx[1] + 5, 0xFF1A1400, 0.9F, false);
    float bx = pv[0] + pv[2] + 10, bw = nx[0] - 10 - bx, by = pv[1] + 3;
    G.rect(s, bx, by, bw, 4, 0xFF1A120A);
    G.rect(s, bx, by, bw * (this.page + 1) / Pages.SCENE.length, 4, GOLD);
    for (int i = 0; i < Pages.REWARD.length; i++) {
      float mxk = bx + bw * (Pages.REWARD[i] + 1) / Pages.SCENE.length;
      boolean got = (Loot.get().tutorialPaid & (1 << i)) != 0;
      G.icon(s, HOLY, mxk - 4, by - 2, 8, 8);
      if (!got) {
        G.rect(s, mxk - 4, by - 2, 8, 8, 0x90000000);
      }
    }
    G.centered(s, L.t("tutorial.page", this.page + 1, Pages.SCENE.length), bx + bw / 2F, by + 8, 0xFFD8CFC0, 0.75F, true);
  }

  /** "+2" mittig auf der Szene, wenn gerade Holy-Coins kamen. */
  private void drawReward(Stack s, float[] st) {
    long since = System.currentTimeMillis() - this.rewardAt;
    if (this.rewardAt == 0 || since > 2600) {
      return;
    }
    float k = since < 300 ? G.easeBack(since / 300F) : 1F;
    float a = since > 2100 ? 1F - (since - 2100) / 500F : 1F;
    float cx = st[0] + st[2] / 2F, cy = st[1] + st[3] / 2F - (since > 2100 ? (since - 2100) / 25F : 0);
    G.push(s);
    G.translate(s, cx, cy);
    G.scale(s, Math.max(0.01F, k));
    G.rect(s, -62, -24, 124, 48, G.alpha(0xD0000000, a));
    G.outline(s, -62, -24, 124, 48, 1, G.alpha(GOLD, a));
    G.centered(s, "+2", 0, -19, G.alpha(GOLD, a), 2.6F, true);
    G.centered(s, L.t("tutorial.reward", this.rewardTotal), 0, 10, G.alpha(0xFFFFFFFF, a), 0.85F, false);
    G.pop(s);
  }

  // ---------------------------------------------------------------- Bedienung

  private void go(int to) {
    to = Math.max(0, Math.min(Pages.SCENE.length - 1, to));
    if (to == this.page) {
      return;
    }
    this.page = to;
    this.pageAt = System.currentTimeMillis();
    G.click();
    int total = Tutorial.reward(this.page);
    if (total > 0) {
      this.rewardTotal = total;
      this.rewardAt = System.currentTimeMillis();
      G.sound("entity.player.levelup", 1.4F);
    }
  }

  private void close() {
    // Nur als "erledigt" merken, wenn das Tutorial wirklich zu sehen war
    if (this.errors == 0 && System.currentTimeMillis() - this.openedAt > 1500) {
      Tutorial.markDone();
    }
    de.ulgu.fkreis.core.FkreisAddon.log().info("Tutorial geschlossen auf Seite " + (this.page + 1) + (this.errors > 0 ? " (mit Fehlern)" : ""));
    Screens.close();
  }

  @Override
  protected boolean onClick(float mx, float my, boolean left) {
    float[] pv = this.navPrev(), nx = this.navNext(), sk = this.skipRect();
    if (G.in(mx, my, nx[0], nx[1], nx[2], nx[3])) {
      if (this.page == Pages.SCENE.length - 1) {
        this.close();
      } else {
        this.go(this.page + 1);
      }
      return true;
    }
    if (this.page > 0 && G.in(mx, my, pv[0], pv[1], pv[2], pv[3])) {
      this.go(this.page - 1);
      return true;
    }
    if (this.page < Pages.SCENE.length - 1 && G.in(mx, my, sk[0], sk[1] - 2, sk[2], sk[3] + 4)) {
      this.close();
      return true;
    }
    return true;
  }

  @Override
  protected boolean onKey(Key key) {
    if (key == Key.ESCAPE) {
      this.close();
      return true;
    }
    if (key == Key.ARROW_RIGHT || key == Key.ENTER) {
      if (this.page == Pages.SCENE.length - 1) {
        this.close();
      } else {
        this.go(this.page + 1);
      }
      return true;
    }
    if (key == Key.ARROW_LEFT) {
      this.go(this.page - 1);
      return true;
    }
    return false;
  }
}
