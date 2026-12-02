package de.ulgu.fkreis.core.tutorial;

import java.util.Map;

/**
 * Die animierten Pixel-Szenen des Tutorials (eine pro Seite), 1:1 nach der Testseite.
 * Alles wird in einer 320 x 180 grossen Flaeche gezeichnet; tm = Millisekunden seit die Seite offen ist.
 */
final class Scenes {

  private final Px g = new Px();
  private double tm;

  private static final String[] NAMES = {"Kathix", "Mafuyu", "Selina", "Pudel", "Melina", "Steve"};
  private static final String[] HAIR = {"#3b2414", "#e0c15a", "#1a1a1a", "#a0451c", "#6b4a2e", "#d9d9d9"};
  private static final String[] SKIN = {"#f0c8a0", "#c98d5e", "#8d5a3a", "#f5d6b8"};
  private static final String[] SHIRT = {"#3a7bd5", "#d53a3a", "#3ad55a", "#9b3ad5", "#d5a63a", "#3ad5c8"};
  private static final String[] COIN = {"#b87333", "#c0803e", "#cd8e4a", "#a8a8a8", "#bdbdbd", "#d0d0d0", "#d4af37",
      "#e3c04d", "#f2d264", "#7fd3ff", "#62c4f5", "#41b0ec", "#59e3a7", "#3ccf8e", "#ff7fbf", "#f05ca8", "#c27bff",
      "#a95cff", "#ff5c5c", "#ffd700"};
  private static final Map<String, String[]> WOOD = Map.ofEntries(
      Map.entry("oak", new String[] {"#b8945f", "#a07e4c", "#8a6a3c"}),
      Map.entry("birch", new String[] {"#d8c98e", "#c4b47a", "#ad9e66"}),
      Map.entry("spruce", new String[] {"#7a5a38", "#694c2e", "#573e24"}),
      Map.entry("dark_oak", new String[] {"#4f3420", "#432b1a", "#372314"}),
      Map.entry("jungle", new String[] {"#b07a52", "#9c6a45", "#865a39"}),
      Map.entry("acacia", new String[] {"#b5643a", "#a0552f", "#8a4826"}),
      Map.entry("mangrove", new String[] {"#7a3530", "#692c28", "#57231f"}),
      Map.entry("cherry", new String[] {"#e8b4ad", "#d9a19a", "#c78d86"}),
      Map.entry("bamboo", new String[] {"#d6c35a", "#c4b04a", "#ad9a3c"}),
      Map.entry("crimson", new String[] {"#7b3a54", "#6a3048", "#58273c"}),
      Map.entry("warped", new String[] {"#3a8e86", "#2f7a73", "#25665f"}),
      Map.entry("pale_oak", new String[] {"#e6dcd6", "#d6cbc4", "#c4b8b0"}));
  private static final String[] WOOD_IDS = {"oak", "birch", "spruce", "dark_oak", "jungle", "acacia", "mangrove", "cherry",
      "bamboo", "crimson", "warped", "pale_oak"};

  void draw(String scene, net.labymod.api.client.render.matrix.Stack s, float x, float y, float scale, boolean de,
      double tm) {
    this.tm = tm;
    this.g.begin(s, x, y, scale, de);
    try {
      switch (scene) {
        case "welcome" -> this.welcome();
        case "overview" -> this.overview();
        case "hub" -> this.hub();
        case "ring" -> this.ring();
        case "keys" -> this.keys();
        case "settings" -> this.settings();
        case "profile" -> this.profile();
        case "profileEdit" -> this.profileEdit();
        case "profileView" -> this.profileView();
        case "stickerGive" -> this.stickerGive();
        case "stickerBook" -> this.stickerBook();
        case "stickerMob" -> this.stickerMob();
        case "shelf" -> this.shelf();
        case "notes" -> this.notes();
        case "coinName" -> this.coinName();
        case "coinGallery" -> this.coinGallery();
        case "calBirthday" -> this.calBirthday();
        case "calMonth" -> this.calMonth();
        case "calHud" -> this.calHud();
        case "vanish" -> this.vanish();
        case "scroll" -> this.scroll();
        case "diaryOpen" -> this.diaryOpen();
        case "diaryPage" -> this.diaryPage();
        case "diaryCover" -> this.diaryCover();
        case "diaryRemind" -> this.diaryRemind();
        case "diaryShare" -> this.diaryShare();
        case "matchQ" -> this.matchQ();
        case "matchRes" -> this.matchRes();
        case "matchTheme" -> this.matchTheme();
        case "holy" -> this.holyScene();
        case "spin" -> this.spin();
        case "glitter" -> this.glitter();
        case "lootRemind" -> this.lootRemind();
        case "shop" -> this.shop();
        case "prices" -> this.prices();
        case "woods" -> this.woods();
        case "nameBase" -> this.nameBase();
        case "chest" -> this.chest();
        case "nameFx" -> this.nameFx();
        case "nameShare" -> this.nameShare();
        case "lyricsMenu" -> this.lyricsMenu();
        case "lyricsShow" -> this.lyricsShow();
        case "cinematic" -> this.cinematic();
        case "lyricsSettings" -> this.lyricsSettings();
        case "commands" -> this.commands();
        default -> this.finish();
      }
    } finally {
      this.g.end();
    }
  }

  // ================================================================= Helfer

  private static float hash(int i) {
    return ((i * 2654435761L) & 0xFFFFFFFFL) % 1000 / 1000F;
  }

  private static float ease(double t) {
    double v = Math.max(0, Math.min(1, t));
    return (float) (1 - Math.pow(1 - v, 3));
  }

  private static float back(double t) {
    double v = Math.max(0, Math.min(1, t));
    double c = 1.7;
    return (float) (1 + (c + 1) * Math.pow(v - 1, 3) + c * Math.pow(v - 1, 2));
  }

  private int cyc(double period) {
    return (int) Math.floor(this.tm / period);
  }

  private float ph(double period) {
    return (float) ((this.tm % period) / period);
  }

  private String t(String de, String en) {
    return this.g.t(de, en);
  }

  private void sky(boolean night) {
    String a = night ? "#0b1030" : "#6fa8ff", b = night ? "#2a3166" : "#bcd8ff";
    int ca = Px.c(a), cb = Px.c(b);
    for (int i = 0; i < 26; i++) {
      float k = i / 25F;
      this.g.r(0, i * 5, 320, 5, de.ulgu.fkreis.core.gfx.G.mix(ca, cb, k));
    }
    this.g.r(0, 130, 320, 50, cb);
    if (night) {
      for (int i = 0; i < 40; i++) {
        this.g.alpha = 0.4F + hash(i) * 0.6F;
        this.g.r(hash(i * 3) * 320, hash(i * 7) * 100, 1, 1, "#fff");
      }
      this.g.alpha = 1;
      this.g.r(262, 18, 12, 12, "#e8ecff");
    } else {
      this.g.r(262, 16, 14, 14, "#fff7c0");
      int[][] cl = {{30, 24, 40}, {130, 14, 30}, {200, 34, 44}};
      for (int[] c : cl) {
        this.g.r(c[0], c[1], c[2], 6, "#fff");
        this.g.r(c[0] + 6, c[1] - 4, c[2] - 14, 4, "#fff");
      }
    }
    for (int i = 0; i < 17; i++) {
      float h = 10 + hash(i + 3) * 22;
      this.g.r(i * 20, 130 - h, 20, h, night ? "#1d3a2a" : "#4f8a3a");
    }
  }

  private void ground() {
    // 4er-Raster statt 2er: sieht gleich aus, aber nur ein Viertel der Rechtecke
    for (int x = 0; x < 320; x += 4) {
      for (int k = 0; k < 13; k++) {
        float r = hash(x * 31 + k * 17);
        this.g.r(x, 130 + k * 4, 4, 4, k == 0 ? (r < 0.4F ? "#5d9b2f" : "#6cb33a")
            : (r < 0.3F ? "#6b4a2e" : r < 0.7F ? "#7d5638" : "#8e6443"));
      }
    }
  }

  private void dark() {
    int a = Px.c("#1d2340"), b = Px.c("#0d0f15");
    for (int i = 0; i < 36; i++) {
      this.g.r(0, i * 5, 320, 5, de.ulgu.fkreis.core.gfx.G.mix(a, b, i / 35F));
    }
  }

  private void planks(String w) {
    String[] c = WOOD.getOrDefault(w, WOOD.get("oak"));
    for (int y = 0; y < 180; y += 12) {
      for (int x = -((y / 12) % 2) * 16; x < 320; x += 32) {
        this.g.r(x, y, 32, 12, c[(int) (hash(x + y * 7) * 2)]);
        this.g.r(x, y + 11, 32, 1, c[2]);
        this.g.r(x + 31, y, 1, 12, c[2]);
      }
    }
  }

  private void fill(String css) {
    this.g.r(0, 0, 320, 180, css);
  }

  private void panel(float x, float y, float w, float h, String title) {
    this.g.r(x + 3, y + 3, w, h, "#0008");
    this.g.r(x, y, w, h, "#1c1f28");
    this.g.stroke(x, y, w, h, "#3a4152");
    this.g.r(x, y, w, 1, "#f2c94c");
    if (title != null) {
      this.g.ts(title, x + w / 2, y + 5, 9, "#f2c94c", 1);
    }
  }

  private void btn(float x, float y, float w, float h, String s, boolean on, boolean hot) {
    this.g.r(x, y, w, h, on ? "#f2c94c" : "#242836");
    this.g.r(x, y + h - 2, w, 2, on ? "#8a6a10" : "#11131a");
    if (hot) {
      this.g.stroke(x - 1, y - 1, w + 2, h + 2, "#fff");
    }
    this.g.tc(s, x + w / 2, y + h / 2 - 4, 8, on ? "#1a1400" : "#eef0f6");
  }

