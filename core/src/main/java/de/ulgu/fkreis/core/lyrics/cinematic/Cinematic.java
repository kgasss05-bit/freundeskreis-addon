package de.ulgu.fkreis.core.lyrics.cinematic;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.LyricsSettings;
import de.ulgu.fkreis.core.lyrics.Toasts;
import de.ulgu.fkreis.core.lyrics.config.Animation;
import de.ulgu.fkreis.core.lyrics.config.CinematicConfig;
import de.ulgu.fkreis.core.lyrics.fx.Particles;
import de.ulgu.fkreis.core.lyrics.lrc.LyricsEngine;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;
import de.ulgu.fkreis.core.lyrics.render.LineStyle;
import de.ulgu.fkreis.core.lyrics.render.LyricsView;
import de.ulgu.fkreis.core.lyrics.render.ScreenText;
import de.ulgu.fkreis.core.lyrics.render.Wrap;
import java.util.Random;
import net.labymod.api.Laby;
import net.labymod.api.client.Minecraft;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;
import net.labymod.api.client.options.MinecraftOptions;
import net.labymod.api.client.options.Perspective;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Priority;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.entity.player.FieldOfViewEvent;
import net.labymod.api.event.client.render.camera.CameraRotationEvent;
import net.labymod.api.event.client.render.overlay.IngameOverlayElementRenderEvent;
import net.labymod.api.event.client.render.overlay.IngameOverlayRenderEvent;
import net.labymod.api.util.color.GradientDirection;

/**
 * Cinematic-Ansicht: schwarze Balken oben und unten, 10 verschiedene Kamerafahrten um den Spieler
 * (auch Nahaufnahmen mit Zoom), Schnitte im Tempo des Songs, beim Refrain spektakulaerer.
 * Unten laufen die Lyrics wie Filmuntertitel, dazu Titelkarte, Noten und Goldschimmer.
 * An/aus mit einer Taste oder /cinematic bzw. /cinematic stop. HUD-Widgets, 3D-Text und Disco laufen weiter.
 */
public final class Cinematic {

  private static final long CUT_FADE = 450L;
  private static final long INTRO = 900L;
  private static final long OUTRO = 700L;
  private static final long TITLE_CARD = 4200L;
  private static final float BAR = 0.13F;
  private static final int SHOTS = 10;
  private static final int[] REFRAIN_SHOTS = {4, 8, 9, 6};

  private final Random random = new Random();
  private boolean active;
  private boolean stopping;
  private long startedAt;
  private long stopAt;
  private float baseYaw;
  private Perspective previousPerspective;

  // aktuelle Kameraeinstellung
  private int shot;
  private long shotStart;
  private long shotLength;
  private long nextParticleAt;

  public boolean isActive() {
    return this.active;
  }

  public void toggle() {
    if (this.active && !this.stopping) {
      this.stop();
      Toasts.show("Cinematic", L.t("lyrics.msg.cineStopping"));
    } else if (!this.active) {
      this.start();
    }
  }

  public void start() {
    Minecraft mc = Laby.labyAPI().minecraft();
    ClientPlayer player = mc.getClientPlayer();
    if (player == null || this.active) {
      return;
    }
    MinecraftOptions options = mc.options();
    this.previousPerspective = options.perspective();
    options.setPerspective(Perspective.THIRD_PERSON_BACK);
    this.baseYaw = player.getRotationYaw();
    this.startedAt = System.currentTimeMillis();
    this.shot = 0;
    this.shotStart = this.startedAt;
    this.shotLength = this.nextShotLength(false);
    this.stopping = false;
    this.active = true;
  }

  /** Sanft beenden: Balken fahren raus, dann ist alles wie vorher. */
  public void stop() {
    if (this.active && !this.stopping) {
      this.stopping = true;
      this.stopAt = System.currentTimeMillis();
    }
  }

  private void finish() {
    if (!this.active) {
      return;
    }
    this.active = false;
    this.stopping = false;
    Laby.labyAPI().minecraft().options().setPerspective(
        this.previousPerspective == null ? Perspective.FIRST_PERSON : this.previousPerspective);
  }

