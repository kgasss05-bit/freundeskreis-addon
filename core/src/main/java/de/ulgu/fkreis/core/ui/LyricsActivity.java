package de.ulgu.fkreis.core.lyrics;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.data.WoodType;
import de.ulgu.fkreis.core.loot.Loot;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.lyrics.lrc.LyricsEngine;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;
import de.ulgu.fkreis.core.lyrics.render.LyricsView;
import de.ulgu.fkreis.core.ui.FkActivity;
import de.ulgu.fkreis.core.ui.Screens;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * /fk &gt; Lyrics: was gerade laeuft, der grosse An/Aus-Knopf und vier Kacheln
 * (Lyrics-Widget, Statistik-Widget, 3D-Text, Cinematic starten). Alles Feine steht in den Einstellungen.
 */
@AutoActivity
public class LyricsActivity extends FkActivity {

  private static final int INK = 0xFF404040;
  private static final int INK_MID = 0xFF666666;
  private static final int PAPER = 0xFFC6C6C6;
  private static final float PH = 258;
  private static final float FRAME = 8;
  private static Icon disc;
  private final float[] hover = new float[6];

  @Override
  protected String settingsKey() {
    return "lyrics";
  }

  public LyricsActivity() {
    G.click();
  }

  private LyricsModule m() {
    return LyricsModule.get();
  }

  private LyricsSettings c() {
    return this.m().configuration();
  }

  private float pw() {
    return Math.min(380, this.w - 20);
  }

  private float px() {
    return this.x + (this.w - this.pw()) / 2F;
  }

  private float py() {
    return this.y + Math.max(8, (this.h - PH) / 2F);
  }

  /** 0 = grosser Knopf, 1..4 = Kacheln. */
  private float[] rect(int i) {
    float ix = this.px() + FRAME + 8, iw = this.pw() - 2 * FRAME - 16, py = this.py() + FRAME;
    if (i == 0) {
      return new float[] {ix, py + 74, iw, 22};
    }
    float tw = (iw - 3 * 5) / 4F;
    return new float[] {ix + (i - 1) * (tw + 5), py + 102, tw, 40};
  }

  /** Knopf wie im Spiel: schwarzer Rand, helle Oberkante, dunkle Unterkante. */
  private void mcButton(Stack s, float x, float y, float w, float h, float hov, float lift, int base) {
    int fill = G.mix(base, G.shade(base, 1.25F), hov);
    y += lift;
    G.rect(s, x, y, w, h, 0xFF000000);
    G.rect(s, x + 1, y + 1, w - 2, h - 2, fill);
    G.rect(s, x + 1, y + 1, w - 2, 2, G.shade(fill, 1.5F));
    G.rect(s, x + 1, y + 1, 2, h - 2, G.shade(fill, 1.5F));
    G.rect(s, x + 1, y + h - 3, w - 2, 2, G.shade(fill, 0.55F));
    G.rect(s, x + w - 3, y + 1, 2, h - 2, G.shade(fill, 0.55F));
    if (hov > 0.5F) {
      G.outline(s, x - 1, y - 1, w + 2, h + 2, 1, 0xFFFFFFFF);
    }
  }

  /** Feld wie ein Inventar-Slot: dunkel eingedrueckt. */
  private void slot(Stack s, float x, float y, float w, float h, int fill) {
    G.rect(s, x, y, w, h, 0xFFFFFFFF);
    G.rect(s, x, y, w - 1, h - 1, 0xFF373737);
    G.rect(s, x + 1, y + 1, w - 2, h - 2, fill);
  }

  private static Icon item(String name) {
    return Icon.texture(ResourceLocation.create("minecraft", "textures/item/" + name + ".png"));
  }

  private static Icon[] icons;

  private WoodType wood() {
    return WoodType.parse(this.c().wood().get());
  }

