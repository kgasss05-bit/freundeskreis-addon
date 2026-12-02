package de.ulgu.fkreis.core.lyrics.fx;

import java.util.ArrayList;
import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.client.world.object.AbstractWorldObject;
import net.labymod.api.client.world.object.CullVolume;
import net.labymod.api.util.math.vector.DoubleVector3;
import org.jetbrains.annotations.NotNull;

/**
 * Schwebende Partikel (Noten, Schneeflocken, Goldfunken) fuer Disco und Cinematic.
 * Werden nur im Addon gezeichnet, nicht von Minecraft.
 */
public final class Particles {

  public enum Kind { NOTE, SNOW, SPARK }

  /** Ein Partikel. Position absolut in der Welt, steigt mit rise Bloecken pro Sekunde. */
  record P(Kind kind, double x, double y, double z, long born, long life, int rgb, float size, float rise, float drift) {
  }

  private static final Anchor ANCHOR = new Anchor();
  private static final int MAX = 400;
  private static volatile List<P> list = List.of();

  private Particles() {
  }

  public static void init() {
    Laby.references().worldObjectDispatcher().registerSubmitter(Anchor.class, new ParticleSubmitter());
    Laby.references().worldObjectRegistry().register("fkreis_lyrics_particles", ANCHOR);
  }

  public static void spawn(Kind kind, double x, double y, double z, int rgb, long lifeMs, float size, float rise) {
    List<P> next = new ArrayList<>(list);
    if (next.size() >= MAX) {
      next.remove(0);
    }
    next.add(new P(kind, x, y, z, System.currentTimeMillis(), lifeMs, rgb, size, rise, (float) (Math.random() - 0.5)));
    list = next;
    ANCHOR.moveTo(x, y, z);
  }

  /** Abgelaufene Partikel entfernen (jeden Tick). */
  public static void tick() {
    List<P> cur = list;
    if (cur.isEmpty()) {
      return;
    }
    long now = System.currentTimeMillis();
    List<P> next = new ArrayList<>(cur.size());
    for (P p : cur) {
      if (now - p.born() < p.life()) {
        next.add(p);
      }
    }
    list = next;
  }

  static List<P> all() {
    return list;
  }

  /** Unsichtbarer Anker in der Naehe der Partikel (fuer die Sichtbarkeitspruefung). */
  static final class Anchor extends AbstractWorldObject {

    Anchor() {
      super(new DoubleVector3(0, -1000, 0));
    }

    void moveTo(double x, double y, double z) {
      this.position.set(x, y, z);
    }

    @Override
    public @NotNull CullVolume cullVolume() {
      if (list.isEmpty()) {
        return CullVolume.invisible();
      }
      DoubleVector3 p = this.position;
      return CullVolume.box(p.getX() - 24, p.getY() - 12, p.getZ() - 24, p.getX() + 24, p.getY() + 24, p.getZ() + 24);
    }
  }
}