  private void horst(float x, float feet, float u, boolean wave) {
    this.g.r(x - 7 * u, feet - u * 0.6F, 14 * u, u * 1.2F, "#0004");
    this.g.skin(4, 20, 4, 12, x - 4 * u, feet - 12 * u, 4 * u, 12 * u);
    this.g.skin(20, 52, 4, 12, x, feet - 12 * u, 4 * u, 12 * u);
    if (wave) {
      this.g.push();
      this.g.translate(x - 6 * u, feet - 22 * u);
      this.g.rot((float) (Math.PI + Math.sin(this.tm / 180) * 0.4), 0, 0);
      this.g.skin(44, 20, 4, 12, -2 * u, -2 * u, 4 * u, 12 * u);
      this.g.pop();
    } else {
      this.g.skin(44, 20, 4, 12, x - 8 * u, feet - 24 * u, 4 * u, 12 * u);
    }
    this.g.skin(36, 52, 4, 12, x + 4 * u, feet - 24 * u, 4 * u, 12 * u);
    this.g.skin(20, 20, 8, 12, x - 4 * u, feet - 24 * u, 8 * u, 12 * u);
    this.g.skin(8, 8, 8, 8, x - 4 * u, feet - 32 * u, 8 * u, 8 * u);
    this.g.skin(40, 8, 8, 8, x - 4 * u, feet - 32 * u, 8 * u, 8 * u);
  }

  private void phead(float x, float y, float s, int seed) {
    String h = HAIR[seed % 6], k = SKIN[(seed >> 1) % 4];
    this.g.r(x, y, 8 * s, 8 * s, k);
    this.g.r(x, y, 8 * s, 2 * s, h);
    this.g.r(x, y + 2 * s, s, 2 * s, h);
    this.g.r(x + 7 * s, y + 2 * s, s, 2 * s, h);
    this.g.r(x + s, y + 4 * s, 2 * s, s, "#fff");
    this.g.r(x + 5 * s, y + 4 * s, 2 * s, s, "#fff");
    this.g.r(x + 2 * s, y + 4 * s, s, s, "#2a3a8a");
    this.g.r(x + 5 * s, y + 4 * s, s, s, "#2a3a8a");
    this.g.r(x + 3 * s, y + 6 * s, 2 * s, s, "#7a3a2a");
  }

  private void player(float x, float feet, float u, int seed, float alpha) {
    float old = this.g.alpha;
    this.g.alpha = alpha;
    String sk = SKIN[(seed >> 1) % 4];
    this.g.r(x - 4 * u, feet - 12 * u, 4 * u, 12 * u, "#2a3a7a");
    this.g.r(x, feet - 12 * u, 4 * u, 12 * u, "#24326b");
    this.g.r(x - 4 * u, feet - 24 * u, 8 * u, 12 * u, SHIRT[seed % 6]);
    this.g.r(x - 8 * u, feet - 24 * u, 4 * u, 12 * u, sk);
    this.g.r(x + 4 * u, feet - 24 * u, 4 * u, 12 * u, sk);
    this.phead(x - 4 * u, feet - 32 * u, u, seed);
    this.g.alpha = old;
  }

  private interface ColorAt {
    int at(int i);
  }

  private interface Extra {
    void draw(float x, float y);
  }

  private void tag(float x, float y, String name, int col, ColorAt fx, Extra extra) {
    float tw = Px.width(name, 8);
    float w = tw + 8 + (extra != null ? 12 : 0);
    this.g.r(x - w / 2, y, w, 11, "#0008");
    if (fx != null) {
      float xx = x - w / 2 + 4;
      for (int i = 0; i < name.length(); i++) {
        String ch = name.substring(i, i + 1);
        this.g.text(ch, xx, y + 1.5F, 8, fx.at(i), 0, false);
        xx += Px.width(ch, 8);
      }
    } else {
      this.g.text(name, x - w / 2 + 4, y + 1.5F, 8, col, 0, false);
    }
    if (extra != null) {
      extra.draw(x + w / 2 - 11, y + 1);
    }
  }

  private void tag(float x, float y, String name, String css) {
    this.tag(x, y, name, Px.c(css), null, null);
  }

  // Mob-Koepfe 8 x 8
  private static final String[][] MOB_MAPS = {
      {"gGgdggGg", "ggGggdgg", "gkkggkkg", "gkkggkkg", "gdgkkgGg", "ggkkkkgg", "gGkkkkgg", "ggkgdkgg"},
      {"pppppppp", "pPpppppP", "pppppppp", "wkppppkw", "ppnNNnpp", "ppnnnnpp", "pPppppPp", "pppppppp"},
      {"ssssssss", "sSssssSs", "ssssssss", "skksskks", "sssSSsss", "ssssssss", "skkkkkks", "ssssssss"},
      {"hhhhhhhh", "hzzhhzzh", "zzzzzzzz", "zkkzzkkz", "zzzZZzzz", "zzZzzZzz", "zzzzzzzz", "zZzzzzZz"},
      {"eeeeeeee", "eEeeeeEe", "eeeeeeee", "eeeeeeee", "MmmeeMmm", "eeeeeeee", "eeEeeEee", "eeeeeeee"},
      {"oOooooOo", "oooooooo", "okoooook", "oooooooo", "wwwkkwww", "wwwwwwww", "oooooooo", "OooooooO"},
      {"rAaaaaAr", "raaaaaar", "aaaaaaaa", "akaaaaka", "aaaaaaaa", "aaakkaaa", "aAaaaaAa", "aaaaaaaa"}};
  private static final String[] MOB_IDS = {"creeper", "pig", "skeleton", "zombie", "enderman", "fox", "axolotl"};
  private static final Map<Character, String>[] MOB_PAL = palettes();

  @SuppressWarnings("unchecked")
  private static Map<Character, String>[] palettes() {
    return new Map[] {
        Map.of('g', "#4caf50", 'G', "#7bd67f", 'd', "#2e7d32", 'k', "#111111"),
        Map.of('p', "#f0a5a2", 'P', "#e08f8c", 'n', "#c76a70", 'N', "#9e4e54", 'k', "#111111", 'w', "#ffffff"),
        Map.of('s', "#cfcfcf", 'S', "#a9a9a9", 'k', "#222222"),
        Map.of('z', "#4a8f4a", 'Z', "#3a7a3a", 'k', "#111111", 'h', "#2f5f2f"),
        Map.of('e', "#161616", 'E', "#222222", 'm', "#e07bff", 'M', "#b84ce0"),
        Map.of('o', "#e3822f", 'O', "#c56b21", 'w', "#f4efe6", 'k', "#111111"),
        Map.of('a', "#f5a6c8", 'A', "#e48ab0", 'k', "#222222", 'r', "#d8417e")};
  }

  private void mob(String name, float x, float y, float s, boolean holo) {
    int idx = java.util.Arrays.asList(MOB_IDS).indexOf(name);
    String[] m = MOB_MAPS[idx];
    for (int r = 0; r < 8; r++) {
      for (int c = 0; c < 8; c++) {
        this.g.r(x + c * s, y + r * s, s, s, MOB_PAL[idx].get(m[r].charAt(c)));
        if (holo) {
          this.g.r(x + c * s, y + r * s, s, s, Px.hsl((float) (c * 25 + r * 25 + this.tm / 8), 90, 60, 0.4F));
        }
      }
    }
    if (holo) {
      // Glanzstreifen, der ueber den Sticker wandert
      float sx = (float) ((this.tm / 6) % (16 * s)) - 4 * s;
      for (int r = 0; r < 8; r++) {
        float lx = sx - r * s / 2;
        float a = Math.max(x, lx), b = Math.min(x + 8 * s, lx + 2 * s);
        if (b > a) {
          this.g.r(a, y + r * s, b - a, s, "#ffffff70");
        }
      }
    }
  }

  private void sticker(float x, float y, float w, String name, boolean holo) {
    this.g.r(x + 2, y + 2, w, w + 12, "#0007");
    this.g.r(x, y, w, w + 12, "#f4efe6");
    this.g.r(x + 2, y + 2, w - 4, w - 4, "#d8d2c6");
    float s = (float) Math.floor((w - 8) / 8);
    this.mob(name, x + (w - 8 * s) / 2, y + (w - 8 * s) / 2, s, holo);
  }

  private void coin(float x, float y, float r, int i) {
    this.g.circle(x + 1, y + 1, r, "#0006");
    this.g.circle(x, y, r, COIN[i]);
    this.g.circle(x - r * 0.3F, y - r * 0.3F, r * 0.45F, "#ffffff55");
    this.g.ring(x, y, r * 0.72F + 0.5F, r * 0.72F - 0.5F, Px.c("#0005"));
    this.g.tc(String.valueOf(i + 1), x, y - r * 0.45F, Math.max(6, r * 0.9F), "#0009");
    if (i == 19) {
      for (int k = 0; k < 4; k++) {
        double a = this.tm / 400 + k * 1.57;
        this.g.r((float) (x + Math.cos(a) * (r + 3) - 1), (float) (y + Math.sin(a) * (r + 3) - 1), 2, 2, "#fff6a0");
      }
    }
  }

  private void holy(float x, float y, float r) {
    if (r <= 0) {
      return;
    }
    this.g.circle(x + 1, y + 1, r, "#0006");
    this.g.circle(x, y, r, "#f2c94c");
    this.g.circle(x - r * 0.3F, y - r * 0.3F, r * 0.4F, "#fff2a8");
    this.g.r(x - r * 0.15F, y - r * 0.6F, r * 0.3F, r * 1.2F, "#8a6a10");
    this.g.r(x - r * 0.45F, y - r * 0.3F, r * 0.9F, r * 0.28F, "#8a6a10");
  }

  private void cake(float x, float y, float s) {
    this.g.r(x, y + 4 * s, 8 * s, 4 * s, "#f4efe6");
    this.g.r(x, y + 3 * s, 8 * s, s, "#fff");
    this.g.r(x + s, y + 4 * s, s, s, "#d53a3a");
    this.g.r(x + 5 * s, y + 5 * s, s, s, "#d53a3a");
    this.g.r(x + 3 * s, y + s, s, 2 * s, "#e8e0c8");
    this.g.r(x + 3 * s, y, s, s, "#ffb030");
  }

  private void book(float x, float y, float w, float h, String c, String title) {
    this.g.r(x + 2, y + 2, w, h, "#0007");
    this.g.r(x, y, w, h, c);
    this.g.r(x, y, 2, h, "#0004");
    this.g.r(x + w - 1, y, 1, h, "#fff3");
    if (title != null && !title.isEmpty()) {
      this.g.push();
      this.g.translate(x + w / 2 + 3, y + h - 4);
      this.g.rot((float) (-Math.PI / 2), 0, 0);
      this.g.t(title, 0, 0, 7, "#fff");
      this.g.pop();
    }
  }

