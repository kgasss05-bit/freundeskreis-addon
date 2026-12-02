package de.ulgu.fkreis.core.tutorial;

import de.ulgu.fkreis.core.FkreisAddon;
import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.coins.Coins;
import de.ulgu.fkreis.core.data.Mobs;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.gfx.Grotto;
import de.ulgu.fkreis.core.loot.Loot;
import de.ulgu.fkreis.core.tag.Bucket;
import de.ulgu.fkreis.core.tag.NameFx;
import de.ulgu.fkreis.core.ui.FkActivity;
import de.ulgu.fkreis.core.ui.Screens;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * Das Freundeskreis-Tutorial im Stil des Lyrics-Tutorials: der eigene Spieler (mit seinem Skin) steht links, rechts neben ihm baut sich
 * ein Hologramm mit der Erklaerung auf (Scanlines, kurzes Flackern, Text schreibt sich). Im Hologramm schwebt
 * ein passendes Bild aus echten Minecraft-Texturen oder unseren eigenen. Auf Seite 10, 20, 30, 40 und am Ende
 * gibt es beim ersten Durchgang je 2 Holy-Coins.
 */
@AutoActivity
public class TutorialActivity extends FkActivity {

  private static final int HOLO = 0x6FE8FF;
  private static final int GOLD = 0xFFF2C94C;
  private static final Icon HOLY = G.tex("ui/holy_coin.png");
  private static final Map<String, Icon> ICONS = new HashMap<>();

  private final long shownAt = System.currentTimeMillis();
  private int page;
  private long pageAt = System.currentTimeMillis();
  private long rewardAt;
  private int rewardTotal;
  private int errors;
  /** Sekunden nach dem Umblaettern, bis der Text fertig geschrieben ist (fuer das Reden der Figur). */
  private float typingEnd = 2F;
  private final float[] back = new float[4];
  private final float[] next = new float[4];
  private final float[] skip = new float[4];
  private final float[] yes = new float[4];
  /** Frage-Seiten, auf denen schon Ja oder Nein geklickt wurde: erst dann geht es weiter. */
  private final java.util.Set<Integer> answered = new java.util.HashSet<>();
  private final float[] no = new float[4];

  public TutorialActivity() {
    G.click();
    FkreisAddon.log().info("Tutorial geoeffnet");
  }

  // ---------------------------------------------------------------- Zeichnen

  @Override
  protected void draw(Stack s, float mx, float my) {
    try {
      this.drawSafe(s, mx, my);
    } catch (Throwable t) {
      // Nie den ganzen Bildschirm verlieren: Fehler einmal ins Log schreiben
      if (this.errors++ == 0) {
        FkreisAddon.log().error("Tutorial: Fehler beim Zeichnen von Seite " + (this.page + 1), t);
      }
    }
  }

