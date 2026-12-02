package de.ulgu.fkreis.core.lyrics.hud;

import net.labymod.api.client.gui.hud.hudwidget.HudWidgetConfig;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Einstellungen des HUD-Widgets (Farben und Wort-Markierung kommen aus den Addon-Einstellungen). */
public class LyricsWidgetConfig extends HudWidgetConfig {

  @SliderSetting(min = 0.5F, max = 3F, steps = 0.1F)
  private final ConfigProperty<Float> size = new ConfigProperty<>(1.2F);

  @SwitchSetting
  private final ConfigProperty<Boolean> bold = new ConfigProperty<>(false);

  @SwitchSetting
  private final ConfigProperty<Boolean> showNext = new ConfigProperty<>(true);

  public ConfigProperty<Float> size() {
    return this.size;
  }

  public ConfigProperty<Boolean> bold() {
    return this.bold;
  }

  public ConfigProperty<Boolean> showNext() {
    return this.showNext;
  }
}