  private void cursor(float x, float y) {
    this.g.r(x, y, 1, 9, "#000");
    this.g.r(x + 1, y + 1, 1, 7, "#fff");
    this.g.r(x + 2, y + 2, 1, 5, "#fff");
    this.g.r(x + 3, y + 3, 1, 4, "#fff");
    this.g.r(x + 4, y + 4, 1, 2, "#fff");
    this.g.r(x + 5, y + 5, 1, 1, "#fff");
    this.g.r(x + 1, y + 8, 1, 1, "#000");
    this.g.r(x + 2, y + 7, 1, 1, "#000");
    this.g.r(x + 3, y + 7, 2, 1, "#000");
    this.g.r(x + 5, y + 6, 1, 1, "#000");
    this.g.r(x + 6, y + 5, 1, 1, "#000");
  }

  private float key(float x, float y, String s, boolean on) {
    float w = Math.max(14, Px.width(s, 8) + 8);
    this.g.r(x, y + 2, w, 13, "#11131a");
    float yy = on ? y + 2 : y;
    this.g.r(x, yy, w, 12, on ? "#f2c94c" : "#3a4152");
    this.g.tc(s, x + w / 2, yy + 2, 8, on ? "#1a1400" : "#fff");
    return w;
  }

  private void toast(float x, float y, float w, String title, String txt, Extra ico) {
    this.panel(x, y, w, 30, null);
    if (ico != null) {
      ico.draw(x + 6, y + 7);
    }
    this.g.ts(title, x + 26, y + 5, 8, "#f2c94c", 0);
    this.g.t(txt, x + 26, y + 16, 7, "#cfd3de");
  }

  private void sparkle(float x, float y, int n, String col) {
    for (int i = 0; i < n; i++) {
      double a = (this.tm / 600 + hash(i) * 6.28) % 1;
      float k = (float) Math.sin(a * Math.PI);
      if (k > 0.2F) {
        this.g.r(x + (hash(i * 3) - 0.5F) * 60, (float) (y + (hash(i * 5) - 0.5F) * 40 - a * 10), k * 2 + 1, k * 2 + 1,
            col == null ? "#fff6a0" : col);
      }
    }
  }

  private void wheel(float cx, float cy, float r, float rot, int glit) {
    this.g.circle(cx + 3, cy + 3, r + 4, "#0007");
    this.g.circle(cx, cy, r + 4, "#5a3d25");
    String[] cols = {"#e05a5a", "#f2c94c", "#5ab0e0", "#6fae46", "#b58cff"};
    for (int i = 0; i < 10; i++) {
      float a0 = (float) (rot - Math.PI / 2 + i * 0.6283 - 0.31415), a1 = a0 + 0.6283F;
      this.g.wedge(cx, cy, r, a0, a1, Px.c(i == glit ? "#fff2a8" : cols[i % 5]));
    }
    for (int i = 0; i < 10; i++) {
      float a0 = (float) (rot - Math.PI / 2 + i * 0.6283 - 0.31415), am = a0 + 0.31415F;
      this.g.push();
      this.g.translate((float) (cx + Math.cos(am) * r * 0.72), (float) (cy + Math.sin(am) * r * 0.72));
      this.g.rot((float) (am + Math.PI / 2), 0, 0);
      this.g.tc(String.valueOf(i + 1), 0, -5, 11, i == glit ? "#8a6a10" : "#1a1400");
      this.g.pop();
      if (i == glit) {
        int f = (int) (this.tm / 150);
        for (int k = 0; k < 6; k++) {
          float a = a0 + hash(k + f) * 0.6283F, d = r * (0.3F + hash(k * 7 + f) * 0.65F);
          this.g.r((float) (cx + Math.cos(a) * d), (float) (cy + Math.sin(a) * d), 2, 2, "#fff");
        }
      }
    }
    this.g.circle(cx, cy, 8, "#3a2614");
    this.g.pointer(cx, cy - r - 10, 14, 14, "#f2c94c");
  }

  private void chestBox(float x, float y, float open) {
    float w = 56;
    this.g.r(x - w / 2 + 3, y + 3, w, 34, "#0006");
    this.g.r(x - w / 2, y, w, 32, "#8a5a2a");
    this.g.r(x - w / 2, y, w, 2, "#5a3a1a");
    this.g.r(x - w / 2, y + 30, w, 2, "#4a2a10");
    for (int i = 0; i < 4; i++) {
      this.g.r(x - w / 2, y + 6 + i * 7, w, 1, "#7a4a20");
    }
    float lh = 16 * Math.max(0.05F, 1 - open * 1.6F);
    float top = y - 16 - open * 12;
    this.g.r(x - w / 2, top + 16 - lh, w, lh, "#9a6a32");
    this.g.r(x - w / 2, top + 16 - lh, w, 2, "#b8803c");
    if (open > 0.4F) {
      this.g.r(x - w / 2 + 2, y - 2, w - 4, 4, "#2a1a0a");
    }
    this.g.r(x - 3, y - 4 - open * 10, 6, 8, "#c0c6d4");
    this.g.r(x - 2, y - 2 - open * 10, 4, 3, "#555");
  }

  // ================================================================= Szenen

  private void welcome() {
    this.sky(false);
    this.ground();
    this.horst(160, 130, 2.6F, true);
    this.tag(160, 34, "Priester_Horst", "#f2c94c");
    this.sparkle(160, 70, 10, null);
  }

  private void overview() {
    this.dark();
    String[] it = {t("Steckbrief", "Profile"), t("Sammelbuch", "Sticker book"), t("Notizbuch", "Notebook"),
        t("Münzen", "Coins"), t("Kalender", "Calendar"), "Vanish", t("Tagebuch", "Diary"), "Blockmatch",
        t("Glücksrad", "Wheel"), "Shop", t("Name-Farbe", "Name colour"), "Lyrics"};
    for (int i = 0; i < 12; i++) {
      double a = i / 12.0 * 6.283 + this.tm / 4000;
      float x = (float) (160 + Math.cos(a) * 120), y = (float) (100 + Math.sin(a) * 54);
      float w = Px.width(it[i], 8) + 10;
      this.g.r(x - w / 2, y - 7, w, 14, i % 2 == 1 ? "#242836" : "#2c3348");
      this.g.tc(it[i], x, y - 4, 8, "#eef0f6");
    }
    this.horst(160, 128, 2, false);
    this.g.ts("Freundeskreis", 160, 4, 12, "#f2c94c", 1);
  }

  private void hub() {
    this.planks("dark_oak");
    this.panel(40, 14, 240, 154, "/fk");
    String[] lab = {t("Steckbrief", "My profile"), t("Sammelbuch", "Sticker book"), t("Notizbuch", "Notebook"),
        t("Kalender", "Calendar"), t("Münzen", "Coins"), t("Verbannte", "Banished"), t("Tagebuch", "Diary"),
        t("Einband", "Diary cover"), "Lyrics", "Blockmatch", t("Glücksrad", "Wheel"), t("Grotten-Shop", "Grotto Shop"),
        t("Name-Farbe", "Name colour")};
    String[] cols = {"#e0a040", "#5ab0e0", "#a07040", "#e05a7a", "#f2c94c", "#9a7a5a", "#8b4a2a", "#c09060",
        "#b58cff", "#ff8ab8", "#f2c94c", "#6fae46", "#e53935"};
    int hot = this.cyc(900) % 13;
    for (int i = 0; i < 13; i++) {
      float x = 50 + (i % 4) * 56, y = 32 + (i / 4) * 32;
      this.g.r(x, y, 52, 28, i == hot ? "#2c3348" : "#242836");
      this.g.r(x, y, 52, 2, cols[i]);
      this.g.r(x + 21, y + 5, 10, 10, cols[i]);
      this.g.tc(lab[i], x + 26, y + 17, 7, "#eef0f6");
      if (i == hot) {
        this.g.stroke(x - 1, y - 1, 54, 30, "#fff");
      }
    }
    this.cursor(50 + (hot % 4) * 56 + 34, 32 + (hot / 4) * 32 + 18);
  }

  private void ring() {
    this.sky(true);
    this.ground();
    this.player(160, 128, 2, 1, 1);
    String[] ent = {t("Steckbrief", "Profile"), t("Sticker schenken", "Give sticker"), t("Notizbuch", "Notebook"),
        t("Ausblenden", "Hide"), "Blockmatch", t("Sammelbuch", "Sticker book")};
    this.g.alpha = ease((this.tm % 5000) / 600);
    this.g.ring(160, 82, 70, 26, Px.c("#0009"));
    int hot = this.cyc(800) % 6;
    float ha = (float) (-Math.PI / 2 + hot / 6.0 * 6.283);
    this.g.wedge(160, 82, 70, ha - 0.52F, ha + 0.52F, Px.c("#f2c94c30"));
    for (int i = 0; i < 6; i++) {
      double a = -Math.PI / 2 + i / 6.0 * 6.283;
      float x = (float) (160 + Math.cos(a) * 48), y = (float) (82 + Math.sin(a) * 48);
      this.g.ts(ent[i], x, y - 4, 8, i == hot ? "#f2c94c" : "#fff", 1);
    }
    this.g.alpha = 1;
    this.tag(160, 4, "Kathix", "#fff");
    this.g.ts(t("Freundeskreis", "Friend circle"), 160, 166, 9, "#f2c94c", 1);
  }

  private void keys() {
    this.dark();
    this.panel(40, 26, 240, 128, t("Tasten selbst festlegen", "Set your own keys"));
    String[] n = {t("Steckbrief", "Profile"), t("Sammelbuch", "Sticker book"), t("Kalender", "Calendar"),
        t("Tagebuch", "Diary"), t("Schriftrolle", "Scroll")};
    String[][] ks = {{t("Strg", "Ctrl"), "P"}, {t("Strg", "Ctrl"), "B"}, {"K"}, {"Alt", "T"}, {"V"}};
    for (int i = 0; i < 5; i++) {
      float y = 48 + i * 20;
      this.g.t(n[i], 54, y + 2, 8, "#eef0f6");
      float x = 180;
      boolean on = this.cyc(1000) % 5 == i && (this.tm % 1000) > 300;
      for (int j = 0; j < ks[i].length; j++) {
        x += this.key(x, y, ks[i][j], on) + 4;
        if (j < ks[i].length - 1) {
          this.g.t("+", x, y + 2, 8, "#9aa1b4");
          x += 8;
        }
      }
    }
  }

