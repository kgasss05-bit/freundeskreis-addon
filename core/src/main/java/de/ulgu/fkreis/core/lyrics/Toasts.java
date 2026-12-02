package de.ulgu.fkreis.core.lyrics;

import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.notification.Notification;

/** Kleine Einblendung oben rechts, wie ein Achievement. */
public final class Toasts {

  private static final Icon ICON = Icon.texture(ResourceLocation.create("fkreis", "textures/lyrics/icon.png"));

  private Toasts() {
  }

  public static void show(String title, String text) {
    Laby.labyAPI().minecraft().executeOnRenderThread(() -> Notification.builder()
        .title(Component.text(title))
        .text(Component.text(text))
        .icon(ICON)
        .buildAndPush());
  }

  /** Nur wenn "Einblendung beim Songwechsel" an ist. */
  public static void showIf(String title, String text) {
    if (LyricsModule.get().configuration().songToast().get()) {
      show(title, text);
    }
  }
}
