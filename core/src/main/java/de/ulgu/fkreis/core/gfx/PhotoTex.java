package de.ulgu.fkreis.core.gfx;

import net.labymod.api.Laby;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.resources.CompletableResourceLocation;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.resources.texture.GameImage;
import net.labymod.api.client.resources.texture.SimpleTexture;
import net.labymod.api.client.resources.texture.TextureRepository;

/**
 * Laedt ein selbst gezeichnetes Bild (z. B. den Tagebuch-Einband) als Textur hoch.
 * Offizieller Weg: GameImageProvider -> SimpleTexture -> TextureRepository.
 */
public final class PhotoTex {

  private static int counter;
  private static final ResourceLocation PLACEHOLDER = ResourceLocation.create("fkreis", "textures/ui/paper.png");

  private PhotoTex() {
  }

  /** Fertiges Bild direkt als Textur hochladen. Im Render-Thread aufrufen. */
  public static Icon uploadImage(java.awt.image.BufferedImage img) {
    ResourceLocation loc = ResourceLocation.create("fkreis", "gen/image_" + (counter++));
    GameImage image = Laby.references().gameImageProvider().getImage(img);
    SimpleTexture texture = SimpleTexture.simple(loc, image);
    CompletableResourceLocation done = new CompletableResourceLocation(PLACEHOLDER);
    texture.bindTo(new TextureRepository.TextureRegistrationCallback() {
      @Override
      public void onBeforeTextureRegistration() {
        texture.upload();
      }

      @Override
      public void onAfterTextureRegistration() {
        done.executeCompletableListeners(loc);
      }
    });
    return Icon.completable(done);
  }
}
