package de.ulgu.fkreis.core.lyrics;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.lyrics.lrc.LyricsEngine;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;
import de.ulgu.fkreis.core.lyrics.render.LyricsView;
import de.ulgu.fkreis.core.ui.FkActivity;
import de.ulgu.fkreis.core.ui.Screens;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.render.matrix.Stack;

/**
 * /fk &gt; Lyrics: was gerade laeuft, der grosse An/Aus-Knopf und vier Kacheln
 * (Lyrics-Widget, Statistik-Widget, 3D-Text, Cinematic starten). Alles Feine steht in den Einstellungen.
 */
@AutoActivity
public class LyricsActivity extends FkActivity {

  private static final int GOLD = 0xFFF2C94C;
  private static final int NOTE = 0xFFB58CFF;
  private static final float PH = 232;
  private final float[] hover = new float[5];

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
    return Math.min(340, this.w - 20);
  }

  private float px() {
    return this.x + (this.w - this.pw()) / 2F;
  }

  private float py() {
    return this.y + Math.max(8, (this.h - PH) / 2F);
  }

  /** 0 = grosser Knopf, 1..4 = Kacheln. */
  private float[] rect(int i) {
    float px = this.px(), py = this.py(), pw = this.pw();
    if (i == 0) {
      return new float[] {px + 12, py + 76, pw - 24, 26};
    }
    float tw = (pw - 24 - 3 * 6) / 4F;
    return new float[] {px + 12 + (i - 1) * (tw + 6), py + 110, tw, 40};
  }

  @Override
  protected void draw(Stack s, float mx, float my) {
    float open = G.easeOut(this.age() / 0.25F);
    G.rect(s, this.x, this.y, this.w, this.h, G.alpha(0xB0000000, open));
    float px = this.px(), py = this.py(), pw = this.pw();
    G.rect(s, px + 3, py + 4, pw, PH, 0x60000000);
    G.rect(s, px, py, pw, PH, 0xF01C1F28);
    G.outline(s, px, py, pw, PH, 1, 0xFF3A4152);
    G.rect(s, px, py, pw, 2, GOLD);
    G.centered(s, "Lyrics", px + pw / 2F, py + 9, GOLD, 1.3F, true);

    boolean on = this.m().active();
    NowPlaying np = this.m().engine().nowPlaying();

    // ---- Jetzt laeuft: drehende Schallplatte, Titel, Kuenstler, Fortschritt
    float dx = px + 30, dy = py + 46;
    G.push(s);
    G.rotate(s, np.playing() && on ? (System.currentTimeMillis() % 3600) / 10F : 0, dx, dy);
    G.rect(s, dx - 14, dy - 14, 28, 28, 0xFF111111);
    G.rect(s, dx - 11, dy - 11, 22, 22, 0xFF1E1E1E);
    G.rect(s, dx - 4, dy - 4, 8, 8, NOTE);
    G.rect(s, dx - 1, dy - 1, 2, 2, 0xFF111111);
    G.rect(s, dx - 12, dy - 1, 6, 1, 0xFF3A3A3A);
    G.pop(s);
    float tx = px + 54, tw = pw - 66;
    G.text(s, L.t("lyrics.now"), tx, py + 30, 0xFF9AA1B4, 0.8F, false);
    if (!on) {
      G.text(s, G.fit(L.t("lyrics.offNote"), tw, 1F), tx, py + 41, 0xFFDFE4EE, 1F, false);
    } else if (!np.hasTrack()) {
      String p = this.m().media().problem();
      G.text(s, G.fit(p != null ? p : L.t("lyrics.nothing"), tw, 1F), tx, py + 41, 0xFFDFE4EE, 1F, false);
    } else {
      G.text(s, G.fit(np.title(), tw, 1.05F), tx, py + 39, 0xFFFFFFFF, 1.05F, true);
      G.text(s, G.fit(np.artist() + "  ·  " + this.status(), tw, 0.8F), tx, py + 51, 0xFFCFD3DE, 0.8F, false);
      G.rect(s, tx, py + 62, tw, 3, 0xFF2C3140);
      if (np.durationMs() > 0) {
        float k = Math.min(1F, np.currentPosition() / (float) np.durationMs());
        G.rect(s, tx, py + 62, tw * k, 3, NOTE);
      }
    }

    // ---- grosser An/Aus-Knopf
    float[] b = this.rect(0);
    this.hover[0] = G.lerp(this.hover[0], G.in(mx, my, b[0], b[1], b[2], b[3]) ? 1F : 0F, 0.3F);
    int base = on ? 0xFF3F5D2B : 0xFF5A2B2B;
    G.rect(s, b[0], b[1], b[2], b[3], G.mix(base, G.shade(base, 1.3F), this.hover[0]));
    G.rect(s, b[0], b[1] + b[3] - 2, b[2], 2, 0x80000000);
    G.centered(s, L.t(on ? "lyrics.bigOn" : "lyrics.bigOff"), b[0] + b[2] / 2F, b[1] + 8, on ? 0xFFB6F08A : 0xFFFF9A9A, 1.25F, true);

    // ---- vier Kacheln
    String[] names = {L.t("lyrics.tileHud"), L.t("lyrics.tileStats"), L.t("lyrics.tile3d"), L.t("lyrics.tileCine")};
    boolean[] state = {this.c().hudOn().get(), this.c().statsOn().get(), this.c().world3d().enabled().get(), false};
    for (int i = 1; i <= 4; i++) {
      float[] r = this.rect(i);
      boolean over = G.in(mx, my, r[0], r[1], r[2], r[3]);
      this.hover[i] = G.lerp(this.hover[i], over && on ? 1F : 0F, 0.3F);
      float lift = -1.5F * this.hover[i];
      int alpha = on ? 0xFF : 0x70;
      G.rect(s, r[0], r[1] + lift, r[2], r[3], G.mix(0xFF242836, 0xFF343A4E, this.hover[i]));
      G.rect(s, r[0], r[1] + lift, r[2], 2, i == 4 ? GOLD : (state[i - 1] ? NOTE : 0xFF4A5064));
      G.centered(s, G.fit(names[i - 1], r[2] - 4, 0.8F), r[0] + r[2] / 2F, r[1] + 10 + lift, (alpha << 24) | 0xEEF0F6, 0.8F, false);
      String v = i == 4 ? "▶ " + L.t("lyrics.start") : L.t(state[i - 1] ? "lyrics.stateOn" : "lyrics.stateOff");
      int col = i == 4 ? GOLD : state[i - 1] ? 0xFFB6F08A : 0xFF9AA1B4;
      G.centered(s, v, r[0] + r[2] / 2F, r[1] + 24 + lift, (alpha << 24) | (col & 0xFFFFFF), 0.9F, true);
    }

    // ---- kleine Vorschau: die aktuelle Zeile
    float vy = py + 158;
    G.rect(s, px + 12, vy, pw - 24, 34, 0xFF11131A);
    G.outline(s, px + 12, vy, pw - 24, 34, 1, 0xFF2C3140);
    G.text(s, L.t("lyrics.preview"), px + 16, vy + 3, 0xFF6C7486, 0.7F, false);
    LyricsView view = on ? LyricsView.current() : LyricsView.EMPTY;
    boolean empty = view.now().isEmpty();
    String line = empty ? (view.next().isEmpty() ? L.t("lyrics.previewEmpty") : view.next()) : view.now();
    G.centered(s, G.fit(line, pw - 40, 1F), px + pw / 2F, vy + 16, empty ? 0xFF9AA1B4 : 0xFFFFFFFF, 1F, true);

    // ---- Hinweis auf die Einstellungen
    float hy = vy + 40;
    for (String l : G.wrap(L.t("lyrics.hint"), pw - 24, 0.75F)) {
      G.centered(s, l, px + pw / 2F, hy, 0xFF8A90A0, 0.75F, false);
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
      G.sound(now ? "block.note_block.pling" : "block.note_block.bass", now ? 1.4F : 0.8F);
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
        // Menue zu, Cinematic an – ganz ohne Befehl
        Screens.close();
        if (!this.m().cinematic().isActive()) {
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
