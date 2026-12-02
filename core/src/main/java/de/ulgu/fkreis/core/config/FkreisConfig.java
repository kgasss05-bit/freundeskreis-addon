package de.ulgu.fkreis.core.config;

import de.ulgu.fkreis.core.ui.Ui;
import net.labymod.api.addon.AddonConfig;
import net.labymod.api.client.gui.screen.widget.widgets.input.ButtonWidget.ButtonSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.annotation.ConfigName;
import net.labymod.api.configuration.loader.annotation.IntroducedIn;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.Setting;
import net.labymod.api.util.MethodOrder;

/** Hauptseite der Einstellungen. */
@ConfigName("settings")
public class FkreisConfig extends AddonConfig {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  private final ProfileSettings profile = new ProfileSettings();

  private final StickerSettings stickerBook = new StickerSettings();

  private final NotebookSettings notebook = new NotebookSettings();

  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final CoinSettings coins = new CoinSettings();

  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final CalendarSettings calendar = new CalendarSettings();

  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final NameTagSettings nameTag = new NameTagSettings();

  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final VanishSettings vanish = new VanishSettings();

  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final DiarySettings diary = new DiarySettings();

  @IntroducedIn(namespace = "fkreis", value = "2.1.0")
  private final de.ulgu.fkreis.core.lyrics.LyricsSettings lyrics = new de.ulgu.fkreis.core.lyrics.LyricsSettings();


  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final MatchSettings match = new MatchSettings();

  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final LootSettings loot = new LootSettings();

  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  private final ShopSettings shop = new ShopSettings();

  /** Ganz oben: Knopf "HUD-Widget einstellen". */
  @MethodOrder(after = "enabled")
  @IntroducedIn(namespace = "fkreis", value = "2.0.0")
  @ButtonSetting
  public void hudWidget(Setting setting) {
    Ui.openHudEditor();
  }

  /** Tutorial noch einmal ansehen (Holy-Coins gibt es nur beim ersten Mal). */
  @MethodOrder(after = "hudWidget")
  @IntroducedIn(namespace = "fkreis", value = "2.1.0")
  @ButtonSetting
  public void tutorial(Setting setting) {
    de.ulgu.fkreis.core.tutorial.Tutorial.openLater();
  }

  @Override
  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ShopSettings shop() {
    return this.shop;
  }

  public LootSettings loot() {
    return this.loot;
  }

  public ProfileSettings profile() {
    return this.profile;
  }

  public StickerSettings stickerBook() {
    return this.stickerBook;
  }

  public NotebookSettings notebook() {
    return this.notebook;
  }

  public CoinSettings coins() {
    return this.coins;
  }

  public CalendarSettings calendar() {
    return this.calendar;
  }

  public de.ulgu.fkreis.core.lyrics.LyricsSettings lyrics() {
    return this.lyrics;
  }

  public MatchSettings match() {
    return this.match;
  }

  public DiarySettings diary() {
    return this.diary;
  }

  public NameTagSettings nameTag() {
    return this.nameTag;
  }

  public VanishSettings vanish() {
    return this.vanish;
  }
}
