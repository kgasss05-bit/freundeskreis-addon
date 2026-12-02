package de.ulgu.fkreis.core.lyrics.world;

import de.ulgu.fkreis.core.lyrics.config.TextStyle;

import de.ulgu.fkreis.core.lyrics.LyricsModule;
import java.util.List;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.render.state.world.CameraSnapshot;
import net.labymod.api.client.world.object.snapshot.AbstractWorldObjectSnapshot;
import net.labymod.api.client.world.object.submit.WorldObjectSubmitter;
import net.labymod.api.laby3d.render.queue.SubmissionCollector;
import net.labymod.api.laby3d.renderer.snapshot.Extras;
import org.jetbrains.annotations.NotNull;

/** Zeichnet den 3D-Text: pro Stueck ausrichten (zur Kamera oder flach) und die Pixel-Schrift setzen. */
final class StageSubmitter extends WorldObjectSubmitter<Stage, StageSubmitter.Snapshot> {

  /** Ein Glyph-Pixel in Bloecken bei Groesse 1. */
  static final float UNIT = 0.02F;

  static final class Snapshot extends AbstractWorldObjectSnapshot {

    final List<World3D.Piece> pieces;
    final float cameraYaw;
    final float cameraPitch;
    final float depth;

    Snapshot(double x, double y, double z, int light, List<World3D.Piece> pieces,
        float cameraYaw, float cameraPitch, float depth) {
      super(x, y, z, light, Extras.empty());
      this.pieces = pieces;
      this.cameraYaw = cameraYaw;
      this.cameraPitch = cameraPitch;
      this.depth = depth;
    }
  }

  @Override
  public @NotNull Snapshot createSnapshot(@NotNull Stage object, double x, double y, double z,
      int lightCoords, @NotNull CameraSnapshot camera) {
    List<World3D.Piece> pieces = World3D.pieces(x, y, z, camera.renderPosition());
    float depth = LyricsModule.get().configuration().world3d().thickness().get() * 0.6F;
    return new Snapshot(x, y, z, lightCoords, pieces, camera.getYaw(), camera.getPitch(), depth);
  }

  @Override
  public void submit(@NotNull Stack stack, @NotNull SubmissionCollector out, @NotNull Snapshot s) {
    Glyphs3D.outlined = LyricsModule.get().configuration().world3d().style().get() == TextStyle.MIT_UMRISS;
    for (World3D.Piece p : s.pieces) {
      if (p.text().isEmpty()) {
        continue;
      }
      float animScale = 1F;
      float animAlpha = 1F;
      float animY = 0F;
      if (p.animation() != null) {
        animScale = p.animation().scale(p.since());
        animAlpha = p.animation().alpha(p.since());
        animY = p.animation().offsetY(p.since()) * Glyphs3D.HEIGHT;
      }
      float alpha = p.alpha() * animAlpha;
      if (alpha <= 0.02F) {
        continue;
      }
      stack.push();
      stack.translate((float) p.x(), (float) p.y(), (float) p.z());
      if (p.flat()) {
        // liegt auf dem Boden, lesbar von der Spielerseite aus
        stack.rotate(-p.yaw(), 0, 1, 0);
        stack.rotate(90F, 1, 0, 0);
      } else {
        // schaut immer zur Kamera
        stack.rotate(-s.cameraYaw, 0, 1, 0);
        stack.rotate(s.cameraPitch, 1, 0, 0);
      }
      float k = UNIT * p.size() * animScale;
      stack.scale(-k, -k, k);
      float w = Glyphs3D.width(p.text());
      Glyphs3D.draw(stack, out, p.text(), p.colors(), -w / 2F, -Glyphs3D.HEIGHT / 2F + animY,
          alpha, s.depth, p.animation(), p.since());
      stack.pop();
    }
  }
}
