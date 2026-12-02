package de.ulgu.fkreis.core.lyrics.config;

import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;

/** Unterseite "3D-Text in der Welt". */
public class World3DConfig extends Config {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @DropdownSetting
  private final ConfigProperty<TextStyle> style = ConfigProperty.createEnum(TextStyle.KLASSISCH);

  @SettingRequires("enabled")
  @DropdownSetting
  private final ConfigProperty<Placement> placement = ConfigProperty.createEnum(Placement.VOR_DIR);

  @SettingRequires("enabled")
  @SliderSetting(min = 0.5F, max = 5F, steps = 0.1F)
  private final ConfigProperty<Float> size = new ConfigProperty<>(1.5F);

  @SettingRequires("enabled")
  @SliderSetting(min = 2F, max = 12F, steps = 0.5F)
  private final ConfigProperty<Float> distance = new ConfigProperty<>(4F);

  @SettingRequires("enabled")
  @SliderSetting(min = -1F, max = 4F, steps = 0.25F)
  private final ConfigProperty<Float> height = new ConfigProperty<>(1F);

  @SettingRequires("enabled")
  @SliderSetting(min = 0, max = 10, steps = 1)
  private final ConfigProperty<Integer> thickness = new ConfigProperty<>(5);

  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<TextStyle> style() {
    return this.style;
  }

  public ConfigProperty<Float> height() {
    return this.height;
  }

  public ConfigProperty<Placement> placement() {
    return this.placement;
  }

  public ConfigProperty<Float> size() {
    return this.size;
  }

  public ConfigProperty<Float> distance() {
    return this.distance;
  }

  public ConfigProperty<Integer> thickness() {
    return this.thickness;
  }
}