  private void drawSafe(Stack s, float mx, float my) {
    float x = this.x, y = this.y, w = this.w, h = this.h;
    long now = System.currentTimeMillis();
    float since = (now - this.pageAt) / 1000F;

    // Hintergrund: dunkel, unten warmes Licht
    G.rect(s, x, y, w, h, 0xF0080A14);
    for (int i = 0; i < 20; i++) {
      float k = i / 19F;
      G.rect(s, x, y + h * (0.55F + 0.45F * k), w, h * 0.45F / 20F + 1, G.alpha(0xFFFFB838, 0.25F * k));
    }

    // Die eigene Figur: schaut leicht zum Hologramm, zeigt beim Umblaettern darauf, redet, winkt und jubelt
    float u = Math.min(w, h) / 75F;
    float figX = x + w * 0.18F;
    float figY = y + h * 0.5F - 16 * u;
    Figure.draw(s, figX, figY, u, this.pose(now, since));

    // Hologramm-Masse aus dem Text berechnen
    String key = "tutorial." + Pages.KEY[this.page];
    String setting = Pages.SETTING[this.page];
    boolean question = !setting.isEmpty();
    String title = L.t(key + ".title");
    float px = x + w * 0.34F, pw = w * 0.62F;
    float textW = pw - 24 - 40;
    float sc = 0.9F;
    List<Line> lines = this.layout(L.t(key + ".text"), textW, sc);
    float bodyH = 0;
    for (Line l : lines) {
      bodyH += l.gap;
    }
    float ph = Math.min(h - 80, 46 + bodyH + 14 + (question ? 30 : 0));
    float py = y + Math.max(26, (h - 40 - ph) / 2F);

    // Aufbau von der Mitte aus, kurzes Flackern
    float build = Math.min(1F, since / 0.35F);
    float shownH = ph * build;
    float flicker = since < 0.5F && ((int) (since * 30) % 3 == 0) ? 0.5F : 1F;
    int a = (int) (flicker * 255);
    float handX = figX + 6 * u, handY = figY + 14 * u;
    for (int i = 0; i < 12; i++) {
      float t = i / 11F;
      G.rect(s, handX + (px - handX) * t, handY + (py + shownH / 2F - handY) * t, 2, 2,
          ((int) (a * 0.5F * (1F - t * 0.5F)) << 24) | HOLO);
    }
    float top = py + (ph - shownH) / 2F;
    G.rect(s, px, top, pw, shownH, ((int) (a * 0.16F) << 24) | HOLO);
    for (float sy = top; sy < top + shownH; sy += 3) {
      G.rect(s, px, sy, pw, 1, ((int) (a * 0.07F) << 24) | HOLO);
    }
    G.rect(s, px, top, pw, 1, (a << 24) | HOLO);
    G.rect(s, px, top + shownH - 1, pw, 1, (a << 24) | HOLO);
    G.rect(s, px, top, 1, shownH, ((int) (a * 0.6F) << 24) | HOLO);
    G.rect(s, px + pw - 1, top, 1, shownH, ((int) (a * 0.6F) << 24) | HOLO);

    if (build >= 1F) {
      // Kapitel klein darueber, dann Titel, dann der Text Buchstabe fuer Buchstabe
      G.text(s, L.t("tutorial.ch." + Pages.CHAPTER[this.page]).toUpperCase(), px + 12, py + 7, 0xFF8FD8E8, 0.7F, false);
      int total = title.length();
      for (Line l : lines) {
        total += l.text.length();
      }
      this.typingEnd = 0.35F + total / 90F;
      int budget = (int) ((since - 0.35F) * 90F);
      String t = title.substring(0, Math.max(0, Math.min(title.length(), budget)));
      budget -= title.length();
      G.text(s, G.fit(t, textW, 1.4F), px + 12, py + 18, 0xFFFFFFFF, 1.4F, true);
      float ty = py + 40;
      for (Line l : lines) {
        if (budget <= 0) {
          break;
        }
        String part = l.text.substring(0, Math.min(l.text.length(), budget));
        budget -= l.text.length();
        if (l.tip) {
          G.rect(s, px + 12, ty - 2, 2, 10, GOLD);
        }
        if (l.bullet) {
          G.text(s, "•", px + 12, ty, 0xFF6FE8FF, sc, true);
        }
        G.text(s, part, px + 12 + l.indent, ty, l.tip ? 0xFFFFE7A0 : 0xFFCFF6FF, sc, true);
        ty += l.gap;
      }
      // schwebendes Bild oben rechts im Hologramm
      float iz = 30, ix = px + pw - iz - 12, iy = py + 10 + (float) Math.sin(now / 500.0) * 2;
      G.rect(s, ix - 3, iy - 3, iz + 6, iz + 6, ((int) (a * 0.18F) << 24) | HOLO);
      this.drawIcon(s, Pages.ICON[this.page], ix, iy, iz, now);
      for (float sy = iy - 3; sy < iy + iz + 3; sy += 3) {
        G.rect(s, ix - 3, sy, iz + 6, 1, ((int) (a * 0.10F) << 24) | HOLO);
      }
      if (question) {
        this.drawChoice(s, setting, px + 12, py + ph - 34, mx, my);
      } else {
        this.yes[2] = 0;
        this.no[2] = 0;
      }
      String counter = (this.page + 1) + " / " + Pages.COUNT;
      G.text(s, counter, px + pw - 12 - G.width(counter) * 0.8F, py + ph - 12, 0xFF8FB8C8, 0.8F, false);
    }

    // Holy-Coins aus dem Tutorial oben rechts
    if (!Loot.get().tutorialDone) {
      String c = Tutorial.earned() + " / 10";
      float cw = G.width(c) * 0.9F;
      G.icon(s, HOLY, x + w - cw - 30, y + 8, 12, 12);
      G.text(s, c, x + w - cw - 14, y + 10, GOLD, 0.9F, true);
    }
    this.drawReward(s, px + pw / 2F, py - 4);

    // Knoepfe
    float by = y + h - 30;
    boolean last = this.page == Pages.COUNT - 1;
    this.button(s, this.back, x + w / 2F - 100, by, 90, 20, L.t("tutorial.prev"), mx, my, this.page > 0);
    boolean mustAnswer = this.question() && !this.answered.contains(this.page);
    this.button(s, this.next, x + w / 2F + 10, by, 90, 20, L.t(last ? "tutorial.done" : "tutorial.next"), mx, my, !mustAnswer);
    if (mustAnswer) {
      G.centered(s, L.t("tutorial.required"), x + w / 2F + 55, by + 6, 0xFF8FB8C8, 0.85F, false);
    }
    // Ueberspringen: klein oben links, weg von Weiter, damit man es nicht aus Versehen drueckt
    String sk = "× " + L.t("tutorial.skip");
    float skw = G.width(sk) * 0.85F;
    this.skip[0] = x + 8;
    this.skip[1] = y + 6;
    boolean canSkip = this.page < firstQuestion();
    this.skip[2] = canSkip ? skw + 8 : 0;
    this.skip[3] = 14;
    if (canSkip) {
      boolean over = G.in(mx, my, this.skip[0], this.skip[1], this.skip[2], this.skip[3]);
      G.rect(s, this.skip[0], this.skip[1], this.skip[2], this.skip[3], over ? 0x9020404C : 0x40102028);
      G.text(s, sk, this.skip[0] + 4, this.skip[1] + 3, over ? 0xFFFFFFFF : 0xFF8FB8C8, 0.85F, false);
    }
    // Fortschritt mit den Belohnungs-Stellen
    float bx = x + w / 2F - 100, bw = 200, bby = by - 10;
    G.rect(s, bx, bby, bw, 2, 0x5020404C);
    G.rect(s, bx, bby, bw * (this.page + 1) / Pages.COUNT, 2, 0xFF6FE8FF);
    for (int i = 0; i < Pages.REWARD.length; i++) {
      float mk = bx + bw * (Pages.REWARD[i] + 1) / Pages.COUNT;
      boolean got = (Loot.get().tutorialPaid & (1 << i)) != 0;
      // erreicht = grosse Muenze, noch offen = kleine (ohne dunklen Kasten drumherum)
      float sz = got ? 9 : 6;
      G.icon(s, HOLY, mk - sz / 2F, bby + 1 - sz / 2F, sz, sz);
    }

    // sanft einblenden
    float in = Math.min(1F, (now - this.shownAt) / 300F);
    if (in < 1F) {
      G.rect(s, x, y, w, h, ((int) ((1F - in) * 255) << 24));
    }
  }