  public void tick() {
    if (!this.active) {
      return;
    }
    Minecraft mc = Laby.labyAPI().minecraft();
    ClientPlayer player = mc.getClientPlayer();
    if (!mc.isIngame() || player == null) {
      this.finish();
      return;
    }
    long now = System.currentTimeMillis();
    if (this.stopping && now - this.stopAt > OUTRO) {
      this.finish();
      return;
    }
    if (mc.options().perspective() != Perspective.THIRD_PERSON_BACK) {
      mc.options().setPerspective(Perspective.THIRD_PERSON_BACK); // F5 waehrend der Cinematic
    }

    // Partikel um den Spieler: Noten (bzw. Schnee) und beim Goldschimmer kleine Goldfunken
    LyricsSettings c = LyricsModule.get().configuration();
    CinematicConfig cfg = c.cinematic();
    LyricsEngine engine = LyricsModule.get().engine();
    boolean refrain = engine.isRefrain(engine.line(engine.lineIndex(engine.position())));
    if (now >= this.nextParticleAt) {
      this.nextParticleAt = now + (refrain ? 110 : 220) + this.random.nextInt(120);
      double px = player.position().getX();
      double py = player.position().getY();
      double pz = player.position().getZ();
      double angle = this.random.nextDouble() * Math.PI * 2;
      double r = 0.8 + this.random.nextDouble() * 2.2;
      if (cfg.notes().get()) {
        boolean snow = c.snowParticles().get();
        int rgb = this.random.nextBoolean() ? c.highlightColor().get().get() & 0xFFFFFF : c.textColor().get().get() & 0xFFFFFF;
        Particles.spawn(snow ? Particles.Kind.SNOW : Particles.Kind.NOTE,
            px + Math.cos(angle) * r, py + 0.3 + this.random.nextDouble() * 1.5, pz + Math.sin(angle) * r,
            snow ? 0xFFFFFF : rgb, 2800, 0.3F, snow ? -0.3F : 0.6F);
      }
      if (cfg.goldShimmer().get()) {
        double a2 = angle + 1.7;
        double r2 = 0.4 + this.random.nextDouble() * 1.0;
        Particles.spawn(Particles.Kind.SPARK, px + Math.cos(a2) * r2, py + this.random.nextDouble() * 2.0,
            pz + Math.sin(a2) * r2, this.random.nextBoolean() ? 0xFFD66B : 0xFFF2C0, 1400, 0.18F, 0.25F);
      }
    }
  }

  // ---------------- Kamera ----------------

  /** Laenge der naechsten Einstellung: schnelle Songs = schnellere Schnitte, Refrain noch schneller. */
  private long nextShotLength(boolean refrain) {
    LyricsEngine e = LyricsModule.get().engine();
    float tempo = e.tempo(e.position());
    long len = (long) (10_500 / (0.7F + tempo * 0.3F));
    if (refrain) {
      len = (long) (len * 0.65F);
    }
    return Math.max(3_500, Math.min(11_000, len));
  }

  private void advanceShot(long now) {
    if (now - this.shotStart < this.shotLength) {
      return;
    }
    LyricsEngine e = LyricsModule.get().engine();
    boolean refrain = e.isRefrain(e.line(e.lineIndex(e.position())));
    int next;
    if (refrain) {
      next = REFRAIN_SHOTS[this.random.nextInt(REFRAIN_SHOTS.length)];
    } else {
      next = (this.shot + 1 + this.random.nextInt(3)) % SHOTS;
    }
    if (next == this.shot) {
      next = (next + 1) % SHOTS;
    }
    this.shot = next;
    this.shotStart = now;
    this.shotLength = this.nextShotLength(refrain);
  }

  /** {yaw, pitch, Zoomfaktor} der aktuellen Einstellung. */
  private float[] camera(long now) {
    CinematicConfig cfg = LyricsModule.get().configuration().cinematic();
    LyricsEngine e = LyricsModule.get().engine();
    float m = (0.4F + cfg.cameraSpeed().get() * 0.22F) * (0.7F + e.tempo(e.position()) * 0.15F);
    float t = (now - this.shotStart) / 1000F;
    float p = Math.min(1F, t * 1000F / this.shotLength); // Fortschritt 0..1
    return switch (this.shot) {
      case 0 -> new float[]{160F + t * 16F * m, 12F, 1F};                                  // langsam um dich, von vorne
      case 1 -> new float[]{215F - t * 6F * m, -16F + t * 1.6F * m, 0.95F};                // von unten nach oben
      case 2 -> new float[]{60F + t * 9F * m, 58F - t * 2.5F * m, 1.05F};                  // Drohne von oben
      case 3 -> new float[]{90F + (float) Math.sin(t * 0.55F * m) * 28F, 5F, 0.9F};        // Profil, sanftes Schwenken
      case 4 -> new float[]{20F + t * 30F * m, 24F, 1F};                                   // grosse Runde
      case 5 -> new float[]{180F + (float) Math.sin(t * 0.3F) * 10F, 6F, lerp(0.62F, 0.42F, p)}; // Nahaufnahme Gesicht
      case 6 -> new float[]{140F + t * 4F * m, 18F, lerp(1.1F, 0.55F, ease(p))};           // ranzoomen
      case 7 -> new float[]{200F - t * 5F * m, 30F, lerp(0.45F, 1.1F, ease(p))};           // rauszoomen, Umgebung zeigen
      case 8 -> new float[]{100F + t * 38F * m, 10F, 0.6F};                                 // schnelle nahe Runde
      default -> new float[]{t * 22F * m, 78F, 0.9F};                                       // von oben, drehend
    };
  }

