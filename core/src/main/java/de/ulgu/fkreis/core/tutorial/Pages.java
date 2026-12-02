package de.ulgu.fkreis.core.tutorial;

/** Reihenfolge der Tutorial-Seiten: Szene und Kapitel; Titel und Text stehen in den Sprachdateien (tutorial.pN). */
final class Pages {

  static final String[] SCENE = {"welcome", "overview", "hub", "ring", "keys", "settings", "profile", "profileEdit", "profileView", "stickerGive", "stickerBook", "stickerMob", "shelf", "notes", "coinName", "coinGallery", "calBirthday", "calMonth", "calHud", "vanish", "scroll", "diaryOpen", "diaryPage", "diaryCover", "diaryRemind", "diaryShare", "matchQ", "matchRes", "matchTheme", "holy", "spin", "glitter", "lootRemind", "shop", "prices", "woods", "nameBase", "chest", "nameFx", "nameShare", "lyricsMenu", "lyricsShow", "cinematic", "lyricsSettings", "commands", "finish"};
  static final int[] CHAPTER = {0, 0, 1, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 5, 5, 6, 6, 6, 7, 7, 8, 8, 8, 8, 8, 9, 9, 9, 10, 10, 10, 10, 11, 11, 11, 12, 12, 12, 12, 13, 13, 13, 13, 14, 14};
  static final int CHAPTERS = 15;
  /** Seiten (ab 0), auf denen es je 2 Holy-Coins gibt: Seite 10, 20, 30, 40 und die letzte. */
  static final int[] REWARD = {9, 19, 29, 39, 45};

  private Pages() {
  }
}