  private void settings() {
    this.dark();
    this.panel(20, 10, 280, 160, "LabyMod › Addons › Freundeskreis");
    String[] rows = {t("Steckbrief teilen", "Share profile"),
        t("Andere dürfen mein Sammelbuch ansehen", "Others may view my sticker book"),
        t("Meine Farbe anderen zeigen", "Show my colour to others"), t("Blockmatch: Mitmachen", "Blockmatch: take part"),
        t("Geburtstags-Hinweise", "Birthday reminders"), t("Kuchen neben dem Namen", "Cake next to the name")};
    for (int i = 0; i < 6; i++) {
      float y = 30 + i * 22;
      boolean on = i >= 4;
      this.g.r(30, y, 260, 20, i % 2 == 1 ? "#20232e" : "#242836");
      this.g.t(rows[i], 38, y + 6, 8, "#eef0f6");
      this.g.r(250, y + 5, 26, 11, on ? "#3f5d2b" : "#2c3140");
      this.g.r(on ? 264 : 252, y + 7, 10, 7, on ? "#b6f08a" : "#8a90a0");
      if (i < 4 && this.cyc(700) % 2 == 1) {
        this.g.stroke(248, y + 3, 30, 15, "#f2c94c");
      }
    }
    this.g.ts(t("Teilen ist standardmäßig AUS", "Sharing is OFF by default"), 160, 163, 8, "#f2c94c", 1);
  }

  private void profile() {
    this.planks("oak");
    float p = ease((this.tm % 6000) / 700);
    float sc = 0.8F + 0.2F * p;
    this.g.push();
    this.g.translate(160, 90);
    this.g.scale(sc, sc);
    this.g.translate(-160, -90);
    this.g.r(52, 12, 216, 158, "#6b4a2e");
    this.g.r(56, 16, 208, 150, "#f4efe6");
    this.g.ts(t("Steckbrief", "Profile card"), 160, 20, 11, "#6b4a2e", 1);
    this.phead(66, 40, 6, 1);
    this.g.stroke(64, 38, 52, 52, "#6b4a2e");
    String[][] f = {{"Name", "Kathi"}, {t("Alter", "Age"), "—"}, {t("Geburtstag", "Birthday"), "14.03."},
        {t("Land", "Country"), t("Deutschland", "Germany")}, {t("Bundesland", "State"), "Hessen"}};
    for (int i = 0; i < 5; i++) {
      this.g.t(f[i][0], 126, 40 + i * 12, 7, "#8a6a3c");
      this.g.t(f[i][1], 184, 40 + i * 12, 8, "#3a2a1a");
    }
    this.g.t(t("Mob-Identität", "Mob identity"), 66, 98, 7, "#8a6a3c");
    this.mob("axolotl", 66, 108, 3, false);
    this.g.t("Axolotl", 94, 114, 8, "#3a2a1a");
    this.g.r(150, 104, 100, 12, "#e0d6b8");
    this.g.tc(t("Freund seit 2 J.", "Friends 2 yrs"), 200, 107, 7, "#5a4a2a");
    this.g.r(150, 120, 100, 12, "#e0d6b8");
    this.g.tc(t("Sticker getauscht", "Stickers swapped"), 200, 123, 7, "#5a4a2a");
    this.g.pop();
  }

  private void profileEdit() {
    this.dark();
    this.panel(20, 10, 280, 160, t("Einstellungen › Steckbrief", "Settings › Profile"));
    String typed = "axo".substring(0, Math.min(3, (int) ((this.tm % 5000) / 400)));
    String[] rows = {"Name", t("Alter", "Age"), t("Land", "Country"), t("Bundesland", "State")};
    String[] vals = {"Kathi", "", t("Deutschland", "Germany"), "Hessen"};
    for (int i = 0; i < 4; i++) {
      float y = 28 + i * 18;
      this.g.t(rows[i], 32, y + 3, 8, "#eef0f6");
      this.g.r(140, y, 110, 14, "#11131a");
      this.g.t(vals[i], 144, y + 3, 8, "#cfd3de");
    }
    this.g.t(t("Mob-Identifizierung", "Mob identity"), 32, 104, 8, "#eef0f6");
    this.g.r(140, 101, 110, 14, "#11131a");
    this.g.t(typed + (this.tm % 800 < 400 ? "_" : ""), 144, 104, 8, "#fff");
    if (typed.length() >= 2) {
      this.g.r(140, 116, 110, 24, "#242836");
      this.mob("axolotl", 144, 120, 2, false);
      this.g.t("Axolotl", 166, 123, 8, "#f2c94c");
    }
    this.g.t(t("Holzrahmen", "Wood frame"), 32, 148, 8, "#eef0f6");
    String[] ws = {"oak", "birch", "spruce", "cherry", "dark_oak"};
    for (int i = 0; i < 5; i++) {
      this.g.r(140 + i * 20, 145, 16, 14, WOOD.get(ws[i])[0]);
      if (i == this.cyc(1200) % 5) {
        this.g.stroke(139 + i * 20, 144, 18, 16, "#f2c94c");
      }
    }
  }

  private void profileView() {
    this.sky(false);
    this.ground();
    this.player(110, 128, 2, 0, 1);
    this.player(210, 128, 2, 1, 1);
    this.tag(110, 50, t("Du", "You"), "#fff");
    this.tag(210, 50, "Kathix", "#fff");
    float p = this.ph(5000);
    if (p > 0.25F) {
      float k = ease((p - 0.25F) * 4);
      this.panel(180, 60, 130 * k, 60 * k, null);
      if (k > 0.9F) {
        this.g.t(t("Steckbrief: Kathix", "Profile: Kathix"), 186, 66, 8, "#f2c94c");
        this.phead(188, 80, 3, 1);
        this.g.t(t("Geb. 14.03.", "Bday 14.03."), 218, 80, 7, "#cfd3de");
        this.g.t(t("Freund seit 2 J.", "Friends 2 yrs"), 218, 92, 7, "#cfd3de");
        this.mob("axolotl", 218, 103, 1.5F, false);
      }
    }
    if (p < 0.3F) {
      this.cursor(206, 96);
    }
  }

  private void stickerGive() {
    this.sky(false);
    this.ground();
    this.player(90, 128, 2, 0, 1);
    this.player(230, 128, 2, 1, 1);
    this.tag(90, 50, t("Du", "You"), "#fff");
    this.tag(230, 50, "Kathix", "#fff");
    float p = this.ph(3200), k = ease(p * 1.4F);
    float x = 90 + 140 * k, y = (float) (60 - Math.sin(k * Math.PI) * 36);
    if (p < 0.8F) {
      this.g.push();
      this.g.translate(x, y);
      this.g.rot(k * 6.28F, 0, 0);
      this.g.r(-12, -14, 24, 28, "#f4efe6");
      this.phead(-8, -10, 2, 0);
      this.g.pop();
    } else {
      this.sparkle(230, 60, 12, null);
      this.g.ts(t("Neuer Sticker!", "New sticker!"), 230, 30, 9, "#f2c94c", 1);
    }
  }

  private void stickerBook() {
    this.planks("spruce");
    this.g.r(30, 14, 260, 154, "#5a3d25");
    this.g.r(34, 18, 124, 146, "#f4efe6");
    this.g.r(162, 18, 124, 146, "#efe8da");
    this.g.r(158, 18, 4, 146, "#c9bfa8");
    this.g.tc(t("Sammelbuch", "Sticker book"), 96, 22, 10, "#6b4a2e");
    this.g.tc(t("7 Sticker gesammelt", "7 stickers collected"), 224, 24, 8, "#6b4a2e");
    for (int i = 0; i < 6; i++) {
      float x = 46 + (i % 3) * 36, y = 40 + (i / 3) * 56;
      this.g.r(x + 1, y + 1, 30, 40, "#0003");
      this.g.r(x, y, 30, 40, "#fff");
      this.phead(x + 5, y + 4, 2.5F, i);
      this.g.tc(NAMES[i], x + 15, y + 29, 6, "#5a4a3a");
    }
    int h = this.cyc(1200) % 6;
    this.g.tc(t("Geschenkt am ", "Given on ") + "0" + (h + 1) + ".11.", 96, 150, 7, "#8a6a3c");
    this.sticker(176, 40, 40, "creeper", false);
    this.sticker(230, 40, 40, "pig", false);
    this.sticker(176, 98, 40, "fox", true);
    this.sticker(230, 98, 40, "axolotl", false);
  }

  private void stickerMob() {
    this.dark();
    String[] nm = {t("einfach", "basic"), t("besser", "better"), t("extrem gut", "great"), t("extrem selten", "ultra rare")};
    String[] pr = {"25", "50", "75", "100"};
    String[] ms = {"pig", "zombie", "fox", "enderman"};
    for (int i = 0; i < 4; i++) {
      float x = 30 + i * 68;
      this.sticker(x, 8, 52, ms[i], false);
      this.g.tc(nm[i], x + 26, 74, 7, "#cfd3de");
      this.holy(x + 18, 90, 4);
      this.g.t(pr[i], x + 24, 86, 8, "#f2c94c");
    }
    this.sticker(140, 100, 40, "creeper", true);
    this.g.ts(t("Holo-Sticker = doppelter Preis", "Holo sticker = double price"), 160, 158, 8, "#f2c94c", 1);
    this.sparkle(160, 120, 8, null);
  }

  private void shelf() {
    String[] ws = {"oak", "spruce", "cherry", "dark_oak"};
    this.planks(ws[this.cyc(2500) % 4]);
    String[] cs = {"#8b2a2a", "#2a5a8b", "#2a8b4a", "#8b7a2a", "#6a2a8b", "#8b4a2a"};
    for (int s = 0; s < 3; s++) {
      float y = 30 + s * 48;
      this.g.r(20, y + 40, 280, 6, "#3a2614");
      for (int b = 0; b < 12; b++) {
        float h = 28 + hash(b + s * 12) * 10;
        this.book(26 + b * 22, y + 40 - h, 18, h, cs[(b + s) % 6], s == 0 && b < 6 ? NAMES[b] : "");
      }
    }
    int hb = this.cyc(900) % 6;
    this.g.stroke(25 + hb * 22, 30, 20, 41, "#f2c94c");
  }

