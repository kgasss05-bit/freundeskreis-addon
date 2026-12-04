package de.ulgu.fkreis.core.loot;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.data.WoodType;
import de.ulgu.fkreis.core.gfx.Backdrop;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.gfx.Grotto;
import de.ulgu.fkreis.core.tag.Bucket;
import de.ulgu.fkreis.core.tag.NameFx;
import de.ulgu.fkreis.core.ui.FkActivity;
import de.ulgu.fkreis.core.ui.Screens;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.render.matrix.Stack;

/**
 * Grotten-Shop: jeden Tag schweben sechs Dinge ueber Amethystdrusen (fuer alle Spieler dieselben): zwei Mob-Sticker
 * (der zweite mit etwas Glueck ein bunter Holo-Sticker), zwei Hintergrund-Hoelzer und zwei Farbeimer fuer den Name-Tag
 * (der zweite mit etwas Glueck ein Farbverlauf oder eine Animation). Bestimmt wird nur ueber das Datum, es wird nichts gespeichert.
 */
@AutoActivity
public class StickerShopActivity extends FkActivity {

  @Override
  protected String settingsKey() {
    return "shop";
  }

  private static final int[] GLOW = {0xFF7CFFB0, 0xFF7CC8FF, 0xFFD59AFF, 0xFFFFE27A};
  private static final int COUNT = 6;

  private final String[] offer = daily();
  private final float[] lift = new float[COUNT];
  private final long[] boughtAt = new long[COUNT];
  private int selected = -1;
  private long shakeUntil;
  private final Grotto grotto = new Grotto();

  public StickerShopActivity() {
    G.click();
  }

  /** Frueher gab es mehrere Hoehlen; heute ist alles in einer. Die Aufrufe bleiben, damit die Knoepfe in den Einstellungen weiter funktionieren. */
  public static StickerShopActivity woods() {
    StickerShopActivity a = new StickerShopActivity();
    a.grotto.skipOutside();
    return a;
  }

  public static StickerShopActivity effects() {
    return woods();
  }

  // ------------------------------------------------------------------ Tagesauswahl

  /** Die sechs Dinge des Tages als Kaufschluessel: mob:/holo:/wood:/col:/fx:. */
  public static String[] daily() {
    Random rnd = new Random(java.time.LocalDate.now().toEpochDay() * 0x9E3779B97F4A7C15L + 0x5E11L);
    String[] mobs = MobStickers.daily();
    String[] out = new String[COUNT];
    out[0] = MobStickers.PREFIX + mobs[0];
    out[1] = (rnd.nextFloat() < 0.15F ? MobStickers.HOLO : MobStickers.PREFIX) + mobs[1];
    List<String> woods = new ArrayList<>();
    for (String id : Backdrop.IDS) {
      if (Loot.price("wood:" + id) > 0) {
        woods.add("wood:" + id);
      }
    }
    java.util.Collections.shuffle(woods, rnd);
    out[2] = woods.get(0);
    out[3] = woods.get(1);
    String[] buckets = NameFx.dailyBuckets();
    out[4] = buckets[0];
    out[5] = buckets[3];
    return out;
  }

  /** 0 = normal, 1 = Holo/Verlauf, 2 = Animation (wie selten das Ding ist). */
  private static int rarity(String key) {
    if (key.startsWith(MobStickers.HOLO)) {
      return 2;
    }
    if (key.startsWith("col:") || key.startsWith("fx:")) {
      return NameFx.rarity(key);
    }
    if (key.startsWith(MobStickers.PREFIX)) {
      return Math.min(1, Math.max(0, MobStickers.tierOf(key.substring(MobStickers.PREFIX.length())) / 2));
    }
    return Loot.price(key) >= 25 ? 1 : 0;
  }

  private static int glow(String key) {
    int r = rarity(key);
    return GLOW[r == 0 ? 0 : r == 1 ? 2 : 3];
  }

  static String kind(String key) {
    return L.t(key.startsWith(MobStickers.HOLO) ? "loot.kind.holo" : key.startsWith(MobStickers.PREFIX) ? "loot.kind.sticker"
        : key.startsWith("wood:") ? "loot.kind.wood" : "loot.kind.bucket");
  }

