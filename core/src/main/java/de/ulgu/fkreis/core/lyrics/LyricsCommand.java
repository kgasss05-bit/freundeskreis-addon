package de.ulgu.fkreis.core.lyrics;

import de.ulgu.fkreis.core.L;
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
      this.displayMessage("§6Lyrics §7» §f" + L.t("lyrics.msg.yourStats"));
      this.displayMessage("§7" + L.t("lyrics.msg.plays", st.plays(), st.uniqueSongs()));
      this.displayMessage("§7" + L.t("lyrics.msg.listenTime") + " §f" + de.ulgu.fkreis.core.lyrics.stats.Stats.duration(st.totalMs()));
      this.displayMessage("§7" + L.t("lyrics.msg.mostPlayed") + " §f" + st.topSong() + (st.topPlays() > 0 ? " §7(" + st.topPlays() + "x)" : ""));
      this.displayMessage("§7" + L.t("lyrics.msg.favSong") + " §f" + st.favoriteSong());
      this.displayMessage("§7" + L.t("lyrics.msg.favArtist") + " §f" + st.favoriteArtist());
      return true;
    }
    if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
      this.addon.engine().reload();
      this.displayMessage("§6Lyrics §7» §f" + L.t("lyrics.msg.reloading"));
      return true;
    }
    if (args.length > 0 && args[0].equalsIgnoreCase("offset")) {
      if (args.length < 2) {
        this.displayMessage("§6Lyrics §7» §f" + L.t("lyrics.msg.offsetExample"));
        return true;
      }
      try {
        int ms = Math.max(-2000, Math.min(2000, Integer.parseInt(args[1])));
        this.addon.configuration().offsetMs().set(ms);
        this.displayMessage("§6Lyrics §7» §f" + L.t("lyrics.msg.offsetSet", ms));
      } catch (NumberFormatException e) {
        this.displayMessage("§6Lyrics §7» §c" + L.t("lyrics.msg.offsetNumber"));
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
          : L.t("lyrics.msg.noSong")));
      return true;
    }
    String status = switch (this.addon.engine().status()) {
      case LOADING -> L.t("lyrics.status.loading");
      case READY -> L.t("lyrics.status.ready");
      case INSTRUMENTAL -> L.t("lyrics.status.instrumental");
      case NOT_FOUND -> L.t("lyrics.msg.notFound");
      case ERROR -> L.t("lyrics.msg.loadFailed");
      default -> "–";
    };
    this.displayMessage("§6Lyrics §7» §f" + LyricsEngine.label(np)
        + (np.isSpotify() ? " §a(Spotify)" : " §7(" + np.app() + ")"));
    this.displayMessage("§7Status: §f" + status);
    this.displayMessage("§7" + L.t("lyrics.msg.commands"));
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
          out.accept("§6Lyrics §7» §f" + L.t("lyrics.msg.cineNotRunning"));
        }
        return true;
      }
      if (addon.cinematic().isActive()) {
        out.accept("§6Lyrics §7» §f" + L.t("lyrics.msg.cineRunning"));
        return true;
      }
      if (!addon.active()) {
        out.accept("§6Lyrics §7» §c" + L.t("lyrics.msg.off"));
        return true;
      }
      addon.cinematic().start();
      out.accept("§6Lyrics §7» §f" + L.t("lyrics.msg.cineStarted"));
      return true;
    }
  }
}