  private static float smooth(float t) {
    t = Math.max(0F, Math.min(1F, t));
    return t * t * (3F - 2F * t);
  }

  private static float mixf(float a, float b, float k) {
    return a + (b - a) * k;
  }

  /** Bewegungen der Figur, alles weich ineinander uebergeblendet. */
  private Figure.Pose pose(long now, float since) {
    Figure.Pose p = new Figure.Pose();
    float breathe = (float) Math.sin(now / 900.0);
    p.yaw = -0.3F;
    p.bob = (float) Math.sin(now / 450.0) * 0.2F;
    p.armLeft = 5F + breathe * 3F;
    p.armRight = -5F - breathe * 3F;
    p.legLeft = (float) Math.sin(now / 1400.0) * 2F;
    p.legRight = -p.legLeft;
    // reden, solange der Text noch geschrieben wird
    boolean talking = since > 0.35F && since < this.typingEnd;
    p.head = talking ? (float) Math.sin(now / 110.0) * 2.5F : (float) Math.sin(now / 1600.0) * 1.5F;
    boolean last = this.page == Pages.COUNT - 1;
    if (this.page == 0 || last) {
      // winken: Arm hoch und hin und her
      float k = smooth(since / 0.5F);
      p.armRight = mixf(p.armRight, -150F + (float) Math.sin(now / 160.0) * 20F, k);
      p.yaw = mixf(p.yaw, -0.1F, k);
    } else {
      // zum Hologramm zeigen: hoch, kurz halten, wieder runter
      float up = smooth(since / 0.45F) * (1F - smooth((since - 2.2F) / 0.6F));
      p.armRight = mixf(p.armRight, -95F + (float) Math.sin(now / 350.0) * 3F, up);
      p.yaw = -0.3F - 0.15F * up;
      p.head += 3F * up;
    }
    // Holy-Coins bekommen: beide Arme hoch und kleine Huepfer
    long rs = now - this.rewardAt;
    if (this.rewardAt > 0 && rs < 1700) {
      float k = smooth(rs / 250F) * (1F - smooth((rs - 1300) / 400F));
      p.armLeft = mixf(p.armLeft, 160F, k);
      p.armRight = mixf(p.armRight, -160F, k);
      p.yaw = mixf(p.yaw, 0F, k);
      p.bob -= k * Math.abs((float) Math.sin(rs / 140.0)) * 1.8F;
    }
    return p;
  }