  static String name(String key) {
    if (key.startsWith(MobStickers.HOLO)) {
      return MobStickers.name(key.substring(MobStickers.HOLO.length()));
    }
    if (key.startsWith(MobStickers.PREFIX)) {
      return MobStickers.name(key.substring(MobStickers.PREFIX.length()));
    }
    if (key.startsWith("wood:")) {
      try {
        return WoodType.valueOf(key.substring(5).toUpperCase()).display();
      } catch (IllegalArgumentException e) {
        return key.substring(5);
      }
    }
    return key.startsWith("col:") ? L.t("nametag.bucket") : L.raw("fkreis.ui.fx." + key.substring(3));
  }

  // ------------------------------------------------------------------ Platz und Zeichnen

  /** Mitte, Groesse und Bodenlinie eines Platzes: {cx, base, sw, sh}. */
  private float[] slot(int i) {
    float step = Math.min(104F, this.w * 0.84F / COUNT), sw = Math.max(34F, Math.min(52F, step - 18F)), sh = sw * 1.25F;
    float x0 = this.x + this.w / 2F - step * (COUNT - 1) / 2F;
    return new float[] {x0 + i * step, this.y + this.h - Grotto.FLOOR + 18, sw, sh};
  }

  private float[] buyButton(int i) {
    float[] s = this.slot(i);
    return new float[] {s[0] - 42, s[1] + 16, 84, 18};
  }

  private void drawItem(Stack s, String key, float x, float y, float w, float h, long now, int seed) {
    if (key.startsWith(MobStickers.HOLO)) {
      MobStickers.draw(s, key.substring(MobStickers.HOLO.length()) + "*", x, y, w, h, 0F, false);
    } else if (key.startsWith(MobStickers.PREFIX)) {
      MobStickers.draw(s, key.substring(MobStickers.PREFIX.length()), x, y, w, h, 0F, false);
    } else if (key.startsWith("wood:")) {
      float sz = Math.min(w, h) * 0.9F, ox = x + (w - sz) / 2F, oy = y + (h - sz) / 2F;
      G.rect(s, ox - 2, oy - 2, sz + 4, sz + 4, 0xFF1A1208);
      Backdrop.swatch(s, key.substring(5), ox, oy, sz, sz);
    } else {
      float u = Math.max(1F, w * 1.2F / 16F);
      Bucket.draw(s, x + w / 2F - 8 * u, y + h / 2F - 8 * u, u, NameFx.bucketChoice(key), seed, now);
    }
  }

