package de.ulgu.fkreis.core.lyrics;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.FkreisAddon;
import de.ulgu.fkreis.core.lyrics.cinematic.Cinematic;
import de.ulgu.fkreis.core.lyrics.fx.Particles;
import de.ulgu.fkreis.core.lyrics.hud.LyricsWidget;
import de.ulgu.fkreis.core.lyrics.lrc.LyricsEngine;
import de.ulgu.fkreis.core.lyrics.media.MediaWatcher;
import de.ulgu.fkreis.core.lyrics.stats.Stats;
import de.ulgu.fkreis.core.lyrics.stats.StatsWidget;
import de.ulgu.fkreis.core.lyrics.world.World3D;
import java.util.HashSet;
import java.util.Set;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.input.KeyEvent;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.util.logging.Logging;

/**
 * Lyrics im Freundeskreis (frueher das eigene Addon "ULGU Lyrics"): zeigt die Songtexte des laufenden Songs
 * live in Minecraft – als HUD-Widget, Statistik-Widget, 3D-Text in der Welt und als Cinematic.
 * Die Einstellungen stehen unter Freundeskreis &gt; Lyrics, das Menue unter /fk &gt; Lyrics.
 */
public final class LyricsModule {

  private static final LyricsModule INSTANCE = new LyricsModule();
  /** Die beiden Widgets, damit das /fk-Menue pruefen kann, ob sie schon im Widget-Editor platziert sind. */
  public static final LyricsWidget LYRICS_WIDGET = new LyricsWidget();
  public static final StatsWidget STATS_WIDGET = new StatsWidget();

  private final MediaWatcher media = new MediaWatcher();
  private final LyricsEngine engine = new LyricsEngine(this.media);
  private final Cinematic cinematic = new Cinematic();
  private final Set<Key> down = new HashSet<>();
  private boolean visible = true;
  private long lastToggleAt;

  private LyricsModule() {
  }

  public static LyricsModule get() {
    return INSTANCE;
  }

  public static Logging log() {
    return FkreisAddon.log();
  }

  /** Wird einmal aus FkreisAddon.enable() aufgerufen, nachdem Listener und Befehle registriert sind. */
  public static void init() {
    try {
      Laby.labyAPI().hudWidgetRegistry().register(LYRICS_WIDGET);
      Laby.labyAPI().hudWidgetRegistry().register(STATS_WIDGET);
    } catch (Throwable t) {
      log().info("Lyrics-Widgets konnten nicht registriert werden: " + t);
    }
    World3D.init();
    Particles.init();
    Stats.load();
  }

  public LyricsSettings configuration() {
    return FkreisAddon.get().configuration().lyrics();
  }

  /** Lyrics ueberhaupt an (Addon an und Lyrics-Schalter an)? */
  public boolean active() {
    FkreisAddon a = FkreisAddon.get();
    return a != null && a.on() && this.configuration().enabled().get();
  }

  @Subscribe
  public void onTick(GameTickEvent event) {
    if (event.phase() != Phase.POST) {
      return;
    }
    if (!this.active()) {
      // Kein PowerShell-Prozess im Hintergrund, solange Lyrics aus sind
      this.media.stop();
      if (this.cinematic.isActive()) {
        this.cinematic.stop();
      }
      World3D.tick(); // blendet den 3D-Text aus (shouldShow ist jetzt false)
      Particles.tick();
      return;
    }
    this.media.start();
    this.engine.tick();
    World3D.tick();
    this.cinematic.tick();
    Particles.tick();
    Stats.tick(this.engine.nowPlaying());
  }

  @Subscribe
  public void onKey(KeyEvent event) {
    Key pressed = event.key();
    if (event.state() == KeyEvent.State.UNPRESSED) {
      this.down.remove(pressed);
      return;
    }
    if (event.state() != KeyEvent.State.PRESS) {
      return;
    }
    this.down.add(pressed);
    if (!this.active() || Laby.labyAPI().minecraft().minecraftWindow().isScreenOpened()) {
      return;
    }
    // LabyMod meldet manche Tastendruecke doppelt: innerhalb von 400 ms nur einmal umschalten
    long now = System.currentTimeMillis();
    if (now - this.lastToggleAt < 400) {
      return;
    }
    if (this.matches(this.configuration().cinematic().toggleKeys().get(), pressed)) {
      this.lastToggleAt = now;
      this.cinematic.toggle();
    } else if (this.matches(this.configuration().toggleKeys().get(), pressed)) {
      this.lastToggleAt = now;
      this.visible = !this.visible;
      Toasts.show("Lyrics", this.visible ? L.t("lyrics.msg.shown") : L.t("lyrics.msg.hidden"));
    }
  }

  /** Passt die gerade gedrueckte Taste zur Kombination, und sind alle anderen Tasten der Kombination gedrueckt? */
  private boolean matches(Key[] combo, Key pressed) {
    if (combo == null || combo.length == 0) {
      return false;
    }
    boolean contains = false;
    for (Key k : combo) {
      if (k == null || k == Key.NONE) {
        continue;
      }
      if (k.equals(pressed)) {
        contains = true;
      } else if (!this.down.contains(k)) {
        return false;
      }
    }
    return contains;
  }

  /** Sollen gerade Lyrics angezeigt werden (an, nicht per Taste versteckt, kein Menue offen)? */
  public boolean shouldShow() {
    if (!this.active() || !this.visible) {
      return false;
    }
    return !this.configuration().hideInMenus().get() || !Laby.labyAPI().minecraft().minecraftWindow().isScreenOpened();
  }

  public MediaWatcher media() {
    return this.media;
  }

  public LyricsEngine engine() {
    return this.engine;
  }

  public Cinematic cinematic() {
    return this.cinematic;
  }
}
