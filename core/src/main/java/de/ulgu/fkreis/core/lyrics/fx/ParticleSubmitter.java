package de.ulgu.fkreis.core.lyrics.fx;

import java.util.List;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.render.state.world.CameraSnapshot;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.world.object.snapshot.AbstractWorldObjectSnapshot;
import net.labymod.api.client.world.object.submit.WorldObjectSubmitter;
import net.labymod.api.laby3d.render.queue.SubmissionCollector;
import net.labymod.api.laby3d.render.queue.submissions.IconSubmission.DisplayMode;
import net.labymod.api.laby3d.renderer.snapshot.Extras;
import org.jetbrains.annotations.NotNull;

/** Zeichnet die Partikel als kleine Bildchen, die immer zur Kamera schauen. */
final class ParticleSubmitter extends WorldObjectSubmitter<Particles.Anchor, ParticleSubmitter.Snapshot> {

  private static final Icon[] ICONS = new Icon[3];

  static final class Snapshot extends AbstractWorldObjectSnapshot {

    final List<Particles.P> list;
    final double camX;
    final double camY;
    final double camZ;
    final float yaw;
    final float pitch;

    Snapshot(double x, double y, double z, int light, List<Particles.P> list, CameraSnapshot cam) {
      super(x, y, z, light, Extras.empty());
      this.list = list;
      this.camX = cam.renderPosition().getX();
      this.camY = cam.renderPosition().getY();
      this.camZ = cam.renderPosition().getZ();
      this.yaw = cam.getYaw();
      this.pitch = cam.getPitch();
    }
  }

  @Override
  public @NotNull Snapshot createSnapshot(@NotNull Particles.Anchor object, double x, double y, double z,
      int lightCoords, @NotNull CameraSnapshot camera) {
    return new Snapshot(x, y, z, lightCoords, Particles.all(), camera);
  }

  @Override
  public void submit(@NotNull Stack stack, @NotNull SubmissionCollector out, @NotNull Snapshot s) {
    long now = System.currentTimeMillis();
    for (Particles.P p : s.list) {
      long age = now - p.born();
      float life = age / (float) p.life();
      if (life >= 1F) {
        continue;
      }
      float alpha = Math.min(1F, age / 250F) * Math.min(1F, (1F - life) * 3F);
      if (p.kind() == Particles.Kind.SPARK) {
        alpha *= 0.55F + 0.45F * (float) Math.abs(Math.sin(age / 90.0 + p.drift() * 10)); // funkeln
      }
      if (alpha <= 0.02F) {
        continue;
      }
      double sway = Math.sin(age / 350.0 + p.drift() * 6) * (p.kind() == Particles.Kind.SNOW ? 0.35 : 0.22);
      double rise = age / 1000.0 * p.rise();
      stack.push();
      stack.translate((float) (p.x() + sway - s.camX), (float) (p.y() + rise - s.camY), (float) (p.z() - s.camZ));
      stack.rotate(-s.yaw, 0, 1, 0);
      stack.rotate(s.pitch, 1, 0, 0);
      if (p.kind() == Particles.Kind.SNOW) {
        stack.rotate(age / 20F, 0, 0, 1);
      }
      float k = p.size() / 8F;
      stack.scale(-k, -k, k);
      out.submitIcon(stack, icon(p.kind()), DisplayMode.NORMAL, -4, -4, 8, 8, ((int) (alpha * 255) << 24) | p.rgb());
      stack.pop();
    }
  }

  private static Icon icon(Particles.Kind kind) {
    int i = kind.ordinal();
    if (ICONS[i] == null) {
      String name = switch (kind) {
        case NOTE -> "note";
        case SNOW -> "snow";
        case SPARK -> "spark";
      };
      ICONS[i] = Icon.texture(ResourceLocation.create("fkreis", "textures/lyrics/fx/" + name + ".png"));
    }
    return ICONS[i];
  }
}