  @Override
  protected void draw(Stack s, float mx, float my) {
    if (!this.grotto.drawOutside(s, this.x, this.y, this.w, this.h, mx, my, L.t("loot.shop"))) {
      this.header(s, L.t("loot.shop"), mx, my);
      return;
    }
    Grotto.drawInside(s, this.x, this.y, this.w, this.h);
    this.header(s, L.t("loot.shop"), mx, my);
    Loot.balance(s, this.x + this.w - 10, this.y + 38);
    long now = System.currentTimeMillis();
    for (int i = 0; i < COUNT; i++) {
      float[] p = this.slot(i);
      String key = this.offer[i];
      int glow = glow(key), price = Loot.price(key);
      boolean own = Loot.get().owns(key), sel = i == this.selected;
      boolean over = Math.abs(mx - p[0]) < p[2] / 2F + 10 && my > this.y + 44 && my < p[1] + 36;
      this.lift[i] = G.lerp(this.lift[i], sel ? 1F : over ? 0.4F : 0F, 0.2F);
      float pulse = 0.6F + 0.4F * (float) Math.sin(now / 500.0 + i * 1.3);
      float bob = (float) Math.sin(now / 620.0 + i * 1.57) * 5F;
      float sx = p[0] - p[2] / 2F + (sel && now < this.shakeUntil ? (float) Math.sin(now / 25.0) * 3F : 0F);
      float sy = Math.max(this.y + 50, p[1] - p[3] - Math.max(64F, (this.h - Grotto.FLOOR) * 0.30F)) - this.lift[i] * 14F + bob;
      Grotto.crackBeam(s, p[0], p[1], this.y + 34, glow, pulse, i);
      if (sel || over) {
        G.rect(s, sx - 4, sy - 4, p[2] + 8, p[3] + 8, G.alpha(glow, 0.22F + 0.12F * pulse));
      }
      this.drawItem(s, key, sx, sy, p[2], p[3], now, i);
      if (own) {
        G.rect(s, sx, sy, p[2], p[3], 0x88000000);
        G.rect(s, p[0] - 9, sy + p[3] / 2F - 10, 18, 18, 0xFF2E9A4B);
        G.centered(s, "✔", p[0], sy + p[3] / 2F - 6, 0xFFFFFFFF, 1.2F, false);
      }
      G.centered(s, G.fit(kind(key), 96F, 0.7F), p[0], sy - 22, 0xFFB8BCC8, 0.7F, true);
      G.centered(s, G.fit(name(key), 100F, 0.85F), p[0], sy - 12, 0xFFFFFFFF, 0.85F, true);
      if (own) {
        G.centered(s, L.t("loot.bought"), p[0], p[1] + 20, 0xFF7CFFB0, 0.95F, true);
      } else if (sel) {
        float[] b = this.buyButton(i);
        boolean ok = Loot.get().coins >= price, bo = G.in(mx, my, b[0], b[1], b[2], b[3]);
        G.rect(s, b[0], b[1], b[2], b[3], ok ? (bo ? 0xFFFFE08A : 0xFFF2C94C) : 0xFF5A5068);
        G.rect(s, b[0], b[1] + b[3] - 2, b[2], 2, ok ? 0xFF8A6A10 : 0xFF3A3246);
        G.centered(s, G.fit(ok ? L.t("loot.buy", price) : L.t("loot.poor"), b[2] - 6, 0.9F), b[0] + b[2] / 2F, b[1] + 5, ok ? 0xFF1A1400 : 0xFFC9C0D8, 0.9F, false);
      } else {
        String n = String.valueOf(price);
        float tw = G.width(n) * 1.1F + 16;
        G.rect(s, p[0] - tw / 2F - 4, p[1] + 17, tw + 8, 15, 0xA0000000);
        Loot.coin(s, p[0] - tw / 2F, p[1] + 19, 1.8F);
        G.text(s, n, p[0] - tw / 2F + 15, p[1] + 20, Loot.get().coins >= price ? 0xFFF2C94C : 0xFFE06060, 1.1F, true);
      }
      if (this.boughtAt[i] > 0 && now - this.boughtAt[i] < 900) {
        float e = (now - this.boughtAt[i]) / 900F;
        for (int k = 0; k < 14; k++) {
          double a = k / 14.0 * Math.PI * 2;
          G.rect(s, p[0] + (float) Math.cos(a) * 60 * e, sy + p[3] / 2F + (float) Math.sin(a) * 60 * e, 3, 3, G.alpha(glow, 1F - e));
        }
      }
    }
    LocalDateTime t = LocalDateTime.now();
    long sec = Math.max(0, Duration.between(t, t.toLocalDate().plusDays(1).atStartOfDay()).getSeconds());
    String left = sec >= 3600 ? (sec / 3600) + " " + L.t("loot.unitH") + " " + (sec % 3600 / 60) + " " + L.t("loot.unitM")
        : sec >= 60 ? (sec / 60) + " " + L.t("loot.unitM") + " " + (sec % 60) + " " + L.t("loot.unitS")
        : sec + " " + L.t("loot.unitS");
    G.centered(s, L.t("loot.next", left), this.x + this.w / 2F, this.y + this.h - 11, 0xFFC9BCE6, 0.8F, true);
    this.grotto.veil(s, this.x, this.y, this.w, this.h);
  }

  @Override
  protected boolean onClick(float mx, float my, boolean left) {
    if (this.headerHit(mx, my)) {
      Screens.close();
      return true;
    }
    if (!this.grotto.inside()) {
      this.grotto.click(mx, my, this.x, this.y, this.w, this.h);
      return true;
    }
    for (int i = 0; i < COUNT; i++) {
      float[] p = this.slot(i);
      String key = this.offer[i];
      boolean own = Loot.get().owns(key);
      float[] b = this.buyButton(i);
      if (i == this.selected && !own && G.in(mx, my, b[0], b[1], b[2], b[3])) {
        if (Loot.get().buy(key)) {
          this.boughtAt[i] = System.currentTimeMillis();
          G.sound("entity.player.levelup", Loot.price(key) >= 100 ? 0.9F : 1.5F);
          G.sound("block.amethyst_block.chime", 1F);
        } else {
          this.shakeUntil = System.currentTimeMillis() + 350;
          G.sound("block.note_block.bass", 0.7F);
        }
        return true;
      }
      if (Math.abs(mx - p[0]) < p[2] / 2F + 14 && my > this.y + 44 && my < p[1] + 10) {
        this.selected = i;
        G.sound("block.amethyst_block.hit", 1F + i * 0.12F);
        return true;
      }
    }
    this.selected = -1;
    return true;
  }

  @Override
  protected boolean onKey(Key key) {
    if (key == Key.ESCAPE) {
      Screens.close();
      return true;
    }
    return false;
  }
}
