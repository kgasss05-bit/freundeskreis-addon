package de.ulgu.fkreis.core.lyrics.world;

import net.labymod.api.client.world.object.AbstractWorldObject;
import net.labymod.api.client.world.object.CullVolume;
import net.labymod.api.util.math.vector.DoubleVector3;
import org.jetbrains.annotations.NotNull;

/**
 * Unsichtbarer Anker in der Welt, der dem Spieler sanft folgt. Der 3D-Text wird relativ dazu
 * gezeichnet (siehe World3D und StageSubmitter).
 */
final class Stage extends AbstractWorldObject {

  private final DoubleVector3 previous = new DoubleVector3(0, 0, 0);

  Stage() {
    super(new DoubleVector3(0, 0, 0));
  }

  void moveTo(double x, double y, double z, boolean snap) {
    if (snap) {
      this.previous.set(x, y, z);
    } else {
      this.previous.set(this.position);
    }
    this.position.set(x, y, z);
  }

  @Override
  public @NotNull DoubleVector3 previousPosition() {
    return this.previous;
  }

  @Override
  public @NotNull CullVolume cullVolume() {
    DoubleVector3 p = this.position;
    return CullVolume.box(p.getX() - 16, p.getY() - 16, p.getZ() - 16, p.getX() + 16, p.getY() + 16, p.getZ() + 16);
  }
}
