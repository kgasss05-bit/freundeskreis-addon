package de.ulgu.fkreis.core.config;

import de.ulgu.fkreis.core.tag.NameTagPickerActivity;
import net.labymod.api.client.gui.screen.activity.Activity;
import net.labymod.api.client.gui.screen.widget.widgets.activity.settings.ActivitySettingWidget.ActivitySetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.util.MethodOrder;

/** Unterseite "Name-Tag-Farbe". */
public class NameTagSettings extends Config {

  /** Anderen Addon-Nutzern auf dem Server deine Farbe zeigen. Standard: aus, es wird erst etwas geschickt, wenn du es einschaltest. */
  @SwitchSetting
  private final ConfigProperty<Boolean> share = new ConfigProperty<>(false);

  /** Die Farben anderer Addon-Nutzer bei ihnen sehen. */
  @SwitchSetting
  private final ConfigProperty<Boolean> showOthers = new ConfigProperty<>(true);

  /** Auswahl: "" = keine, "c:RRGGBB" = Farbe, "f:N" = Effekt. Gesetzt wird sie ueber die Farbauswahl oder die dritte Grotte im Shop. */
  private final ConfigProperty<String> choice = new ConfigProperty<>("");

  @MethodOrder(after = "showOthers")
  @ActivitySetting
  public Activity picker() {
    return new NameTagPickerActivity();
  }

  public ConfigProperty<Boolean> share() {
    return this.share;
  }

  public ConfigProperty<Boolean> showOthers() {
    return this.showOthers;
  }

  public ConfigProperty<String> choice() {
    return this.choice;
  }
}