  private void notes() {
    this.planks("birch");
    this.panel(30, 10, 260, 160, t("Notizen · Kathix", "Notes · Kathix"));
    String[] n = {t("Mag Axolotl", "Loves axolotls"), t("Geb. 14.03.", "Bday 14.03."),
        t("Spielt gern Bedwars", "Likes Bedwars"), t("Schuldet mir 3 Dias", "Owes me 3 diamonds")};
    String[] col = {"#fff59d", "#b3e5fc", "#c8e6c9", "#f8bbd0"};
    float p = this.ph(4500);
    for (int i = 0; i < 4; i++) {
      float x = 44 + (i % 2) * 120, y = 32 + (i / 2) * 52, w = 104, h = 44;
      if (i == 3 && p > 0.35F) {
        float k = ease((p - 0.35F) * 3);
        x = x + (230 - x) * k;
        y = y + (132 - y) * k;
        w = 104 - 70 * k;
        h = 44 - 28 * k;
        if (p > 0.7F) {
          continue;
        }
      }
      this.g.r(x + 2, y + 2, w, h, "#0005");
      this.g.r(x, y, w, h, col[i]);
      if (w > 60) {
        this.g.t(n[i], x + 6, y + 8, 8, "#3a2a1a");
      }
    }
    this.g.r(232, 134, 20, 24, "#5a6270");
    this.g.r(229, 131, 26, 4, "#7a8290");
    if (p > 0.35F && p < 0.7F) {
      this.cursor(250, 150);
    }
    this.g.r(40, 140, 60, 18, "#f2c94c");
    this.g.tc("+ " + t("Notiz", "Note"), 70, 145, 8, "#1a1400");
  }

  private void coinName() {
    this.sky(false);
    this.ground();
    this.player(160, 128, 2.4F, 2, 1);
    int i = this.cyc(700) % 20;
    this.tag(160, 40, "Mafuyu", Px.c("#fff"), null, (x, y) -> this.coin(x + 4, y + 4, 4.5F, i));
    String yrs = String.valueOf(i * 0.5).replace(".0", "");
    this.g.ts(t("Freund seit " + yrs.replace(".", ",") + (i == 2 ? " Jahr" : " Jahren"),
        "Friends for " + yrs + (i == 2 ? " year" : " years")), 160, 20, 9, "#f2c94c", 1);
  }

  private void coinGallery() {
    this.dark();
    this.g.ts(t("Alle 20 Münzen", "All 20 coins"), 160, 8, 10, "#f2c94c", 1);
    for (int i = 0; i < 20; i++) {
      float x = 40 + (i % 5) * 60, y = 40 + (i / 5) * 36;
      float b = i == 19 ? (float) (1 + Math.sin(this.tm / 300) * 0.08) : 1;
      this.coin(x, y, 10 * b, i);
      int m = i * 6;
      String lab = i == 0 ? t("sofort", "instantly") : m < 12 ? m + t(" Mon.", " mo")
          : (this.g.de ? String.valueOf(m / 12.0).replace(".0", "").replace(".", ",") + " J." : String.valueOf(m / 12.0).replace(".0", "") + " yrs");
      this.g.tc(lab, x, y + 12, 7, "#9aa1b4");
    }
    this.g.tc(t("Legendär", "Legendary"), 280, 160, 7, "#ffd700");
  }

  private void calBirthday() {
    this.dark();
    this.panel(40, 30, 240, 110, t("Dein Geburtstag", "Your birthday"));
    String s = "14.03.".substring(0, Math.min(6, (int) ((this.tm % 5000) / 350)));
    this.g.r(100, 60, 120, 20, "#11131a");
    this.g.t(s + (this.tm % 800 < 400 ? "_" : ""), 108, 65, 10, "#fff");
    this.g.tc(t("Format: TT.MM.", "Format: DD.MM."), 160, 86, 8, "#9aa1b4");
    float p = this.ph(5000);
    if (p > 0.5F) {
      int m = Math.max(0, 10 - (int) ((p - 0.5F) * 20));
      this.g.tc(t("Noch " + m + " Min. zum Korrigieren", m + " min left to fix it"), 160, 104, 8, "#f2c94c");
      this.g.tc(t("danach nur alle 30 Tage", "then only every 30 days"), 160, 118, 8, "#9aa1b4");
    }
  }

