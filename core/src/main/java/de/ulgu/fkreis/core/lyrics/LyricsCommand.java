package de.ulgu.fkreis.core.lyrics;

import de.ulgu.fkreis.core.lyrics.lrc.LyricsEngine;
import de.ulgu.fkreis.core.lyrics.media.NowPlaying;
import java.util.List;
import net.labymod.api.client.chat.command.Command;

/**
 * /lyrics            – zeigt, was gerade laeuft
 * /lyrics reload     – Lyrics neu laden
 * /lyrics offset 500 – Zeitversatz in ms (positiv = Lyrics frueher)
 * /lyrics stats      – Hoer-Statistik
 */
public class LyricsCommand extends Command {

  private final LyricsModule addon;

  public LyricsCommand(LyricsModule addon) {
    super("lyrics", "lyric");
    this.addon = addon;
  }

  @Override
  public boolean execute(String prefix, String[] args) {
    if (args.length > 0 && args[0].equalsIgnoreCase("stats")) {
      de.ulgu.fkreis.core.lyrics.stats.Stats.Summary st = de.ulgu.fkreis.core.lyrics.stats.Stats.summary();
      this.displayMessage("§6Lyrics §7» §fDeine Statistik");
      this.displayMessage("§7Songs gehört: §f" + st.plays() + " §7(verschiedene: §f" + st.uniqueSongs() + "§7)");
      this.displayMessage("§7Hördauer: §f" + de.ulgu.fkreis.core.lyrics.stats.Stats.duration(st.totalMs()));
      this.displayMessage("§7Meistgehört: §f" + st.topSong() + (st.topPlays() > 0 ? " §7(" + st.topPlays() + "x)" : ""));
      this.displayMessage("§7Lieblingssong: §f" + st.favoriteSong());
      this.displayMessage("§7Lieblingskünstler: §f" + st.favoriteArtist());
      return true;
    }
    if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
      this.addon.engine().reload();
      this.displayMessage("§6Lyrics §7» §fLade die Lyrics neu …");
      return true;
    }
    if (args.length > 0 && args[0].equalsIgnoreCase("offset")) {
      if (args.length < 2) {
        this.displayMessage("§6Lyrics §7» §fBeispiel: /lyrics offset 500");
        return true;
      }
      try {
        int ms = Math.max(-2000, Math.min(2000, Integer.parseInt(args[1])));
        this.addon.configuration().offsetMs().set(ms);
        this.displayMessage("§6Lyrics §7» §fZeitversatz: " + ms + " ms");
      } catch (NumberFormatException e) {
        this.displayMessage("§6Lyrics §7» §cBitte eine Zahl angeben, z. B. /lyrics offset 500");
      }
      return true;
    }
    if (args.length > 0 && args[0].equalsIgnoreCase("cinematic")) {
      return CinematicCommand.run(this.addon, args.length > 1 ? args[1] : "", this::displayMessage);
    }

    NowPlaying np = this.addon.engine().nowPlaying();
    String problem = this.addon.media().problem();
    if (!np.hasTrack()) {
      this.displayMessage("§6Lyrics §7» §f" + (problem != null ? problem
          : "Kein Song erkannt. Starte Musik in der Spotify-App."));
      return true;
    }
    String status = switch (this.addon.engine().status()) {
      case LOADING -> "Lyrics werden geladen …";
      case READY -> "Lyrics laufen";
      case INSTRUMENTAL -> "Instrumental";
      case NOT_FOUND -> "Keine zeitgenauen Lyrics gefunden";
      case ERROR -> "Lyrics konnten nicht geladen werden";
      default -> "–";
    };
    this.displayMessage("§6Lyrics §7» §f" + LyricsEngine.label(np)
        + (np.isSpotify() ? " §a(Spotify)" : " §7(" + np.app() + ")"));
    this.displayMessage("§7Status: §f" + status);
    this.displayMessage("§7Befehle: /lyrics stats, /lyrics reload, /lyrics offset <ms>, /cinematic");
    return true;
  }

  @Override
  public List<String> complete(String[] args) {
    if (args.length <= 1) {
      return List.of("stats", "reload", "offset", "cinematic");
    }
    return List.of();
  }

  /** /cinematic startet die Cinematic-Ansicht, /cinematic stop beendet sie. */
  public static class CinematicCommand extends Command {

    private final LyricsModule addon;

    public CinematicCommand(LyricsModule addon) {
      super("cinematic", "kino");
      this.addon = addon;
    }

    @Override
    public boolean execute(String prefix, String[] args) {
      return run(this.addon, args.length > 0 ? args[0] : "", this::displayMessage);
    }

    @Override
    public List<String> complete(String[] args) {
      return args.length <= 1 ? List.of("start", "stop") : List.of();
    }

    static boolean run(LyricsModule addon, String arg, java.util.function.Consumer<String> out) {
      boolean stop = arg.equalsIgnoreCase("stop") || arg.equalsIgnoreCase("aus") || arg.equalsIgnoreCase("ende");
      if (stop) {
        if (addon.cinematic().isActive()) {
          addon.cinematic().stop();
        } else {
          out.accept("§6Lyrics §7» §fCinematic läuft gerade nicht.");
        }
        return true;
      }
      if (addon.cinematic().isActive()) {
        out.accept("§6Lyrics §7» §fCinematic läuft schon. Beenden mit §e/cinematic stop");
        return true;
      }
      if (!addon.active()) {
        out.accept("§6Lyrics §7» §cLyrics sind ausgeschaltet (/fk → Lyrics).");
        return true;
      }
      addon.cinematic().start();
      out.accept("§6Lyrics §7» §fCinematic gestartet. Beenden mit §e/cinematic stop §foder deiner Cinematic-Taste");
      return true;
    }
  }
}
