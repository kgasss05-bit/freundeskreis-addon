package de.ulgu.fkreis.core.tutorial;

import de.ulgu.fkreis.core.FkreisAddon;
import de.ulgu.fkreis.core.loot.Loot;
import net.labymod.api.Laby;
import net.labymod.api.client.Minecraft;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;

/**
 * Oeffnet das Tutorial: beim allerersten Start automatisch (3 Sekunden nach dem Betreten einer Welt),
 * sonst ueber den Knopf in den Einstellungen. Die 10 Holy-Coins gibt es nur beim ersten Durchgang.
 */
public final class Tutorial {

  private static boolean pending;
  private static boolean force;
  private static long ingameSince;

  /** Beim naechsten Tick oeffnen, auch wenn gerade ein Menue (z. B. die Einstellungen) offen ist. */
  public static void openLater() {
    pending = true;
    force = true;
  }

  /** Tutorial geschlossen: ab jetzt gibt es keine Holy-Coins mehr dafuer und es kommt nicht mehr von selbst. */
  static void markDone() {
    Loot l = Loot.get();
    if (!l.tutorialDone) {
      l.tutorialDone = true;
      l.save();
    }
  }

  /** Zahlt die Belohnung fuer diese Seite aus (je 2 Holy-Coins, jede nur einmal). Liefert den neuen Stand (2..10) oder 0. */
  static int reward(int page) {
    Loot l = Loot.get();
    if (l.tutorialDone) {
      return 0;
    }
    for (int i = 0; i < Pages.REWARD.length; i++) {
      if (Pages.REWARD[i] == page && (l.tutorialPaid & (1 << i)) == 0) {
        l.tutorialPaid |= 1 << i;
        l.coins += 2;
        l.save();
        return 2 * Integer.bitCount(l.tutorialPaid);
      }
    }
    return 0;
  }

  /** Die Einstellung hinter einer Frage-Seite (z. B. "profile.share"). */
  static net.labymod.api.configuration.loader.property.ConfigProperty<Boolean> setting(String id) {
    var c = FkreisAddon.get().configuration();
    return switch (id) {
      case "profile.share" -> c.profile().share();
      case "stickerBook.share" -> c.stickerBook().share();
      case "stickerBook.accept" -> c.stickerBook().accept();
      case "match.participate" -> c.match().participate();
      case "diary.askOnQuit" -> c.diary().askOnQuit();
      case "diary.remind" -> c.diary().remind();
      case "loot.daily" -> c.loot().daily();
      case "calendar.reminders" -> c.calendar().reminders();
      case "calendar.cake" -> c.calendar().cake();
      case "nameTag.share" -> c.nameTag().share();
      case "nameTag.showOthers" -> c.nameTag().showOthers();
      case "coins.enabled" -> c.coins().enabled();
      default -> null;
    };
  }

  static int earned() {
    return 2 * Integer.bitCount(Loot.get().tutorialPaid);
  }

  @Subscribe
  public void onTick(GameTickEvent event) {
    if (event.phase() != Phase.POST) {
      return;
    }
    FkreisAddon addon = FkreisAddon.get();
    if (addon == null || !addon.on()) {
      pending = false;
      return;
    }
    Minecraft mc = Laby.labyAPI().minecraft();
    boolean ingame = mc.isIngame() && mc.getClientPlayer() != null;
    if (!ingame) {
      ingameSince = 0;
      if (!force) {
        return;
      }
    } else if (ingameSince == 0) {
      ingameSince = System.currentTimeMillis();
    }
    if (!pending && ingame && !Loot.get().tutorialDone && System.currentTimeMillis() - ingameSince > 3000
        && !mc.minecraftWindow().isScreenOpened()) {
      pending = true;
    }
    if (!pending || (!force && mc.minecraftWindow().isScreenOpened())) {
      return;
    }
    pending = false;
    force = false;
    mc.minecraftWindow().displayScreen(new TutorialActivity());
  }
}