  @Subscribe
  public void onCameraRotation(CameraRotationEvent event) {
    if (!this.active) {
      return;
    }
    long now = System.currentTimeMillis();
    this.advanceShot(now);
    float[] cam = this.camera(now);
    event.setYaw(this.baseYaw + cam[0]);
    event.setPitch(Math.max(-60F, Math.min(85F, cam[1])));
  }

  @Subscribe
  public void onFieldOfView(FieldOfViewEvent event) {
    if (!this.active || !event.isUseFieldOfViewSetting()) {
      return;
    }
    float zoom = this.camera(System.currentTimeMillis())[2];
    event.setModifiedFieldOfView(event.getFov() * zoom);
  }

  // ---------------- Balken, Uebergaenge, Effekte und Lyrics ----------------

  /** Fadenkreuz, Herzen, Hunger usw. ausblenden. HUD-Widgets bleiben sichtbar. */
  @Subscribe
  public void onElement(IngameOverlayElementRenderEvent event) {
    if (!this.active) {
      return;
    }
    switch (event.elementType()) {
      case CROSSHAIR, ATTACK_INDICATOR, HOTBAR_ATTACK_INDICATOR, HEARTS, FOOD, ARMOR,
           OFFHAND_TEXTURE, OFFHAND_ITEM, ACTION_BAR -> event.setCancelled(true);
      default -> {
      }
    }
  }

  /** Laeuft frueh, damit die Balken ueber der Hotbar, aber unter den HUD-Widgets liegen. */
  @Subscribe(Priority.FIRST)
  public void onOverlay(IngameOverlayRenderEvent event) {
    if (!this.active || event.phase() != Phase.POST) {
      return;
    }
    Minecraft mc = Laby.labyAPI().minecraft();
    float width = mc.minecraftWindow().getScaledWidth();
    float height = mc.minecraftWindow().getScaledHeight();
    ScreenContext context = event.context();
    ScreenCanvas canvas = context.canvas();
    long now = System.currentTimeMillis();
    long elapsed = now - this.startedAt;
    LyricsSettings c = LyricsModule.get().configuration();
    CinematicConfig cfg = c.cinematic();

    float bars = Math.min(1F, elapsed / (float) INTRO);
    if (this.stopping) {
      bars = Math.min(bars, 1F - Math.min(1F, (now - this.stopAt) / (float) OUTRO));
    }
    bars = smooth(bars);
    float barHeight = height * BAR * bars;

    // Goldschimmer: warmes Licht von oben und unten, leicht pulsierend
    if (cfg.goldShimmer().get() && bars > 0.05F) {
      float pulse = 0.75F + 0.25F * (float) Math.sin(now / 900.0);
      int a = (int) (70 * pulse * bars);
      int warm = (a << 24) | 0xFFB838;
      canvas.submitRelativeGradientRect(GradientDirection.TOP_TO_BOTTOM, 0, barHeight, width, height * 0.35F, warm, 0x00FFB838);
      canvas.submitRelativeGradientRect(GradientDirection.BOTTOM_TO_TOP, 0, height * 0.65F - barHeight, width,
          height * 0.35F, warm, 0x00FFB838);
      canvas.submitRelativeRect(0, 0, width, height, ((int) (22 * bars) << 24) | 0xFFC060);
    }

    // Schwarzer Uebergang zwischen zwei Kameraeinstellungen
    long inShot = now - this.shotStart;
    float black = 0F;
    if (elapsed > INTRO && inShot < CUT_FADE) {
      black = 1F - inShot / (float) CUT_FADE;
    } else if (inShot > this.shotLength - CUT_FADE) {
      black = (inShot - (this.shotLength - CUT_FADE)) / (float) CUT_FADE;
    }
    if (black > 0.01F && !this.stopping) {
      canvas.submitRelativeRect(0, 0, width, height, ((int) (smooth(Math.min(1F, black)) * 255) << 24));
    }
    if (barHeight > 0.5F) {
      canvas.submitRelativeRect(0, 0, width, barHeight, 0xFF000000);
      canvas.submitRelativeRect(0, height - barHeight, width, barHeight, 0xFF000000);
    }
    if (bars < 0.6F) {
      return;
    }
    float textAlpha = Math.min(1F, (bars - 0.6F) / 0.4F);
    this.drawSubtitles(context, cfg, width, height, barHeight, textAlpha);
    if (cfg.introCard().get()) {
      this.drawTitleCard(context, width, height, now, textAlpha);
    }
  }

