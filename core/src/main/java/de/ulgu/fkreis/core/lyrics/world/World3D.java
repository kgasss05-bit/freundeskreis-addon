package de.ulgu.fkreis.core.lyrics.world;

import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.config.Animation;
import de.ulgu.fkreis.core.lyrics.config.Placement;
import de.ulgu.fkreis.core.lyrics.config.World3DConfig;
import de.ulgu.fkreis.core.lyrics.lrc.LyricLine;
import de.ulgu.fkreis.core.lyrics.lrc.LyricsEngine;
import de.ulgu.fkreis.core.lyrics.render.LineStyle;
import de.ulgu.fkreis.core.lyrics.render.Wrap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.labymod.api.Laby;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.util.math.vector.DoubleVector3;

/**
 * 3D-Text in der Welt. Platzierungen: vor dir, flach am Boden, Wort fuer Wort, verteilt, ueber dem Kopf und im Kreis.
 * Lange Zeilen werden auf zwei Zeilen verteilt.
 * tick() laeuft im Spieltakt (Position, verteilte Woerter), pieces() wird pro Bild aufgerufen.
 */
public final class World3D {

  /** Ein fertiges Stueck Text fuer ein Bild. Position relativ zur Kamera (Bloecke). */
  record Piece(
      String text, int[] colors, double x, double y, double z,
      float size, float alpha, boolean flat, float yaw, Animation animation, long since
  ) {
  }

  /** Ein frei in der Welt schwebendes Wort (Platzierung VERTEILT). */
  private record Floating(LyricLine line, int word, String text, double x, double y, double z, long born) {
  }

  private static final String ID = "fkreis_lyrics_stage";
  private static final long FLOAT_LIFE = 4500L;
  private static final Random RANDOM = new Random();

  private static Stage stage;
  private static volatile boolean active;
  private static volatile float smoothYaw = Float.NaN;
  private static volatile List<Floating> floating = List.of();
  private static long lastSpawnKey = Long.MIN_VALUE;

  private World3D() {
  }

  public static void init() {
    stage = new Stage();
    Laby.references().worldObjectDispatcher().registerSubmitter(Stage.class, new StageSubmitter());
    Laby.references().worldObjectRegistry().register(ID, stage);
  }

  static boolean active() {
    return active;
  }

  public static void tick() {
    LyricsModule addon = LyricsModule.get();
    World3DConfig cfg = addon.configuration().world3d();
    ClientPlayer player = Laby.labyAPI().minecraft().getClientPlayer();
    if (player == null || !cfg.enabled().get() || !addon.shouldShow()
        || addon.engine().status() != LyricsEngine.Status.READY) {
      active = false;
      floating = List.of();
      smoothYaw = Float.NaN;
      return;
    }

    double px = player.position().getX();
    double py = player.position().getY();
    double pz = player.position().getZ();
    double eyeY = py + player.getEyeHeight();
    float yaw = player.getRotationYaw();
    boolean first = Float.isNaN(smoothYaw) || !active;
    smoothYaw = first ? yaw : smoothYaw + wrap(yaw - smoothYaw) * 0.18F;

    Placement placement = cfg.placement().get();
    float dist = cfg.distance().get();
    double rad = Math.toRadians(smoothYaw);
    double dx = -Math.sin(rad);
    double dz = Math.cos(rad);

    double tx;
    double ty;
    double tz;
    switch (placement) {
      case FLACH_AM_BODEN -> {
        tx = px + dx * dist;
        ty = py + 0.03;
        tz = pz + dz * dist;
      }
      case VERTEILT, IM_KREIS -> {
        tx = px;
        ty = eyeY;
        tz = pz;
      }
      case UEBER_DEM_KOPF -> {
        tx = px;
        ty = eyeY + 0.75 + cfg.size().get() * 0.12;
        tz = pz;
      }
      default -> {
        tx = px + dx * dist;
        ty = eyeY - 0.15;
        tz = pz + dz * dist;
      }
    }
    // Hoehe aus den Einstellungen (in Bloecken), auf dem Boden nie unter den Boden
    double lift = cfg.height().get();
    ty += placement == Placement.FLACH_AM_BODEN ? Math.max(0, lift) : lift;
    DoubleVector3 cur = stage.position();
    double jump = Math.abs(cur.getX() - tx) + Math.abs(cur.getY() - ty) + Math.abs(cur.getZ() - tz);
    boolean snap = first || jump > 16;
    double f = switch (placement) {
      case VERTEILT, IM_KREIS -> 1.0;
      case UEBER_DEM_KOPF -> 0.7;
      default -> 0.3;
    };
    stage.moveTo(
        snap ? tx : cur.getX() + (tx - cur.getX()) * f,
        snap ? ty : cur.getY() + (ty - cur.getY()) * f,
        snap ? tz : cur.getZ() + (tz - cur.getZ()) * f,
        snap
    );
    active = true;

    if (placement == Placement.VERTEILT) {
      tickFloating(addon.engine(), px, eyeY + cfg.height().get(), pz, yaw, dist);
    } else {
      floating = List.of();
    }
  }