  private void calMonth() {
    this.planks("cherry");
    this.panel(30, 8, 260, 166, t("März", "March"));
    String[] wd = this.g.de ? new String[] {"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"}
        : new String[] {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
    for (int i = 0; i < 7; i++) {
      this.g.tc(wd[i], 52 + i * 36, 24, 7, "#9aa1b4");
    }
    for (int d = 1; d <= 31; d++) {
      int c = (d + 5) % 7, r = (d + 5) / 7;
      float x = 36 + c * 36, y = 34 + r * 22;
      this.g.r(x, y, 32, 19, d == 14 ? "#3a2a40" : "#242836");
      this.g.t(String.valueOf(d), x + 3, y + 2, 7, "#eef0f6");
      if (d == 14) {
        this.cake(x + 16, y + 4, 1.6F);
        if (this.cyc(500) % 2 == 1) {
          this.g.stroke(x, y, 32, 19, "#f2c94c");
        }
      }
      if (d == 22) {
        this.phead(x + 18, y + 6, 1.4F, 3);
      }
    }
    this.g.ts("Kathix · 14.03.", 160, 160, 8, "#f2c94c", 1);
  }

  private void calHud() {
    this.sky(false);
    this.ground();
    this.player(160, 128, 2, 3, 1);
    this.tag(160, 58, "Selina", Px.c("#fff"), null, (x, y) -> this.cake(x + 1, y + 1, 1.1F));
    this.panel(8, 8, 104, 32, null);
    this.g.t(t("Nächster Geburtstag", "Next birthday"), 14, 13, 7, "#f2c94c");
    this.phead(14, 24, 1.4F, 1);
    this.g.t(t("Kathix · in 3 Tagen", "Kathix · in 3 days"), 28, 25, 7, "#fff");
    if (this.cyc(3000) % 2 == 1) {
      this.toast(176, 8, 138, t("Geburtstag!", "Birthday!"), t("Selina hat heute Geburtstag", "It's Selina's birthday"),
          (x, y) -> this.cake(x, y, 1.6F));
    }
  }

  private void vanish() {
    this.sky(false);
    this.ground();
    this.player(100, 128, 2, 0, 1);
    float p = this.ph(5000);
    float a = p < 0.3F ? 1 : p < 0.55F ? 1 - ease((p - 0.3F) * 4) : p < 0.85F ? 0 : ease((p - 0.85F) * 6.6F);
    this.player(220, 128, 2, 4, a);
    this.tag(100, 50, t("Du", "You"), "#fff");
    if (a > 0.05F) {
      this.g.alpha = a;
      this.tag(220, 50, t("Nervensäge", "Pest"), "#fff");
      this.g.alpha = 1;
    }
    if (p > 0.3F && p < 0.6F) {
      float k = (p - 0.3F) * 4;
      for (int i = 0; i < 18; i++) {
        this.g.r(220 + (hash(i) - 0.5F) * 30, 128 - hash(i * 7) * 60 - k * 20, 2, 2, Px.rgba(200, 200, 220, 1 - k));
      }
    }
    if (p > 0.1F && p < 0.3F) {
      this.panel(176, 30, 90, 20, null);
      this.g.tc(t("Ausblenden", "Hide"), 221, 36, 8, "#f2c94c");
    }
    if (p > 0.55F && p < 0.85F) {
      this.g.ts(t("nur für dich unsichtbar", "invisible only for you"), 220, 90, 8, "#f2c94c", 1);
    }
  }

  private void scroll() {
    this.planks("dark_oak");
    this.g.r(70, 10, 180, 8, "#c9a96e");
    this.g.r(66, 8, 188, 12, "#8a6a3c");
    this.g.r(70, 18, 180, 140, "#ecdcb0");
    this.g.r(66, 156, 188, 12, "#8a6a3c");
    this.g.tc(t("Die Verbannten", "The Banished"), 160, 24, 11, "#6b3a1a");
    String[] names = {"Nervensäge", "Spammer99", "xX_Griefer", "LautesKind"};
    int gone = (int) ((this.tm % 6000) / 1500);
    for (int i = 0; i < 4; i++) {
      float y = 48 + i * 22;
      if (i == 1 && gone >= 2) {
        continue;
      }
      this.g.r(84, y, 152, 18, i == 1 && gone == 1 ? "#d8c690" : "#e6d4a4");
      this.g.t(names[i], 94, y + 4, 8, "#3a2a1a");
      this.g.circle(222, y + 9, 6, "#a8322a");
      this.g.r(221, y + 8, 2, 2, "#f2c94c");
    }
    if (gone == 1) {
      this.cursor(224, 82);
    }
    if (gone == 2) {
      this.g.tc(t("Spammer99 zurückgeholt", "Spammer99 restored"), 160, 140, 8, "#2a6a2a");
    }
  }

  private void diaryOpen() {
    this.planks("spruce");
    float p = ease((this.tm % 5000) / 1200);
    this.g.r(60, 20, 200, 140, "#0005");
    this.g.r(160, 18, 100, 140, "#efe6d2");
    if (p < 0.5F) {
      float w = 100 * (1 - 2 * p);
      this.g.r(160, 18, w, 140, "#6b2a1a");
      this.g.r(160 + 4 * (1 - 2 * p), 22, Math.max(0, w - 8 * (1 - 2 * p)), 132, "#7a3020");
    } else {
      float k = 2 * p - 1;
      this.g.r(160 - 100 * k, 18, 100 * k, 140, "#7a3020");
      this.g.r(160 - 100 * k + 2, 18, Math.max(0, 100 * k - 2), 140, "#efe6d2");
    }
    this.g.r(158, 18, 4, 140, "#c9bfa8");
    if (p < 0.2F) {
      this.g.ts(t("Tagebuch", "Diary"), 210, 70, 11, "#f2c94c", 1);
    }
    if (p > 0.9F) {
      this.g.tc(t("Dieses Tagebuch gehört", "This diary belongs to"), 110, 50, 7, "#8a6a3c");
      this.g.tc("Priester_Horst", 110, 64, 9, "#3a2a1a");
      this.g.tc(t("begonnen am 01.11.2026", "started on 01.11.2026"), 110, 82, 7, "#8a6a3c");
      this.g.tc(t("Montag, 2. Dezember", "Monday, 2 December"), 210, 30, 8, "#6b2a1a");
      this.g.t(t("Liebes Tagebuch …", "Dear diary …"), 172, 48, 8, "#9a8a7a");
    }
  }

  private void diaryPage() {
    this.planks("spruce");
    this.g.r(40, 14, 240, 152, "#efe6d2");
    this.g.r(158, 14, 4, 152, "#c9bfa8");
    this.g.tc(t("2. Dezember · 18:42 Uhr", "2 December · 6:42 pm"), 100, 22, 8, "#6b2a1a");
    String full = t("Heute haben Kathix und ich eine Höhle voller Axolotl gefunden. Morgen bauen wir ein Aquarium!",
        "Today Kathix and I found a cave full of axolotls. Tomorrow we build an aquarium!");
    int n = Math.min(full.length(), (int) ((this.tm % 7000) / 60));
    String s = full.substring(0, n);
    StringBuilder line = new StringBuilder();
    float y = 38;
    for (String w : s.split(" ")) {
      if (line.length() + w.length() > 22) {
        this.g.t(line.toString(), 48, y, 8, "#3a2a1a");
        y += 12;
        line.setLength(0);
      }
      line.append(w).append(' ');
    }
    this.g.t(line + (this.tm % 800 < 400 ? "|" : ""), 48, y, 8, "#3a2a1a");
    this.g.tc(t("Seite 1 von 1", "Page 1 of 1"), 220, 150, 7, "#8a6a3c");
    this.g.r(176, 40, 90, 16, "#e0d6c0");
    this.g.tc(t("Kopieren", "Copy"), 221, 44, 7, "#5a4a3a");
    this.g.r(176, 60, 90, 16, "#e0d6c0");
    this.g.tc(t("Einfügen (nur heute)", "Paste (today only)"), 221, 64, 7, "#5a4a3a");
    this.g.r(176, 90, 90, 40, "#e8dfc9");
    this.g.tc(t("Gestern", "Yesterday"), 221, 94, 7, "#8a6a3c");
    this.g.tc(t("nur lesen", "read only"), 221, 110, 7, "#9a8a7a");
  }

  private void diaryCover() {
    this.planks("birch");
    String[][] covers = {{"#6b2a1a", "#f2c94c"}, {"#2a3a6b", "#d0d0d0"}, {"#2a5a2a", "#f2c94c"}, {"#f4f4f4", "#d0d0d0"},
        {"#e05a9a", "#f4f4f4"}, {"#3ac8d8", "#f2c94c"}};
    String[] cv = covers[this.cyc(1100) % 6];
    this.g.r(112, 22, 96, 136, "#0005");
    this.g.r(108, 18, 96, 136, cv[0]);
    this.g.r(108, 18, 6, 136, "#0003");
    this.g.dashed(114, 22, 86, 128, cv[1]);
    this.g.ts(t("Tagebuch", "Diary"), 156, 70, 11, cv[1], 1);
    String[] dye = {"#f9fffe", "#9d9d97", "#474f52", "#1d1d21", "#835432", "#b02e26", "#f9801d", "#fed83d", "#80c71f",
        "#5e7c16", "#169c9c", "#3ab3da", "#3c44aa", "#8932b8", "#c74ebd", "#f38baa"};
    for (int k = 0; k < 16; k++) {
      this.g.r(226 + (k % 4) * 18, 30 + (k / 4) * 18, 14, 14, dye[k]);
    }
    this.g.tc(t("16 Farbstoffe", "16 dyes"), 262, 104, 7, "#3a2a1a");
    this.g.tc(t("Naht: Gold / Silber", "Stitch: gold / silver"), 58, 130, 7, "#3a2a1a");
  }

  private void diaryRemind() {
    this.sky(true);
    this.ground();
    this.player(160, 128, 2, 0, 1);
    if (this.cyc(3500) % 2 == 0) {
      this.toast(40, 10, 240, t("Tagebuch", "Diary"),
          t("Du hast heute noch kein Tagebuch geschrieben.", "You haven't written in your diary today."),
          (x, y) -> this.book(x, y, 12, 15, "#6b2a1a", null));
    } else {
      this.panel(60, 30, 200, 90, t("Moment noch", "Hold on"));
      this.g.tc(t("Möchtest du vorher noch einen", "Do you want to write a diary"), 160, 52, 8, "#eef0f6");
      this.g.tc(t("Tagebucheintrag machen?", "entry before you go?"), 160, 63, 8, "#eef0f6");
      this.btn(72, 84, 56, 16, t("Ja", "Yes"), true, false);
      this.btn(132, 84, 56, 16, t("Später", "Later"), false, false);
      this.btn(192, 84, 56, 16, t("Nie", "Never"), false, false);
    }
  }

  private void diaryShare() {
    this.dark();
    this.panel(40, 16, 240, 148, t("Tagebuch teilen", "Share diary"));
    String code = "K7P2-QX9M-4RTA";
    int n = Math.min(code.length(), (int) ((this.tm % 6000) / 250));
    this.g.r(80, 44, 160, 24, "#11131a");
    this.g.tc(code.substring(0, n), 160, 51, 11, "#f2c94c");
    this.btn(60, 80, 90, 18, t("Code kopieren", "Copy code"), true, false);
    this.btn(170, 80, 90, 18, t("Teilen beenden", "Stop sharing"), false, false);
    this.g.tc(t("Freund trägt den Code in den", "Your friend enters the code in the"), 160, 110, 8, "#cfd3de");
    this.g.tc(t("Einstellungen ein → nur lesen", "settings → read only"), 160, 121, 8, "#cfd3de");
    this.g.tc(t("beide müssen auf demselben Server sein", "both must be on the same server"), 160, 140, 7, "#9aa1b4");
  }

  private void matchQ() {
    String[] th = {"#ffd6e8", "#cdeeff", "#d4f5e4", "#e6dcff"};
    this.fill(th[this.cyc(3000) % 4]);
    this.panel(30, 12, 260, 156, "Blockmatch");
    this.g.tc(t("Frage 37 von 100 · Ehrlichkeit und Vertrauen", "Question 37 of 100 · Honesty and trust"), 160, 26, 7, "#9aa1b4");
    this.g.tc(t("Ein Freund hat dein Haus aus Versehen", "A friend accidentally burned"), 160, 44, 9, "#fff");
    this.g.tc(t("abgefackelt. Was machst du?", "down your house. What do you do?"), 160, 56, 9, "#fff");
    String[] a = {t("Lachen und neu bauen", "Laugh and rebuild"), t("Erst mal sauer sein", "Be annoyed first"),
        t("Zusammen neu bauen", "Rebuild together"), t("Rache!", "Revenge!")};
    int pick = this.cyc(900) % 4;
    for (int i = 0; i < 4; i++) {
      this.btn(60, 74 + i * 20, 200, 16, a[i], i == pick && (this.tm % 3600) > 2700, i == pick);
    }
    this.g.r(40, 160, 240 * 0.37F, 3, "#f2c94c");
  }

  private void matchRes() {
    this.dark();
    this.panel(30, 10, 260, 160, t("Wer tickt wie du?", "Who thinks like you?"));
    String[] n = {"Kathix", "Mafuyu", "Selina", "Steve"};
    int[] v = {91, 78, 64, 41};
    float k = ease((this.tm % 5000) / 1500);
    for (int i = 0; i < 4; i++) {
      float y = 34 + i * 30;
      this.phead(42, y, 2, i == 3 ? 5 : i);
      this.g.t(n[i], 64, y + 1, 8, "#fff");
      this.g.r(64, y + 11, 190, 6, "#2c3140");
      this.g.r(64, y + 11, 190 * v[i] / 100F * k, 6, i == 0 ? "#f2c94c" : "#6fae46");
      this.g.t(Math.round(v[i] * k) + "%", 262, y + 8, 8, "#f2c94c");
    }
    if (k > 0.99F) {
      this.sparkle(110, 40, 8, null);
    }
  }

  private void matchTheme() {
    String[][] th = {{"#ffd6e8", "Rosa", "Pink"}, {"#cdeeff", "Hellblau", "Light blue"}, {"#d4f5e4", "Mint", "Mint"},
        {"#e6dcff", "Flieder", "Lilac"}, {"wood", "Klassisch", "Classic"}};
    String[] c = th[this.cyc(1400) % 5];
    if (c[0].equals("wood")) {
      this.planks("cherry");
    } else {
      this.fill(c[0]);
    }
    this.panel(60, 40, 200, 100, "Blockmatch");
    this.g.ts(this.g.de ? c[1] : c[2], 160, 70, 12, "#f2c94c", 1);
    this.g.tc(t("♪ Musik an · Lautstärke 60 %", "♪ Music on · volume 60 %"), 160, 100, 8, "#cfd3de");
  }

  private void holyScene() {
    this.dark();
    for (int i = 0; i < 14; i++) {
      float y = (float) ((this.tm / 12 + hash(i) * 180) % 220) - 20;
      this.holy(20 + hash(i * 3) * 280, y, 5 + hash(i * 5) * 4);
    }
    this.panel(80, 60, 160, 60, null);
    this.holy(110, 90, 12);
    this.g.ts("Holy-Coins", 190, 78, 11, "#f2c94c", 1);
    this.g.tc(t("nur im Addon", "addon only"), 190, 96, 8, "#cfd3de");
  }

  private void spin() {
    this.planks("oak");
    float p = this.ph(6500), sp = p < 0.7F ? ease(p / 0.7F) : 1;
    float rot = -(float) (sp * (6.283 * 5 + 6 / 10.0 * 6.283));
    this.wheel(160, 92, 70, rot, -1);
    if (p > 0.72F) {
      float k = back((p - 0.72F) * 5);
      this.g.r(0, 70, 320, 44, "#0009");
      this.g.push();
      this.g.translate(160, 92);
      this.g.scale(k, k);
      this.holy(-24, 0, 10);
      this.g.ts("+7", 8, -10, 18, "#f2c94c", 1);
      this.g.pop();
    }
    if (p > 0.9F) {
      this.g.ts(t("Morgen darfst du wieder drehen.", "Spin again tomorrow."), 160, 166, 8, "#fff", 1);
    }
  }

  private void glitter() {
    this.planks("oak");
    this.wheel(160, 92, 70, -3 / 10F * 6.283F, 3);
    if (this.ph(4000) > 0.5F) {
      this.g.r(0, 56, 320, 74, "#000c");
      this.holy(110, 92, 10);
      this.g.ts("+4", 126, 82, 14, "#f2c94c", 0);
      this.sticker(186, 62, 36, "enderman", true);
      this.g.ts("+ Holo-Sticker", 204, 114, 8, "#fff", 1);
    }
  }

  private void lootRemind() {
    this.sky(false);
    this.ground();
    this.player(160, 128, 2, 2, 1);
    this.toast(80, 10, 170, t("Glücksrad", "Wheel of fortune"), t("Dein Glücksrad ist bereit! /fk", "Your wheel is ready! /fk"),
        (x, y) -> this.holy(x + 7, y + 7, 6));
    String[] ws = {"oak", "jungle", "cherry", "warped"};
    String[] c = WOOD.get(ws[this.cyc(1500) % 4]);
    this.g.r(110, 60, 100, 50, "#0006");
    for (int y = 0; y < 46; y += 6) {
      this.g.r(112, 62 + y, 96, Math.min(6, 46 - y), c[(y / 6) % 2]);
      this.g.r(112, 62 + y + 5, 96, 1, c[2]);
    }
    this.g.tc(t("Hintergrund wählbar", "Background selectable"), 160, 114, 7, "#fff");
  }

  private void shop() {
    this.fill("#1a1410");
    for (int i = 0; i < 60; i++) {
      this.g.r(hash(i) * 320, hash(i * 3) * 180, 6, 6, hash(i * 5) < 0.5F ? "#2a221a" : "#231c15");
    }
    for (int i = 0; i < 6; i++) {
      float a = (float) (0.5 + 0.5 * Math.sin(this.tm / 500 + i));
      this.g.r(20 + i * 55, 6, 3, 3, Px.rgba(255, 180, 60, a));
    }
    this.g.ts(t("Grotten-Shop", "Grotto Shop"), 160, 10, 12, "#f2c94c", 1);
    this.g.tc(t("Neue Sachen in 7 Std.", "New items in 7 h"), 160, 26, 7, "#cfd3de");
    String[] kind = {"s", "h", "w", "w", "c", "f"};
    String[] val = {"pig", "fox", "cherry", "warped", "#3ab3da", ""};
    int[] pr = {50, 100, 25, 30, 15, 130};
    String[] glow = {"#ffffff20", "#5ab0ff60", "#c07bff80"};
    for (int i = 0; i < 6; i++) {
      float x = 22 + (i % 3) * 96, y = 40 + (i / 3) * 68;
      int r = kind[i].equals("h") || kind[i].equals("f") ? 2 : pr[i] >= 25 ? 1 : 0;
      float lift = (float) Math.sin(this.tm / 400 + i) * 1.5F;
      this.g.r(x, y + 50, 84, 8, "#3a2c20");
      this.g.circle(x + 42, y + 28, (float) (24 + Math.sin(this.tm / 300 + i) * 2), glow[r]);
      switch (kind[i]) {
        case "s", "h" -> this.mob(val[i], x + 30, y + 14 + lift, 3, kind[i].equals("h"));
        case "w" -> {
          String[] wc = WOOD.get(val[i]);
          this.g.r(x + 28, y + 14 + lift, 28, 28, wc[0]);
          for (int j = 0; j < 4; j++) {
            this.g.r(x + 28, y + 20 + j * 7 + lift, 28, 1, wc[2]);
          }
        }
        default -> {
          this.g.r(x + 31, y + 16 + lift, 22, 24, "#9aa1b4");
          int top = kind[i].equals("c") ? Px.c(val[i]) : Px.hsl((float) (this.tm / 5 % 360), 90, 60, 1);
          this.g.r(x + 33, y + 16 + lift, 18, 6, top);
          this.g.r(x + 29, y + 14 + lift, 26, 3, "#c0c6d4");
        }
      }
      this.g.r(x + 20, y + 44, 44, 11, "#f2c94c");
      this.g.tc(String.valueOf(pr[i]), x + 48, y + 45, 8, "#1a1400");
      this.holy(x + 30, y + 49, 4);
    }
  }

  private void prices() {
    this.dark();
    this.panel(16, 8, 288, 166, t("Was kostet was?", "What costs what?"));
    String[][] rows = this.g.de
        ? new String[][] {{"Mob-Sticker", "25 / 50 / 75 / 100"}, {"Holo-Sticker", "doppelter Preis"}, {"Hölzer", "10 – 30"},
            {"Farbeimer (einfarbig)", "10 – 30"}, {"Effekt-Eimer (animiert)", "40 – 300"}, {"Eiche & Birke", "gratis"},
            {"6 Grundfarben", "gratis"}}
        : new String[][] {{"Mob sticker", "25 / 50 / 75 / 100"}, {"Holo sticker", "double price"}, {"Woods", "10 – 30"},
            {"Colour bucket", "10 – 30"}, {"Effect bucket (animated)", "40 – 300"}, {"Oak & birch", "free"},
            {"6 base colours", "free"}};
    for (int i = 0; i < rows.length; i++) {
      float y = 28 + i * 20;
      this.g.r(26, y, 268, 17, i % 2 == 1 ? "#20232e" : "#242836");
      this.g.t(rows[i][0], 34, y + 4, 8, "#eef0f6");
      this.g.text(rows[i][1], 286, y + 4, 8, "#f2c94c", 2, false);
    }
  }

  private void woods() {
    this.dark();
    String[] deN = {"Eiche", "Birke", "Fichte", "Schwarzeiche", "Tropenholz", "Akazie", "Mangrove", "Kirsche", "Bambus",
        "Karmesin", "Wirrholz", "Blasseiche"};
    String[] enN = {"oak", "birch", "spruce", "dark oak", "jungle", "acacia", "mangrove", "cherry", "bamboo", "crimson",
        "warped", "pale oak"};
    int[] pr = {0, 0, 30, 10, 20, 20, 25, 25, 30, 30, 30, 30};
    int hot = this.cyc(900) % 12;
    for (int i = 0; i < 12; i++) {
      float x = 14 + (i % 6) * 50, y = 20 + (i / 6) * 76;
      String[] c = WOOD.get(WOOD_IDS[i]);
      for (int k = 0; k < 4; k++) {
        this.g.r(x, y + k * 10, 44, 10, c[k % 2]);
        this.g.r(x, y + k * 10 + 9, 44, 1, c[2]);
      }
      this.g.tc(this.g.de ? deN[i] : enN[i], x + 22, y + 44, 7, "#eef0f6");
      if (pr[i] == 0) {
        this.g.tc(t("gratis", "free"), x + 22, y + 55, 7, "#6fae46");
      } else {
        this.g.tc(String.valueOf(pr[i]), x + 26, y + 55, 8, "#f2c94c");
        this.holy(x + 14, y + 59, 4);
        if (i != hot) {
          this.g.r(x, y, 44, 40, "#00000059");
        }
      }
    }
  }

  private void nameBase() {
    this.sky(false);
    this.ground();
    String[][] c = {{"#e53935", "Rot", "Red"}, {"#1e88e5", "Blau", "Blue"}, {"#7cb342", "Grün", "Green"},
        {"#fdd835", "Gelb", "Yellow"}, {"#1e1e1e", "Schwarz", "Black"}, {"#ffffff", "Weiß", "White"}};
    for (int i = 0; i < 6; i++) {
      float x = 30 + i * 52;
      this.player(x, 128, 1.4F, i, 1);
      this.tag(x, 70, this.g.de ? c[i][1] : c[i][2], c[i][0]);
    }
    this.g.ts(t("6 Farben von Anfang an frei", "6 colours unlocked from the start"), 160, 12, 9, "#f2c94c", 1);
  }

  private void chest() {
    this.dark();
    float p = this.ph(6000);
    float shake = p < 0.25F ? (float) Math.sin(this.tm / 25) * 2 * (p / 0.25F) : 0;
    float open = p < 0.25F ? 0 : ease((p - 0.25F) / 0.12F);
    this.chestBox(160 + shake, 110, open);
    if (p > 0.3F) {
      this.g.circle(160, 92, (float) (40 + Math.sin(this.tm / 200) * 4), Px.rgba(255, 230, 120, 0.35F * Math.min(1, (p - 0.3F) * 5)));
      float k = back((p - 0.32F) / 0.2F);
      for (int i = 0; i < 2; i++) {
        float x = 160 + (i == 0 ? -40 : 40) * k, y = 96 - 50 * k;
        this.g.r(x - 9, y - 8, 18, 20, "#9aa1b4");
        this.g.r(x - 7, y - 8, 14, 6, i == 1 ? Px.hsl((float) (this.tm / 4 % 360), 90, 60, 1) : Px.c("#ff8ab8"));
        this.g.r(x - 10, y - 10, 20, 3, "#c0c6d4");
      }
      this.sparkle(160, 50, 14, null);
    }
    if (p < 0.25F) {
      this.btn(130, 150, 60, 16, t("Öffnen", "Open"), true, true);
    } else if (p > 0.55F) {
      this.g.ts(t("Rosa + Regenbogen-Effekt!", "Pink + rainbow effect!"), 160, 150, 9, "#f2c94c", 1);
    }
    this.g.ts(t("Überraschungstruhe", "Surprise chest"), 160, 8, 11, "#f2c94c", 1);
  }

  private ColorAt rainbow() {
    return i -> Px.hsl((float) ((i * 30 + this.tm / 5) % 360), 90, 65, 1);
  }

  private void nameFx() {
    this.sky(true);
    this.ground();
    this.player(160, 128, 2.4F, 1, 1);
    int m = this.cyc(2500) % 3;
    ColorAt fx = switch (m) {
      case 0 -> this.rainbow();
      case 1 -> i -> {
        float k = (float) (Math.sin(this.tm / 300 - i * 0.5) + 1) / 2;
        return Px.rgba(255, (int) (120 + k * 120), 180, 1);
      };
      default -> i -> Px.c(((int) (this.tm / 150) + i) % 2 == 1 ? "#f2c94c" : "#fff");
    };
    this.tag(160, 40, "Priester_Horst", 0, fx, null);
    this.panel(8, 140, 304, 34, null);
    String[] n = {t("Regenbogen", "Rainbow"), t("Pulsieren", "Pulse"), t("Blinken", "Blink")};
    for (int i = 0; i < 3; i++) {
      this.btn(16 + i * 100, 148, 90, 18, n[i], i == m, false);
    }
    this.g.tc(t("Anlegen = tragen · Ablegen = normal", "Wear = on · Take off = normal"), 160, 18, 8, "#cfd3de");
  }

  private void nameShare() {
    this.sky(false);
    this.ground();
    this.player(100, 128, 2, 0, 1);
    this.player(220, 128, 2, 1, 1);
    boolean on = this.cyc(2500) % 2 == 1;
    this.tag(100, 50, "Priester_Horst", Px.c(on ? "#e53935" : "#fff"), null, null);
    this.tag(220, 50, "Kathix", Px.c("#fff"), on ? this.rainbow() : null, null);
    this.panel(80, 6, 160, 26, null);
    this.g.t(t("Meine Farbe anderen zeigen", "Show my colour to others"), 88, 10, 7, "#eef0f6");
    this.g.r(200, 18, 26, 10, on ? "#3f5d2b" : "#2c3140");
    this.g.r(on ? 214 : 202, 20, 10, 6, on ? "#b6f08a" : "#8a90a0");
    this.g.text(on ? t("AN", "ON") : t("AUS", "OFF"), 194, 20, 7, on ? "#b6f08a" : "#9aa1b4", 2, false);
  }

  private void lyricsMenu() {
    this.planks("dark_oak");
    this.panel(30, 10, 260, 160, "Lyrics");
    boolean on = this.cyc(3000) % 2 == 0;
    this.g.push();
    this.g.rot((float) (this.tm / 600), 56, 52);
    this.g.r(42, 38, 28, 28, "#111");
    this.g.r(45, 41, 22, 22, "#1e1e1e");
    this.g.r(52, 48, 8, 8, "#b58cff");
    this.g.r(44, 51, 8, 1, "#333");
    this.g.pop();
    this.g.t(t("Jetzt läuft", "Now playing"), 80, 34, 7, "#9aa1b4");
    this.g.t("Sommer am See", 80, 44, 9, "#fff");
    this.g.t("Die Pixelband", 80, 56, 7, "#cfd3de");
    float pr = this.ph(20000);
    this.g.r(80, 66, 190, 4, "#2c3140");
    this.g.r(80, 66, 190 * pr, 4, "#b58cff");
    this.g.r(44, 80, 232, 26, on ? "#3f5d2b" : "#4a2b2b");
    this.g.r(44, 104, 232, 2, "#0006");
    this.g.ts(on ? t("Lyrics: AN", "Lyrics: ON") : t("Lyrics: AUS", "Lyrics: OFF"), 160, 88, 11, on ? "#b6f08a" : "#ff9a9a", 1);
    String[] tl = {t("Lyrics-Widget", "Lyrics widget"), t("Statistik", "Stats"), t("3D-Text", "3D text"), "Cinematic"};
    for (int i = 0; i < 4; i++) {
      float x = 44 + i * 59;
      this.g.r(x, 114, 55, 40, "#242836");
      this.g.r(x, 114, 55, 2, i == 3 ? "#f2c94c" : "#b58cff");
      this.g.tc(tl[i], x + 27, 124, 7, "#eef0f6");
      this.g.tc(i == 3 ? "▶" : t("AN", "ON"), x + 27, 138, 8, i == 3 ? "#f2c94c" : "#b6f08a");
    }
  }

  private void lyricsShow() {
    this.sky(true);
    this.ground();
    this.horst(160, 128, 2.2F, false);
    int m = this.cyc(4000) % 3;
    String l1 = t("Hier könnte dein", "Here could be"), l2 = t("Songtext stehen", "your song lyrics");
    if (m == 0) {
      this.panel(60, 140, 200, 32, null);
      this.g.tc(l1 + " " + l2, 160, 148, 8, "#fff");
      this.g.tc("♪", 160, 160, 7, "#b58cff");
    } else if (m == 1) {
      this.panel(8, 8, 104, 56, t("Statistik", "Stats"));
      this.g.t(t("Heute: 42 Min.", "Today: 42 min"), 14, 24, 7, "#fff");
      this.g.t("Top: Die Pixelband", 14, 36, 7, "#cfd3de");
      for (int i = 0; i < 7; i++) {
        this.g.r(16 + i * 12, 60 - hash(i) * 16, 8, hash(i) * 16, "#b58cff");
      }
    } else {
      float k = this.ph(4000);
      String[] ls = {l1, l2};
      for (int i = 0; i < 2; i++) {
        for (int d = 5; d > 0; d--) {
          this.g.tc(ls[i], 160 + d * 0.6F, 40 + i * 20 + d * 0.8F, 16, "#5a3a8a");
        }
        this.g.ts(ls[i], 160, 40 + i * 20, 16, i == (int) (k * 2) ? "#f2c94c" : "#fff", 1);
      }
    }
    String[] lab = {t("Lyrics-Widget", "Lyrics widget"), t("Statistik-Widget", "Stats widget"), t("3D-Text", "3D text")};
    this.g.text(lab[m], 310, 168, 8, "#f2c94c", 2, true);
  }

  private void cinematic() {
    this.sky(true);
    this.ground();
    float p = this.ph(6000), z = 1 + p * 0.3F;
    this.g.push();
    this.g.translate(160, 100);
    this.g.scale(z, z);
    this.g.rot((float) (Math.sin(this.tm / 1500) * 0.03), 0, 0);
    this.g.translate(-160, -100);
    this.horst(160, 128, 2.2F, false);
    this.g.pop();
    this.g.r(0, 0, 320, 22, "#000");
    this.g.r(0, 158, 320, 22, "#000");
    this.g.tc(t("Hier könnte dein Songtext stehen", "Here could be your song lyrics"), 160, 164, 9, "#fff");
    this.g.text("CINEMATIC", 312, 6, 8, "#f2c94c", 2, false);
  }

  private void lyricsSettings() {
    this.dark();
    this.panel(20, 10, 280, 160, t("Einstellungen › Freundeskreis › Lyrics", "Settings › Freundeskreis › Lyrics"));
    String[] rows = {t("Textfarbe", "Text colour"), t("Hervorhebung", "Highlight"), "Animation", t("3D-Stil", "3D style"),
        t("3D-Höhe", "3D height"), t("Tasten: Cinematic", "Keys: cinematic")};
    String[] anim = {"Pop", t("Welle", "Wave"), t("Regen", "Rain")};
    for (int i = 0; i < 6; i++) {
      float y = 30 + i * 22;
      this.g.r(30, y, 260, 20, i % 2 == 1 ? "#20232e" : "#242836");
      this.g.t(rows[i], 38, y + 6, 8, "#eef0f6");
      switch (i) {
        case 0 -> this.g.r(250, y + 5, 26, 11, Px.hsl((float) (this.tm / 20 % 360), 80, 60, 1));
        case 1 -> this.g.r(250, y + 5, 26, 11, "#f2c94c");
        case 2 -> this.g.text(anim[this.cyc(900) % 3], 282, y + 6, 8, "#f2c94c", 2, false);
        case 3 -> this.g.text(t("Klassisch", "Classic"), 282, y + 6, 8, "#f2c94c", 2, false);
        case 4 -> {
          this.g.r(200, y + 9, 76, 2, "#3a4152");
          this.g.r(200 + (float) ((Math.sin(this.tm / 700) + 1) / 2) * 70, y + 5, 6, 10, "#f2c94c");
        }
        default -> this.key(250, y + 3, "C", false);
      }
    }
  }

  private void commands() {
    this.sky(true);
    this.ground();
    this.g.r(4, 96, 240, 78, "#0007");
    String[][] cmds = {{"/fk", t("öffnet das Hauptmenü", "opens the main menu")}, {"/steckbrief", t("dein Steckbrief", "your profile card")},
        {"/notizbuch", t("das Bücherregal", "the bookshelf")}, {"/kalender", t("der Kalender", "the calendar")}};
    int n = (int) ((this.tm % 8000) / 2000);
    for (int i = 0; i <= n; i++) {
      this.g.t(cmds[i][0], 10, 104 + i * 16, 9, "#f2c94c");
      this.g.t("– " + cmds[i][1], 90, 105 + i * 16, 8, "#fff");
    }
    this.g.r(4, 160, 240, 12, "#0009");
    String c = cmds[n][0];
    this.g.t(c.substring(0, Math.min(c.length(), (int) ((this.tm % 2000) / 150))) + (this.tm % 600 < 300 ? "_" : ""), 8, 161, 9, "#fff");
  }

  private void finish() {
    this.sky(true);
    this.ground();
    this.horst(160, 128, 2.6F, true);
    for (int f = 0; f < 4; f++) {
      double p = ((this.tm / 1600) + f * 0.25) % 1;
      float cx = 50 + f * 73, cy = 50 - (f % 2) * 10;
      if (p < 0.3) {
        this.g.r(cx, (float) (130 - p / 0.3 * (130 - cy)), 2, 4, "#fff");
      } else {
        float k = (float) ((p - 0.3) / 0.7);
        for (int i = 0; i < 14; i++) {
          double a = i / 14.0 * 6.283;
          this.g.r((float) (cx + Math.cos(a) * k * 30), (float) (cy + Math.sin(a) * k * 30 + k * k * 10), 2, 2,
              Px.hsl(f * 80 + i * 5, 90, 65, 1 - k));
        }
      }
    }
    this.g.ts(t("Viel Spaß im Freundeskreis!", "Have fun in your friend circle!"), 160, 150, 11, "#f2c94c", 1);
  }
}