  /** Bild fuer die Seite: echte Minecraft-Texturen oder unsere eigenen. */
  private void drawIcon(Stack s, String id, float x, float y, float size, long now) {
    try {
      if (id.equals("steve")) {
        ResourceLocation own = Figure.ownSkin();
        G.icon(s, G.sprite(own, 8, 8, 8, 8, 64, 64), x, y, size, size);
        G.icon(s, G.sprite(own, 40, 8, 8, 8, 64, 64), x, y, size, size);
        return;
      }
      int c = id.indexOf(':');
      String kind = id.substring(0, c), val = id.substring(c + 1);
      switch (kind) {
        case "egg" -> G.icon(s, Mobs.byId(val).icon(), x, y, size, size);
        case "coin" -> G.icon(s, Coins.icon(Integer.parseInt(val)), x, y, size, size);
        case "bucket" -> Bucket.draw(s, x - 1, y - 1, (size + 2) / 16F, NameFx.bucketChoice(val), 7, now);
        case "block" -> G.icon(s, Grotto.block(val), x, y, size, size);
        default -> {
          Icon icon = ICONS.computeIfAbsent(id, k -> kind.equals("fk") ? G.tex(val)
              : Icon.texture(ResourceLocation.create("minecraft", "textures/item/" + val + ".png")));
          G.icon(s, icon, x, y, size, size);
        }
      }
    } catch (Throwable t) {
      if (this.errors++ == 0) {
        FkreisAddon.log().error("Tutorial: Bild " + id + " fehlt", t);
      }
    }
  }

  /** Ja / Nein fuer eine Frage-Seite; die aktuelle Einstellung leuchtet. */
  private void drawChoice(Stack s, String id, float x, float y, float mx, float my) {
    var prop = Tutorial.setting(id);
    boolean on = prop != null && prop.get();
    float[][] boxes = {this.yes, this.no};
    String[] labels = {L.t("tutorial.yes"), L.t("tutorial.no")};
    for (int i = 0; i < 2; i++) {
      float[] b = boxes[i];
      b[0] = x + i * 86;
      b[1] = y;
      b[2] = 80;
      b[3] = 20;
      boolean chosen = (i == 0) == on;
      boolean over = G.in(mx, my, b[0], b[1], b[2], b[3]);
      int col = i == 0 ? 0x4FE08A : 0xFF7A7A;
      G.rect(s, b[0], b[1], b[2], b[3], chosen ? 0x60000000 | col : over ? 0x7020404C : 0x4020404C);
      G.rect(s, b[0], b[1], b[2], 1, chosen ? 0xFF000000 | col : 0xFF6FE8FF);
      G.rect(s, b[0], b[1] + b[3] - 1, b[2], 1, chosen ? 0xFF000000 | col : 0xFF6FE8FF);
      G.centered(s, (chosen ? "✔ " : "") + labels[i], b[0] + b[2] / 2F, b[1] + 6, chosen ? 0xFFFFFFFF : 0xFFCFF6FF, 1F, true);
    }
  }

  /** "+2" ueber dem Hologramm, wenn gerade Holy-Coins kamen. */
  private void drawReward(Stack s, float cx, float cy) {
    long since = System.currentTimeMillis() - this.rewardAt;
    if (this.rewardAt == 0 || since > 2600) {
      return;
    }
    float k = since < 300 ? G.easeBack(since / 300F) : 1F;
    float al = since > 2100 ? 1F - (since - 2100) / 500F : 1F;
    G.push(s);
    G.translate(s, cx, cy - (since > 2100 ? (since - 2100) / 25F : 0));
    G.scale(s, Math.max(0.01F, k));
    G.rect(s, -70, -14, 140, 28, G.alpha(0xC0081018, al));
    G.rect(s, -70, -14, 140, 1, G.alpha(0xFF6FE8FF, al));
    G.rect(s, -70, 13, 140, 1, G.alpha(0xFF6FE8FF, al));
    G.icon(s, HOLY, -62, -8, 16, 16);
    G.text(s, "+2", -42, -9, G.alpha(GOLD, al), 1.6F, true);
    G.text(s, L.t("tutorial.reward", this.rewardTotal), -12, -3, G.alpha(0xFFFFFFFF, al), 0.75F, false);
    G.pop(s);
  }