  @Override
  protected void draw(Stack s, float mx, float my) {
    float open = G.easeOut(this.age() / 0.25F);
    G.rect(s, this.x, this.y, this.w, this.h, G.alpha(0xB0000000, open));
    float px = this.px(), py = this.py(), pw = this.pw();
    WoodType wood = this.wood();
    // Holzrahmen + Pergament wie die Profilkarte
    G.rect(s, px + 3, py + 4, pw, PH, 0x60000000);
    G.planks(s, px, py, pw, PH, wood.plank, 11);
    int edge = G.shade(wood.plank, 0.45F);
    G.outline(s, px, py, pw, PH, 1, edge);
    G.rect(s, px + 1, py + 1, pw - 2, 1, G.shade(wood.plank, 1.2F));
    float ix = px + FRAME, iy = py + FRAME, iw = pw - 2 * FRAME, ih = PH - 2 * FRAME;
    G.rect(s, ix - 1, iy - 1, iw + 2, ih + 2, edge);
    G.rect(s, ix, iy, iw, ih, PAPER);
    G.rect(s, ix, iy, iw, 2, 0xFFFFFFFF);
    G.rect(s, ix, iy, 2, ih, 0xFFFFFFFF);
    G.rect(s, ix, iy + ih - 2, iw, 2, 0xFF555555);
    G.rect(s, ix + iw - 2, iy, 2, ih, 0xFF555555);
    float n = FRAME / 2F - 1;
    for (float[] p : new float[][] {{px + n, py + n}, {px + pw - n - 2, py + n}, {px + n, py + PH - n - 2}, {px + pw - n - 2, py + PH - n - 2}}) {
      G.rect(s, p[0], p[1], 2, 2, 0xFFB4B4B4);
      G.rect(s, p[0] + 1, p[1] + 1, 1, 1, 0xFF5A5A5A);
    }
    G.centered(s, "Lyrics", px + pw / 2F, iy + 8, INK, 1.2F, false);

    boolean on = this.m().active();
    boolean cine = this.m().cinematic().isActive();
    NowPlaying np = this.m().engine().nowPlaying();

    // ---- Jetzt laeuft: Minecraft-Schallplatte (dreht sich), Titel, Kuenstler, Fortschritt
    float ry = iy + 38;
    this.slot(s, ix + 8, ry, iw - 16, 32, 0xFF8B8B8B);
    if (disc == null) {
      disc = Icon.texture(ResourceLocation.create("minecraft", "textures/item/music_disc_13.png"));
    }
    float dx = ix + 26, dy = ry + 16;
    this.slot(s, dx - 14, dy - 14, 28, 28, 0xFF5A5A5A);
    G.push(s);
    G.rotate(s, np.playing() && on ? (System.currentTimeMillis() % 3600) / 10F : 0, dx, dy);
    G.icon(s, disc, dx - 11, dy - 11, 22, 22);
    G.pop(s);
    float tx = ix + 46, tw = iw - 62;
    G.text(s, L.t("lyrics.now"), tx, ry + 3, INK_MID, 0.75F, false);
    if (!on) {
      G.text(s, G.fit(L.t("lyrics.offNote"), tw, 0.95F), tx, ry + 13, INK, 0.95F, false);
    } else if (!np.hasTrack()) {
      String p = this.m().media().problem();
      G.text(s, G.fit(p != null ? p : L.t("lyrics.nothing"), tw, 0.95F), tx, ry + 13, INK, 0.95F, false);
    } else {
      G.text(s, G.fit(np.title(), tw, 1F), tx, ry + 11, INK, 1F, false);
      G.text(s, G.fit(np.artist() + "  ·  " + this.status(), tw, 0.75F), tx, ry + 21, INK_MID, 0.75F, false);
      G.rect(s, tx, ry + 28, tw, 2, 0xFF373737);
      if (np.durationMs() > 0) {
        float k = Math.min(1F, np.currentPosition() / (float) np.durationMs());
        G.rect(s, tx, ry + 28, tw * k, 2, 0xFF55FF55);
      }
    }

    // ---- grosser An/Aus-Knopf
    float[] b = this.rect(0);
    this.hover[0] = G.lerp(this.hover[0], G.in(mx, my, b[0], b[1], b[2], b[3]) ? 1F : 0F, 0.3F);
    this.mcButton(s, b[0], b[1], b[2], b[3], this.hover[0], 0, on ? 0xFF4C7A32 : 0xFF7A3A3A);
    G.centered(s, L.t(on ? "lyrics.bigOn" : "lyrics.bigOff"), b[0] + b[2] / 2F, b[1] + 7, on ? 0xFFB6F08A : 0xFFFFB0B0, 1.15F, true);

    // ---- vier Kacheln (Cinematic: laeuft es, steht dort "Stopp")
    String[] names = {L.t("lyrics.tileHud"), L.t("lyrics.tileStats"), L.t("lyrics.tile3d"), L.t("lyrics.tileCine")};
    boolean[] state = {this.c().hudOn().get(), this.c().statsOn().get(), this.c().world3d().enabled().get(), cine};
    for (int i = 1; i <= 4; i++) {
      float[] r = this.rect(i);
      boolean over = G.in(mx, my, r[0], r[1], r[2], r[3]);
      this.hover[i] = G.lerp(this.hover[i], over && on ? 1F : 0F, 0.3F);
      int base = i == 4 && cine ? 0xFF8A3A3A : 0xFF777777;
      this.mcButton(s, r[0], r[1], r[2], r[3], this.hover[i], -1.5F * this.hover[i], base);
      int alpha = on ? 0xFF : 0x80;
      float lift = -1.5F * this.hover[i];
      if (icons == null) {
        icons = new Icon[] {item("writable_book"), item("clock_00"), item("oak_sign"), item("spyglass")};
      }
      G.icon(s, icons[i - 1], r[0] + r[2] / 2F - 8, r[1] + 4 + lift, 16, 16);
      G.centered(s, G.fit(names[i - 1], r[2] - 4, 0.7F), r[0] + r[2] / 2F, r[1] + 22 + lift, (alpha << 24) | 0xFFFFFF, 0.7F, true);
      String v = i == 4 ? L.t(cine ? "lyrics.stop" : "lyrics.start") : L.t(state[i - 1] ? "lyrics.stateOn" : "lyrics.stateOff");
      int col = i == 4 ? (cine ? 0xFFFFD0D0 : 0xFFFFE08A) : state[i - 1] ? 0xFFB6F08A : 0xFFCCCCCC;
      G.centered(s, v, r[0] + r[2] / 2F, r[1] + 31 + lift, (alpha << 24) | (col & 0xFFFFFF), 0.8F, true);
    }

    // ---- drei Vorschauen: Widget, Statistik, 3D-Text
    float vy = iy + 150, vh = 58, gap = 5;
    float vw = (iw - 16 - 2 * gap) / 3F;
    LyricsView view = on ? LyricsView.current() : LyricsView.EMPTY;
    boolean empty = view.now().isEmpty();
    String line = empty ? (view.next().isEmpty() ? L.t("lyrics.previewEmpty") : view.next()) : view.now();
    String[] titles = {L.t("lyrics.pvWidget"), L.t("lyrics.pvStats"), L.t("lyrics.pv3d")};
    for (int k = 0; k < 3; k++) {
      float vx = ix + 8 + k * (vw + gap);
      this.slot(s, vx, vy, vw, vh, 0xFF1E1E1E);
      G.text(s, titles[k], vx + 4, vy + 3, 0xFFAAAAAA, 0.65F, false);
      float cy = vy + 28;
      if (k == 0) {
        if (on && state[0]) {
          G.rect(s, vx + 4, cy - 8, vw - 8, 18, 0x90000000);
          G.centered(s, G.fit(line, vw - 12, 0.7F), vx + vw / 2F, cy - 3, 0xFFFFFFFF, 0.7F, true);
        } else {
          G.centered(s, L.t("lyrics.stateOff"), vx + vw / 2F, cy - 3, 0xFF999999, 0.75F, false);
        }
      } else if (k == 1) {
        if (on && state[1]) {
          G.rect(s, vx + 4, cy - 14, vw - 8, 34, 0x90000000);
          String t1 = np.hasTrack() ? np.title() : "-";
          G.text(s, G.fit(t1, vw - 14, 0.65F), vx + 7, cy - 10, 0xFFB58CFF, 0.65F, true);
          G.text(s, G.fit(np.hasTrack() ? np.artist() : "-", vw - 14, 0.65F), vx + 7, cy, 0xFF7EE8A2, 0.65F, true);
          G.text(s, G.fit(this.status(), vw - 14, 0.65F), vx + 7, cy + 10, 0xFFFFE27A, 0.65F, true);
        } else {
          G.centered(s, L.t("lyrics.stateOff"), vx + vw / 2F, cy - 3, 0xFF999999, 0.75F, false);
        }
      } else {
        if (on && state[2]) {
          String t3 = G.fit(line, vw - 14, 0.9F);
          float cx = vx + vw / 2F;
          for (int d = 6; d >= 1; d--) {
            G.centered(s, t3, cx + d * 0.7F, cy - 5 + d * 0.7F, G.mix(0xFF3A2A6A, 0xFF150E2A, d / 6F), 0.9F, false);
          }
          G.centered(s, t3, cx, cy - 5, 0xFFFFFFFF, 0.9F, false);
        } else {
          G.centered(s, L.t("lyrics.stateOff"), vx + vw / 2F, cy - 3, 0xFF999999, 0.75F, false);
        }
      }
    }

    // ---- Hinweis auf die Einstellungen
    float hy = vy + vh + 6;
    for (String l : G.wrap(L.t("lyrics.hint"), iw - 24, 0.7F)) {
      G.centered(s, l, px + pw / 2F, hy, INK_MID, 0.7F, false);
      hy += 9;
    }
  }

