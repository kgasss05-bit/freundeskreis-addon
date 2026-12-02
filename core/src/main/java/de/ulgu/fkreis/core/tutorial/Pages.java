package de.ulgu.fkreis.core.tutorial;

/**
 * Reihenfolge der Tutorial-Seiten. Titel und Text stehen in den Sprachdateien unter tutorial.&lt;KEY&gt;.
 * Seiten mit SETTING sind Fragen (Ja / Nein), die die Einstellung direkt setzen.
 */
final class Pages {

  static final String[] KEY = {"p1", "p2", "p3", "p4", "p5", "p6", "p7", "p8", "p9", "p10", "p11", "p12", "p13", "p14", "p15", "p16", "p17", "p18", "p19", "p20", "p21", "p22", "p23", "p24", "p25", "p26", "p27", "p28", "p29", "p30", "p31", "p32", "p33", "p34", "p35", "p36", "p37", "p38", "p39", "p40", "p41", "p42", "p43", "p44", "p45", "q1", "q2", "q12", "q3", "q4", "q5", "q6", "q7", "q8", "q9", "q10", "q11", "p46"};
  /** Bild im Hologramm: echte Minecraft-Texturen (item:, block:, egg:), unsere eigenen (fk:, coin:, bucket:) oder der eigene Kopf. */
  static final String[] ICON = {"steve", "item:nether_star", "item:compass_19", "item:ender_eye", "item:tripwire_hook", "item:redstone", "item:paper", "item:feather", "item:spyglass", "egg:axolotl", "item:book", "egg:fox", "block:bookshelf", "item:writable_book", "coin:4", "coin:19", "fk:ui/cake.png", "item:clock_00", "item:firework_rocket", "item:ender_pearl", "fk:vanish/seal.png", "item:writable_book", "item:feather", "item:leather", "item:bell", "item:written_book", "item:heart_of_the_sea", "item:amethyst_shard", "item:music_disc_cat", "fk:ui/holy_coin.png", "fk:ui/holy_coin.png", "item:glowstone_dust", "item:bell", "item:emerald", "item:gold_ingot", "block:cherry_planks", "item:name_tag", "bucket:fx:10", "bucket:fx:12", "item:name_tag", "item:music_disc_13", "item:music_disc_pigstep", "item:spyglass", "item:comparator", "block:command_block_front", "item:spyglass", "item:book", "item:name_tag", "item:heart_of_the_sea", "egg:axolotl", "item:writable_book", "item:bell", "fk:ui/holy_coin.png", "fk:ui/cake.png", "item:name_tag", "coin:4", "fk:ui/cake.png", "item:firework_rocket"};
  static final int[] CHAPTER = {0, 0, 1, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 5, 5, 6, 6, 6, 7, 7, 8, 8, 8, 8, 8, 9, 9, 9, 10, 10, 10, 10, 11, 11, 11, 12, 12, 12, 12, 13, 13, 13, 13, 14, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 14};
  /** Leer = Erklaerseite, sonst die Einstellung, nach der gefragt wird. */
  static final String[] SETTING = {"", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "profile.share", "stickerBook.share", "nameTag.share", "match.participate", "stickerBook.accept", "diary.askOnQuit", "diary.remind", "loot.daily", "calendar.reminders", "nameTag.showOthers", "coins.enabled", "calendar.cake", ""};
  static final int COUNT = KEY.length;
  /** Seiten (ab 0), auf denen es je 2 Holy-Coins gibt: Seite 10, 20, 30, 40 und die letzte. */
  static final int[] REWARD = {9, 19, 29, 39, COUNT - 1};

  private Pages() {
  }
}