  private void button(Stack s, float[] box, float x, float y, float w, float h, String label, float mx, float my,
      boolean enabled) {
    box[0] = x;
    box[1] = y;
    box[2] = enabled ? w : 0;
    box[3] = enabled ? h : 0;
    if (!enabled) {
      return;
    }
    boolean over = G.in(mx, my, x, y, w, h);
    G.rect(s, x, y, w, h, over ? 0xC03A6E80 : 0x9020404C);
    G.rect(s, x, y, w, 1, 0xFF6FE8FF);
    G.rect(s, x, y + h - 1, w, 1, 0xFF6FE8FF);
    G.centered(s, G.fit(label, w - 6, 1F), x + w / 2F, y + 6, over ? 0xFFFFFFA0 : 0xFFFFFFFF, 1F, true);
  }

  // ---------------------------------------------------------------- Text

  private static final class Line {
    final String text;
    final boolean bullet;
    final boolean tip;
    final float indent;
    final float gap;

    Line(String text, boolean bullet, boolean tip, float indent, float gap) {
      this.text = text;
      this.bullet = bullet;
      this.tip = tip;
      this.indent = indent;
      this.gap = gap;
    }
  }

  private List<Line> layout(String body, float maxW, float sc) {
    List<Line> out = new ArrayList<>();
    for (String para : body.split("\\n")) {
      boolean tip = para.startsWith("> ");
      boolean bullet = para.startsWith("• ");
      String txt = tip || bullet ? para.substring(2) : para;
      float indent = bullet || tip ? 8 : 0;
      List<String> wrapped = G.wrap(txt, maxW - indent, sc);
      for (int i = 0; i < wrapped.size(); i++) {
        boolean lastOfPara = i == wrapped.size() - 1;
        out.add(new Line(wrapped.get(i), bullet && i == 0, tip, indent, lastOfPara ? 13 : 10));
      }
    }
    return out;
  }

  // ---------------------------------------------------------------- Bedienung

  private void go(int to) {
    to = Math.max(0, Math.min(Pages.COUNT - 1, to));
    if (to == this.page) {
      return;
    }
    this.page = to;
    this.pageAt = System.currentTimeMillis();
    int total = Tutorial.reward(this.page);
    if (total > 0) {
      this.rewardTotal = total;
      this.rewardAt = System.currentTimeMillis();
      G.sound("entity.player.levelup", 1.4F);
    }
  }

  private static int firstQuestion() {
    for (int i = 0; i < Pages.COUNT; i++) {
      if (!Pages.SETTING[i].isEmpty()) {
        return i;
      }
    }
    return Pages.COUNT - 1;
  }

  private boolean question() {
    return !Pages.SETTING[this.page].isEmpty();
  }

  /** Ueberspringen und ESC fuehren zu den Fragen – die muss jeder einmal beantworten. */
  private void skipToQuestions() {
    int q = firstQuestion();
    if (this.page < q) {
      this.go(q);
    }
  }

  private static boolean hit(float[] b, float mx, float my) {
    return b[2] > 0 && G.in(mx, my, b[0], b[1], b[2], b[3]);
  }

  private void close() {
    // Nur als "erledigt" merken, wenn das Tutorial wirklich zu sehen war
    if (this.errors == 0 && System.currentTimeMillis() - this.shownAt > 1500) {
      Tutorial.markDone();
    }
    FkreisAddon.log().info("Tutorial geschlossen auf Seite " + (this.page + 1) + (this.errors > 0 ? " (mit Fehlern)" : ""));
    Screens.close();
  }

  @Override
  protected boolean onClick(float mx, float my, boolean left) {
    if (hit(this.yes, mx, my) || hit(this.no, mx, my)) {
      var prop = Tutorial.setting(Pages.SETTING[this.page]);
      if (prop != null) {
        boolean v = hit(this.yes, mx, my);
        prop.set(v);
        this.answered.add(this.page);
        G.sound(v ? "block.note_block.pling" : "block.note_block.bass", v ? 1.4F : 0.8F);
      }
      return true;
    }
    if (hit(this.next, mx, my)) {
      G.click();
      if (this.page < Pages.COUNT - 1) {
        this.go(this.page + 1);
      } else {
        this.close();
      }
    } else if (hit(this.back, mx, my)) {
      G.click();
      this.go(this.page - 1);
    } else if (hit(this.skip, mx, my)) {
      G.click();
      this.skipToQuestions();
    }
    return true;
  }

  @Override
  protected boolean onKey(Key key) {
    if (key == Key.ESCAPE) {
      this.skipToQuestions();
      return true;
    }
    if (key == Key.ARROW_RIGHT || key == Key.ENTER) {
      if (this.question() && !this.answered.contains(this.page)) {
        return true;
      }
      if (this.page < Pages.COUNT - 1) {
        this.go(this.page + 1);
      } else {
        this.close();
      }
      return true;
    }
    if (key == Key.ARROW_LEFT) {
      this.go(this.page - 1);
      return true;
    }
    return false;
  }
}