  private static void tickFloating(LyricsEngine engine, double px, double eyeY, double pz, float yaw, float dist) {
    long now = System.currentTimeMillis();
    List<Floating> list = new ArrayList<>();
    for (Floating fl : floating) {
      if (now - fl.born < FLOAT_LIFE) {
        list.add(fl);
      }
    }
    long pos = engine.position();
    int index = engine.lineIndex(pos);
    LyricLine line = engine.line(index);
    if (line != null && !line.words.isEmpty()) {
      int word = line.wordAt(pos);
      if (word >= 0 && word < line.words.size()) {
        long key = line.start * 64 + word;
        if (key != lastSpawnKey) {
          lastSpawnKey = key;
          double angle = Math.toRadians(yaw + (RANDOM.nextDouble() * 140 - 70));
          double d = dist * (0.65 + RANDOM.nextDouble() * 0.6);
          list.add(new Floating(line, word, Glyphs3D.sanitize(line.words.get(word).text()),
              px - Math.sin(angle) * d,
              eyeY - 0.6 + RANDOM.nextDouble() * 1.8,
              pz + Math.cos(angle) * d,
              now));
        }
      }
    }
    floating = List.copyOf(list);
  }

  /**
   * Alle Textstuecke fuer dieses Bild.
   *
   * @param ax,ay,az Anker relativ zur Kamera
   * @param cam      absolute Kameraposition (fuer frei schwebende Woerter)
   */
  static List<Piece> pieces(double ax, double ay, double az, DoubleVector3 cam) {
    if (!active) {
      return List.of();
    }
    LyricsModule addon = LyricsModule.get();
    World3DConfig cfg = addon.configuration().world3d();
    LyricsEngine engine = addon.engine();
    Animation anim = addon.configuration().animation().get();
    float size = cfg.size().get();
    long pos = engine.position();
    int index = engine.lineIndex(pos);
    LyricLine line = engine.line(index);
    LyricLine next = engine.nextLine(index);
    List<Piece> out = new ArrayList<>();
    float yaw = smoothYaw;
    double lineHeight = Glyphs3D.HEIGHT * StageSubmitter.UNIT * size;

    switch (cfg.placement().get()) {
      case VOR_DIR, UEBER_DEM_KOPF -> {
        if (line != null && !line.text.isEmpty()) {
          addWrapped(out, Glyphs3D.sanitize(line.text), LineStyle.colors(line, pos, true), ax, ay, az, 0, 0,
              size, 1F, false, yaw, anim, Math.max(0, pos - line.start), lineHeight);
        }
        if (next != null && cfg.placement().get() == Placement.VOR_DIR) {
          int lines = Wrap.splitPoint(line == null ? "" : line.text, MAX_CHARS) >= 0 ? 2 : 1;
          String nt = Glyphs3D.sanitize(next.text);
          int sp = Wrap.splitPoint(nt, MAX_CHARS + 8);
          out.add(new Piece(Wrap.first(nt, sp) + (sp >= 0 ? " …" : ""), LineStyle.colors(next, pos, false),
              ax, ay - lineHeight * (0.55 + lines * 0.6), az, size * 0.62F, 0.55F, false, yaw, null, 0));
        }
      }
      case FLACH_AM_BODEN -> {
        double rad = Math.toRadians(yaw);
        double fx = -Math.sin(rad);
        double fz = Math.cos(rad);
        if (line != null && !line.text.isEmpty()) {
          // zweite Zeile liegt naeher am Spieler (= weiter "unten" beim Lesen)
          addWrapped(out, Glyphs3D.sanitize(line.text), LineStyle.colors(line, pos, true), ax, ay, az, -fx, -fz,
              size, 1F, true, yaw, anim, Math.max(0, pos - line.start), lineHeight);
        }
        if (next != null) {
          double off = lineHeight * 2.2;
          String nt = Glyphs3D.sanitize(next.text);
          int sp = Wrap.splitPoint(nt, MAX_CHARS + 8);
          out.add(new Piece(Wrap.first(nt, sp) + (sp >= 0 ? " …" : ""), LineStyle.colors(next, pos, false),
              ax + fx * off, ay, az + fz * off, size * 0.7F, 0.55F, true, yaw, null, 0));
        }
      }
      case WORT_FUER_WORT -> {
        if (line != null && !line.text.isEmpty()) {
          String text = Glyphs3D.sanitize(line.text);
          int[] colors = LineStyle.colors(line, pos, true);
          int current = line.wordAt(pos);
          // Noch nicht gesungene Woerter unsichtbar, die Zeile bleibt trotzdem an ihrem Platz
          for (int w = Math.max(0, current + 1); w < line.words.size(); w++) {
            LyricLine.Word word = line.words.get(w);
            for (int c = word.charStart(); c < word.charStart() + word.text().length() && c < colors.length; c++) {
              colors[c] = 0;
            }
          }
          addWrapped(out, text, colors, ax, ay, az, 0, 0, size, 1F, false, yaw, null, 0, lineHeight);
        }
      }
      case IM_KREIS -> {
        if (line != null && !line.words.isEmpty()) {
          int[] colors = LineStyle.colors(line, pos, true);
          int n = line.words.size();
          float spin = (System.currentTimeMillis() % 36000L) / 100F; // eine Runde in 36 s
          float since = Math.max(0, pos - line.start);
          float dist = cfg.distance().get();
          for (int w = 0; w < n; w++) {
            LyricLine.Word word = line.words.get(w);
            double angle = Math.toRadians(yaw + spin + w * 360.0 / Math.max(n, 5));
            int[] wc = java.util.Arrays.copyOfRange(colors, word.charStart(),
                Math.min(colors.length, word.charStart() + word.text().length()));
            out.add(new Piece(Glyphs3D.sanitize(word.text()), wc,
                ax - Math.sin(angle) * dist, ay - 0.2 + Math.sin(since / 600.0 + w) * 0.15, az + Math.cos(angle) * dist,
                size, 1F, false, yaw, anim, (long) Math.max(0, since - w * 60)));
          }
        }
      }
      case VERTEILT -> {
        long now = System.currentTimeMillis();
        for (Floating fl : floating) {
          long age = now - fl.born;
          float alpha = Math.min(1F, age / 220F) * Math.min(1F, (FLOAT_LIFE - age) / 900F);
          if (alpha <= 0.02F) {
            continue;
          }
          boolean live = fl.line == line && line.wordAt(pos) == fl.word;
          int[] all = LineStyle.colors(fl.line, live ? pos : fl.line.words.get(fl.word).start(), live);
          int start = fl.line.words.get(fl.word).charStart();
          int[] colors = new int[fl.text.length()];
          for (int i = 0; i < colors.length; i++) {
            int c = all[Math.min(all.length - 1, start + i)];
            colors[i] = live ? c : (0xFF000000 | (c & 0xFFFFFF));
          }
          double rise = age / 1000.0 * 0.12;
          out.add(new Piece(fl.text, colors, fl.x - cam.getX(), fl.y + rise - cam.getY(), fl.z - cam.getZ(),
              size, alpha, false, 0, Animation.AUFPOPPEN, age));
        }
      }
      default -> {
      }
    }
    return out;
  }

