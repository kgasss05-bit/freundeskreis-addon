package de.ulgu.fkreis.core.lyrics;

import de.ulgu.fkreis.core.lyrics.config.Animation;
import de.ulgu.fkreis.core.lyrics.config.CinematicConfig;
import de.ulgu.fkreis.core.lyrics.config.Theme;
import de.ulgu.fkreis.core.lyrics.config.World3DConfig;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.ButtonWidget.ButtonSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.MultiKeybindWidget.MultiKeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.color.ColorPickerWidget.ColorPickerSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.configuration.settings.annotation.SettingSection;
import net.labymod.api.util.Color;
import net.labymod.api.util.MethodOrder;

/**
 * Hauptseite der Einstellungen: Allgemein, Themes, Farben & Animation und die Anzeigen
 * (3D und Cinematic als eigene Unterseiten, die HUD-Widgets ueber "HUD-Widgets bearbeiten").
 * Unterseite "Lyrics" der Freundeskreis-Einstellungen.
 * Alle Anzeigen koennen gleichzeitig laufen.
 */
public class LyricsSettings extends Config {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  // ---------------- Allgemein ----------------

  @SettingSection("general")
  @SwitchSetting
  private final ConfigProperty<Boolean> songToast = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> hideInMenus = new ConfigProperty<>(true);

  @SliderSetting(min = -2000, max = 2000, steps = 50)
  private final ConfigProperty<Integer> offsetMs = new ConfigProperty<>(0);

  @MultiKeyBindSetting
  private final ConfigProperty<Key[]> toggleKeys = new ConfigProperty<>(new Key[0]);

  // ---------------- Themes ----------------

  @SettingSection("themes")
  @DropdownSetting
  private final ConfigProperty<Theme> theme = ConfigProperty.createEnum(Theme.STANDARD);

  // ---------------- Farben & Animation ----------------

  @SettingSection("colors")
  @ColorPickerSetting
  private final ConfigProperty<Color> textColor = new ConfigProperty<>(Color.of("#FFFFFF"));

  @SwitchSetting
  private final ConfigProperty<Boolean> highlightWord = new ConfigProperty<>(true);

  @SettingRequires("highlightWord")
  @ColorPickerSetting
  private final ConfigProperty<Color> highlightColor = new ConfigProperty<>(Color.of("#FFC93C"));

  @DropdownSetting
  private final ConfigProperty<Animation> animation = ConfigProperty.createEnum(Animation.AUFPOPPEN);

  // ---------------- Anzeigen ----------------

  @SettingSection("modes")
  private final World3DConfig world3d = new World3DConfig();

  private final CinematicConfig cinematic = new CinematicConfig();

  // ---------------- unsichtbar (nur gespeichert) ----------------

  /** Regenbogen-Schrift, wird nur vom Regenbogen-Theme eingeschaltet. */
  private final ConfigProperty<Boolean> rainbowText = new ConfigProperty<>(false);

  /** Lyrics-Widget an (Kachel im /fk-Lyrics-Menue). */
  private final ConfigProperty<Boolean> hudOn = new ConfigProperty<>(true);

  /** Statistik-Widget an (Kachel im /fk-Lyrics-Menue). */
  private final ConfigProperty<Boolean> statsOn = new ConfigProperty<>(true);

  /** Schneeflocken statt Noten (Weihnachts-Theme). */
  private final ConfigProperty<Boolean> snowParticles = new ConfigProperty<>(false);


  // ---------------- Knoepfe ----------------

  @MethodOrder(after = "theme")
  @ButtonSetting
  public void applyTheme() {
    Theme.apply(this, this.theme.get());
  }

  @MethodOrder(after = "applyTheme")
  @ButtonSetting
  public void resetAll() {
    Theme.resetAll(this);
  }

  /** Oeffnet das Lyrics-Menue aus /fk. */
  @MethodOrder(after = "enabled")
  @ButtonSetting
  public void open() {
    de.ulgu.fkreis.core.ui.Screens.open(new LyricsActivity());
  }

  // ---------------- Getter ----------------

  /** Holzart des Menue-Rahmens (WoodType-Name). */
  private final ConfigProperty<String> wood = new ConfigProperty<>("OAK");

  @MethodOrder(after = "songToast")
  @net.labymod.api.configuration.loader.annotation.IntroducedIn(namespace = "fkreis", value = "3.0.0")
  @net.labymod.api.client.gui.screen.widget.widgets.activity.settings.ActivitySettingWidget.ActivitySetting
  public net.labymod.api.client.gui.screen.activity.Activity woodPicker() {
    return de.ulgu.fkreis.core.ui.WoodPickerActivity.forLyrics();
  }

  /** Hoer-Statistik (Woche / Gesamt) als kleines Menue in den Einstellungen. */
  @MethodOrder(after = "woodPicker")
  @net.labymod.api.configuration.loader.annotation.IntroducedIn(namespace = "fkreis", value = "3.1.0")
  @net.labymod.api.client.gui.screen.widget.widgets.activity.settings.ActivitySettingWidget.ActivitySetting
  public net.labymod.api.client.gui.screen.activity.Activity statsMenu() {
    return new de.ulgu.fkreis.core.lyrics.stats.StatsActivity();
  }

  public ConfigProperty<String> wood() {
    return this.wood;
  }

  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<Boolean> songToast() {
    return this.songToast;
  }

  public ConfigProperty<Boolean> hideInMenus() {
    return this.hideInMenus;
  }

  public ConfigProperty<Integer> offsetMs() {
    return this.offsetMs;
  }

  public ConfigProperty<Key[]> toggleKeys() {
    return this.toggleKeys;
  }

  public ConfigProperty<Theme> theme() {
    return this.theme;
  }

  public ConfigProperty<Color> textColor() {
    return this.textColor;
  }

  public ConfigProperty<Boolean> highlightWord() {
    return this.highlightWord;
  }

  public ConfigProperty<Color> highlightColor() {
    return this.highlightColor;
  }

  public ConfigProperty<Animation> animation() {
    return this.animation;
  }

  public World3DConfig world3d() {
    return this.world3d;
  }

  public CinematicConfig cinematic() {
    return this.cinematic;
  }

  public ConfigProperty<Boolean> rainbowText() {
    return this.rainbowText;
  }

  public ConfigProperty<Boolean> hudOn() {
    return this.hudOn;
  }

  public ConfigProperty<Boolean> statsOn() {
    return this.statsOn;
  }

  public ConfigProperty<Boolean> snowParticles() {
    return this.snowParticles;
  }
}
