package de.ulgu.fkreis.core.lyrics.media;

/** Was gerade laeuft, so wie Windows es meldet. */
public record NowPlaying(
    String title,
    String artist,
    String album,
    long positionMs,
    long durationMs,
    long reportedAt,
    boolean playing,
    String app
) {

  public static final NowPlaying NONE = new NowPlaying("", "", "", 0, 0, 0, false, "");

  public boolean hasTrack() {
    return !this.title.isEmpty();
  }

  public boolean isSpotify() {
    return this.app.toLowerCase().contains("spotify");
  }

  /** Eindeutiger Schluessel fuer den Song (Wechsel erkennen). */
  public String key() {
    return (this.artist + "|" + this.title).toLowerCase();
  }

  /** Aktuelle Position, hochgerechnet seit der letzten Meldung. */
  public long currentPosition() {
    if (!this.playing || this.reportedAt <= 0) {
      return this.positionMs;
    }
    long now = System.currentTimeMillis();
    long pos = this.positionMs + Math.max(0, now - this.reportedAt);
    return this.durationMs > 0 ? Math.min(pos, this.durationMs) : pos;
  }
}