  /** Max. Zeichen pro Zeile im 3D-Text, laengere Zeilen werden auf zwei Zeilen verteilt. */
  private static final int MAX_CHARS = 26;

  /**
   * Fuegt eine Zeile hinzu, bei Bedarf auf zwei Zeilen verteilt. Ohne (dx, dz) liegt die zweite Zeile darunter,
   * mit (dx, dz) in diese Richtung versetzt (flach am Boden).
   */
  private static void addWrapped(List<Piece> out, String text, int[] colors, double x, double y, double z,
      double dx, double dz, float size, float alpha, boolean flat, float yaw, Animation anim, long since,
      double lineHeight) {
    int split = Wrap.splitPoint(text, MAX_CHARS);
    if (split < 0) {
      out.add(new Piece(text, colors, x, y, z, size, alpha, flat, yaw, anim, since));
      return;
    }
    double gap = lineHeight * 1.15;
    double ox = dx * gap / 2;
    double oz = dz * gap / 2;
    double oy = flat ? 0 : gap / 2;
    out.add(new Piece(Wrap.first(text, split), Wrap.firstColors(colors, split),
        x - ox, y + oy, z - oz, size, alpha, flat, yaw, anim, since));
    out.add(new Piece(Wrap.second(text, split), Wrap.secondColors(colors, split),
        x + ox, y - oy, z + oz, size, alpha, flat, yaw, anim, Math.max(0, since - 120)));
  }

  private static float wrap(float deg) {
    deg %= 360F;
    if (deg >= 180F) {
      deg -= 360F;
    }
    if (deg < -180F) {
      deg += 360F;
    }
    return deg;
  }
}
