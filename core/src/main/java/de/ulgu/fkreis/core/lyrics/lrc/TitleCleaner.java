package de.ulgu.fkreis.core.lyrics.lrc;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Macht aus Spotify-/YouTube-Titeln eine saubere Suche fuer die Lyrics-Datenbank,
 * z. B. "Song (feat. X) - Remastered 2011" -> "Song".
 */
final class TitleCleaner {

  /** karaoke = Instrumental-/Karaoke-Version: Lyrics vom Original suchen. */
  record Query(String artist, String title, boolean karaoke) {
  }

  private static final Pattern KARAOKE = Pattern.compile(
      "(?i)\\b(karaoke|instrumental|backing track|sing[- ]?along|minus one)\\b");
  private static final Pattern PERFORMED_BY = Pattern.compile(
      "(?i)[\\(\\[]?\\s*(originally\\s+)?(performed|made famous|in the style of)\\s+(by\\s+)?([^\\)\\]]+)[\\)\\]]?");
  private static final Pattern KARAOKE_BRACKET = Pattern.compile(
      "(?i)\\s*[\\(\\[][^\\)\\]]*(karaoke|instrumental|backing track|sing[- ]?along|minus one)[^\\)\\]]*[\\)\\]]");
  private static final Pattern KARAOKE_SUFFIX = Pattern.compile(
      "(?i)\\s+[-–]\\s+[^-–]*(karaoke|instrumental|backing track|sing[- ]?along|minus one).*$");

  private static final Pattern BRACKETS = Pattern.compile(
      "\\s*[\\(\\[\\{][^\\)\\]\\}]*(official|video|lyric|audio|visuali[sz]er|hd|hq|4k|mv|m/v|clip|remaster|explicit|live|music)[^\\)\\]\\}]*[\\)\\]\\}]",
      Pattern.CASE_INSENSITIVE);
  private static final Pattern FEAT = Pattern.compile(
      "\\s*[\\(\\[]?\\s*(feat\\.?|ft\\.?|featuring)\\s+[^\\)\\]]*[\\)\\]]?", Pattern.CASE_INSENSITIVE);
  private static final Pattern VERSION = Pattern.compile(
      "\\s+[-–]\\s+(\\d{4}\\s+)?(remaster(ed)?|radio edit|single version|live|mono|stereo|bonus track|edit|version).*$",
      Pattern.CASE_INSENSITIVE);

  private TitleCleaner() {
  }

  static Query clean(String artist, String title, boolean fromSpotify) {
    String a = artist == null ? "" : artist.trim();
    String t = title == null ? "" : title.trim();

    // Instrumental-/Karaoke-Version: Originalkuenstler steht oft im Titel ("Originally Performed by ...")
    boolean karaoke = KARAOKE.matcher(t).find();
    if (karaoke) {
      java.util.regex.Matcher by = PERFORMED_BY.matcher(t);
      if (by.find()) {
        a = by.group(4).trim();
        t = (t.substring(0, by.start()) + t.substring(by.end())).trim();
      } else if (KARAOKE.matcher(a).find()) {
        a = ""; // Kuenstler ist nur der Karaoke-Kanal
      }
      t = KARAOKE_SUFFIX.matcher(KARAOKE_BRACKET.matcher(t).replaceAll("")).replaceAll("").trim();
    }

    if (!fromSpotify) {
      // YouTube & Co.: "Kuenstler - Titel" im Titel, Kanalnamen wie "XYZ - Topic" / "XYZVEVO"
      a = a.replaceAll("(?i)\\s*-\\s*topic$", "").replaceAll("(?i)vevo$", "").trim();
      int dash = t.indexOf(" - ");
      if (dash < 0) {
        dash = t.indexOf(" – ");
      }
      if (dash > 0) {
        a = t.substring(0, dash).trim();
        t = t.substring(dash + 3).trim();
      }
      t = t.replaceAll("\\s*[|｜].*$", "").replace("\"", "");
    }

    t = BRACKETS.matcher(t).replaceAll("");
    t = FEAT.matcher(t).replaceAll("");
    t = VERSION.matcher(t).replaceAll("");
    // Bei mehreren Kuenstlern reicht der erste
    a = a.replaceAll("\\s*(,|&| x | X | feat\\.? ).*$", "");
    return new Query(a.trim(), t.trim(), karaoke);
  }

  static String simple(String s) {
    return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
  }
}
