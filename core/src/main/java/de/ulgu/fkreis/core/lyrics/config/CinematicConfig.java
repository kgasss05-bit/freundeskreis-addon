package de.ulgu.fkreis.core.lyrics.config;

import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.MultiKeybindWidget.MultiKeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Unterseite "Cinematic": Start und Ende mit derselben Taste (oder /cinematic, /cinematic stop). */
public class CinematicConfig extends Config {

  @MultiKeyBindSetting
  private final ConfigProperty<Key[]> toggleKeys = new ConfigProperty<>(new Key[0]);

  @SliderSetting(min = 1, max = 5, steps = 1)
  private final ConfigProperty<Integer> cameraSpeed = new ConfigProperty<>(3);

  @SliderSetting(min = 1F, max = 4F, steps = 0.25F)
  private final ConfigProperty<Float> textSize = new ConfigProperty<>(2F);

  @SwitchSetting
  private final ConfigProperty<Boolean> introCard = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> notes = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> goldShimmer = new ConfigProperty<>(true);

  public ConfigProperty<Key[]> toggleKeys() {
    return this.toggleKeys;
  }

  public ConfigProperty<Integer> cameraSpeed() {
    return this.cameraSpeed;
  }

  public ConfigProperty<Float> textSize() {
    return this.textSize;
  }

  public ConfigProperty<Boolean> introCard() {
    return this.introCard;
  }

  public ConfigProperty<Boolean> notes() {
    return this.notes;
  }

  public ConfigProperty<Boolean> goldShimmer() {
    return this.goldShimmer;
  }
}