  /** Lyrics unten wie Filmuntertitel; zu lange Zeilen auf zwei Zeilen. */
  private void drawSubtitles(ScreenContext context, CinematicConfig cfg, float width, float height,
      float barHeight, float alpha) {
    LyricsView view = LyricsView.current();
    float centerY = height - barHeight / 2F;
    if (view.visualizer()) {
      LyricsEngine e = LyricsModule.get().engine();
      float h = barHeight * 0.45F;
      ScreenText.visualizer(context, width / 2F, centerY - h / 2F, Math.min(width * 0.25F, 120), h, alpha,
          e.tempo(e.position()));
      return;
    }
    if (view.now().isEmpty()) {
      return;
    }
    Animation anim = view.animate() ? LyricsModule.get().configuration().animation().get() : null;
    float size = cfg.textSize().get();
    float full = ScreenText.width(context, view.now(), false);
    int split = full * size > width * 0.9F ? Wrap.splitPoint(view.now(), 12) : -1;
    if (split < 0) {
      size = Math.min(size, width * 0.92F / Math.max(1F, full));
      size = Math.min(size, barHeight * 0.8F / 9F);
      ScreenText.drawCentered(context, view.now(), view.nowColors(), width / 2F, centerY - 4.5F * size, size,
          alpha, false, anim, view.nowSince());
      return;
    }
    String a = Wrap.first(view.now(), split);
    String b = Wrap.second(view.now(), split);
    float wMax = Math.max(ScreenText.width(context, a, false), ScreenText.width(context, b, false));
    size = Math.min(size, width * 0.92F / Math.max(1F, wMax));
    size = Math.min(size, barHeight * 0.85F / 19F);
    float top = centerY - (9F * size * 2 + 2) / 2F;
    ScreenText.drawCentered(context, a, Wrap.firstColors(view.nowColors(), split), width / 2F, top, size, alpha,
        false, anim, view.nowSince());
    ScreenText.drawCentered(context, b, Wrap.secondColors(view.nowColors(), split), width / 2F,
        top + 9F * size + 2, size, alpha, false, anim, Math.max(0, view.nowSince() - 120));
  }

  /** Titelkarte wie ein Filmvorspann: beim Start und bei jedem neuen Song. */
  private void drawTitleCard(ScreenContext context, float width, float height, long now, float alpha) {
    LyricsEngine engine = LyricsModule.get().engine();
    NowPlaying np = engine.nowPlaying();
    long shown = now - Math.max(this.startedAt + INTRO / 2, engine.songChangedAt());
    if (!np.hasTrack() || shown < 0 || shown > TITLE_CARD) {
      return;
    }
    float in = Math.min(1F, shown / 700F);
    float out = Math.min(1F, (TITLE_CARD - shown) / 900F);
    float a = in * out * alpha;
    if (a <= 0.02F) {
      return;
    }
    ScreenCanvas canvas = context.canvas();
    int gold = LineStyle.highlightRgb();
    float cy = height * 0.42F;
    float title = Math.min(3.2F, width * 0.8F / Math.max(1F, ScreenText.width(context, np.title(), false)));
    float lineW = width * 0.32F * smooth(in);
    canvas.submitRelativeRect(width / 2F - lineW / 2F, cy - 9F * title / 2F - 10, lineW, 1, ((int) (a * 200) << 24) | gold);
    canvas.submitRelativeRect(width / 2F - lineW / 2F, cy + 9F * title / 2F + 20, lineW, 1, ((int) (a * 200) << 24) | gold);
    ScreenText.drawCentered(context, np.title(), solid(np.title(), 0xFFFFFFFF), width / 2F,
        cy - 9F * title / 2F + (1F - in) * 6F, title, a, true, null, 0);
    if (!np.artist().isEmpty()) {
      String artist = np.artist().toUpperCase(java.util.Locale.ROOT);
      ScreenText.drawCentered(context, artist, solid(artist, 0xFF000000 | gold), width / 2F,
          cy + 9F * title / 2F + 6, 1.1F, a, false, null, 0);
    }
  }

  private static int[] solid(String text, int argb) {
    int[] out = new int[text.length()];
    java.util.Arrays.fill(out, argb);
    return out;
  }

  private static float lerp(float a, float b, float t) {
    return a + (b - a) * t;
  }

  private static float ease(float t) {
    return smooth(t);
  }

  private static float smooth(float t) {
    t = Math.max(0F, Math.min(1F, t));
    return t * t * (3F - 2F * t);
  }
}