  private String status() {
    LyricsEngine.Status st = this.m().engine().status();
    return L.t("lyrics.status." + st.name().toLowerCase());
  }

  @Override
  protected boolean onClick(float mx, float my, boolean left) {
    float[] b = this.rect(0);
    if (G.in(mx, my, b[0], b[1], b[2], b[3])) {
      boolean now = !this.c().enabled().get();
      this.c().enabled().set(now);
      if (now) {
        G.sound("block.note_block.pling", 1.4F);
      } else {
        G.sound("block.note_block.bass", 0.5F);
        G.sound("block.note_block.basedrum", 0.7F);
      }
      return true;
    }
    if (this.m().active()) {
      for (int i = 1; i <= 4; i++) {
        float[] r = this.rect(i);
        if (G.in(mx, my, r[0], r[1], r[2], r[3])) {
          G.click();
          this.tile(i);
          return true;
        }
      }
    }
    if (!G.in(mx, my, this.px(), this.py(), this.pw(), PH)) {
      Screens.close();
    }
    return true;
  }

  private void tile(int i) {
    switch (i) {
      case 1 -> {
        boolean v = !this.c().hudOn().get();
        this.c().hudOn().set(v);
        if (v && !LyricsModule.LYRICS_WIDGET.isEnabled()) {
          Toasts.show("Lyrics", L.t("lyrics.placeHint"));
        }
      }
      case 2 -> {
        boolean v = !this.c().statsOn().get();
        this.c().statsOn().set(v);
        if (v && !LyricsModule.STATS_WIDGET.isEnabled()) {
          Toasts.show("Lyrics", L.t("lyrics.placeHint"));
        }
      }
      case 3 -> this.c().world3d().enabled().set(!this.c().world3d().enabled().get());
      default -> {
        if (this.m().cinematic().isActive()) {
          this.m().cinematic().stop();
        } else {
          Screens.close();
          this.m().cinematic().start();
        }
      }
    }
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
