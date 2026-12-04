package de.ulgu.fkreis.core.lyrics.stats;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.gfx.G;
import de.ulgu.fkreis.core.ui.FkActivity;
import java.time.LocalDate;
import java.util.List;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.render.matrix.Stack;

/**
 * Hoer-Statistik in den Lyrics-Einstellungen: Wochenansicht (Balken Mo-So, staerkster Tag, meistgehoerter Song)
 * und "Gesamt" (meistgehoerte Songs insgesamt). Die Daten kommen aus {@link Stats}.
 */
@AutoActivity
public class StatsActivity extends FkActivity {

  private static final int PAPER = 0xFFF1E7CF;
  private static final int PAPER_EDGE = 0xFF7A5A2B;
  private static final int ROW = 0xFFE4D5B3;
  private static final int ROW_EDGE = 0xFFCDB98C;
  private static final int INK = 0xFF4A3318;
  private static final int INK_SOFT = 0xFF7A6641;
  private static final int BEST = 0xFFF0C040;

  private boolean all;
  private int offset;
  private Stats.Week week;
  private int weekFor = Integer.MIN_VALUE;

  private Stats.Week week() {
    if (this.week == null || this.weekFor != this.offset) {
      this.week = Stats.week(this.offset);
      this.weekFor = this.offset;
    }
    return this.week;
  }

  private float px() {
    return this.x + (this.w - this.pw()) / 2F;
  }

  private float pw() {
    return Math.min(this.w - 24F, 520F);
  }

  private boolean over(float mx, float my, float x, float y, float w, float h) {
    return G.in(mx, my, x, y, w, h);
  }

  /** Minecraft-Knopf (grau, bei Maus drueber blau, ausgewaehlt gruen). */
  private void button(Stack s, float x, float y, float w, float h, String label, boolean hover, boolean selected, boolean disabled) {
    int fill = selected ? 0xFF5D8C3A : (hover && !disabled ? 0xFF7D8CB9 : 0xFF777777);
    int light = selected ? 0xFFA6D67A : 0xFFB8B8B8;
    int dark = selected ? 0xFF2C4A18 : 0xFF3B3B3B;
    G.rect(s, x, y + 3, w, h, 0xFF222222);
    G.rect(s, x, y, w, h, fill);
    G.rect(s, x, y, w, 2, light);
    G.rect(s, x, y, 2, h, light);
    G.rect(s, x, y + h - 2, w, 2, dark);
    G.rect(s, x + w - 2, y, 2, h, dark);
    int col = disabled ? 0x88FFFFFF : 0xFFFFFFFF;
    G.centered(s, label, x + w / 2F, y + h / 2F - 4F, col, 1F, true);
  }

  @Override
  protected void draw(Stack s, float mx, float my) {
    float pw = this.pw();
    float px = this.px();
    float py = this.y + 8F;
    float ph = Math.max(80F, this.h - 16F);
    G.rect(s, px - 3, py - 3, pw + 6, ph + 6, PAPER_EDGE);
    G.rect(s, px, py, pw, ph, PAPER);

    float cx = px + 12F;
    float cw = pw - 24F;
    float cy = py + 10F;

    // Reiter
    float tw = 100F;
    float tx = px + pw / 2F - tw - 4F;
    this.button(s, tx, cy, tw, 20F, L.t("lyrics.stats.tabWeek"), this.over(mx, my, tx, cy, tw, 20F), !this.all, false);
    this.button(s, tx + tw + 8F, cy, tw, 20F, L.t("lyrics.stats.tabAll"), this.over(mx, my, tx + tw + 8F, cy, tw, 20F), this.all, false);
    cy += 30F;

    if (this.all) {
      this.drawAll(s, cx, cy, cw);
    } else {
      this.drawWeek(s, mx, my, cx, cy, cw);
    }
    G.centered(s, L.t("lyrics.stats.hint"), px + pw / 2F, py + ph - 14F, INK_SOFT, 0.85F, false);
  }

  private void drawWeek(Stack s, float mx, float my, float cx, float cy, float cw) {
    Stats.Week wk = this.week();
    boolean canBack = this.offset > Stats.oldestWeekOffset();
    boolean canNext = this.offset < 0;

    // Pfeile und Titel
    this.button(s, cx, cy, 26F, 20F, "<", this.over(mx, my, cx, cy, 26F, 20F), false, !canBack);
    this.button(s, cx + cw - 26F, cy, 26F, 20F, ">", this.over(mx, my, cx + cw - 26F, cy, 26F, 20F), false, !canNext);
    String title = this.offset == 0 ? L.t("lyrics.stats.thisWeek") : this.offset == -1 ? L.t("lyrics.stats.lastWeek") : L.t("lyrics.stats.weekOf");
    LocalDate end = wk.start().plusDays(6);
    G.centered(s, title, cx + cw / 2F, cy, INK, 1.1F, false);
    G.centered(s, wk.start().getDayOfMonth() + "." + wk.start().getMonthValue() + ". – "
        + end.getDayOfMonth() + "." + end.getMonthValue() + "." + end.getYear(), cx + cw / 2F, cy + 11F, INK_SOFT, 0.85F, false);
    cy += 30F;

    // Zusammenfassung
    String text;
    if (wk.totalMs() <= 0) {
      text = L.t("lyrics.stats.none");
    } else {
      Stats.Top best = wk.top().isEmpty() ? null : wk.top().get(0);
      text = best == null
          ? L.t("lyrics.stats.sumNoSong", Stats.duration(wk.totalMs()), L.t("lyrics.stats.day" + wk.bestDay()), Stats.duration(wk.dayMs()[wk.bestDay()]))
          : L.t("lyrics.stats.sum", Stats.duration(wk.totalMs()), L.t("lyrics.stats.day" + wk.bestDay()),
              Stats.duration(wk.dayMs()[wk.bestDay()]), best.title(), best.plays());
    }
    cy = this.box(s, cx, cy, cw, text);

    if (wk.totalMs() <= 0) {
      return;
    }

    // Balken Mo-So
    float chartH = 100F;
    G.rect(s, cx - 2, cy - 2, cw + 4, chartH + 4, 0xFFB9A577);
    G.rect(s, cx, cy, cw, chartH, 0xFFD4C49D);
    long max = 1;
    for (long v : wk.dayMs()) {
      max = Math.max(max, v);
    }
    float slot = cw / 7F;
    float baseY = cy + chartH - 16F;
    for (int i = 0; i < 7; i++) {
      long v = wk.dayMs()[i];
      float bh = v <= 0 ? 2F : Math.max(2F, (baseY - cy - 18F) * v / max);
      float bx = cx + i * slot + 5F;
      float bw = slot - 10F;
      boolean top = i == wk.bestDay();
      G.rect(s, bx, baseY - bh, bw, bh, top ? 0xFF8A6508 : 0xFF3F6A22);
      G.rect(s, bx + 2, baseY - bh + 2, bw - 4, Math.max(0F, bh - 2F), top ? BEST : 0xFF7EC850);
      if (v > 0) {
        G.centered(s, String.format(java.util.Locale.ROOT, "%.1fh", v / 3_600_000F), bx + bw / 2F, baseY - bh - 10F, INK, 0.8F, false);
      }
      G.centered(s, L.t("lyrics.stats.short" + i), bx + bw / 2F, baseY + 4F, INK, 0.95F, false);
    }
    cy += chartH + 10F;

    this.list(s, cx, cy, cw, L.t("lyrics.stats.topWeek"), wk.top());
  }

  private void drawAll(Stack s, float cx, float cy, float cw) {
    Stats.Summary sum = Stats.summary();
    List<Stats.Top> top = Stats.allTimeTop(5);
    String text = sum.totalMs() <= 0 ? L.t("lyrics.stats.none")
        : L.t("lyrics.stats.allSum", Stats.duration(sum.totalMs()), sum.plays());
    cy = this.box(s, cx, cy, cw, text);
    if (!top.isEmpty()) {
      this.list(s, cx, cy, cw, L.t("lyrics.stats.topAll"), top);
    }
  }

  /** Beiger Textkasten; gibt die naechste freie y-Position zurueck. */
  private float box(Stack s, float x, float y, float w, String text) {
    List<String> lines = G.wrap(text, w - 20F, 1F);
    float h = lines.size() * 11F + 14F;
    G.rect(s, x, y, w, h, ROW);
    G.rect(s, x, y + h - 3, w, 3, ROW_EDGE);
    for (int i = 0; i < lines.size(); i++) {
      G.text(s, lines.get(i), x + 10F, y + 7F + i * 11F, INK, 1F, false);
    }
    return y + h + 10F;
  }

  private void list(Stack s, float x, float y, float w, String title, List<Stats.Top> items) {
    float h = 24F + items.size() * 14F;
    G.rect(s, x, y, w, h, ROW);
    G.rect(s, x, y + h - 3, w, 3, ROW_EDGE);
    G.text(s, title, x + 10F, y + 6F, INK, 1.05F, false);
    for (int i = 0; i < items.size(); i++) {
      Stats.Top t = items.get(i);
      float ry = y + 22F + i * 14F;
      G.text(s, (i + 1) + ".", x + 10F, ry, 0xFF8A6508, 1F, false);
      String name = t.artist() == null || t.artist().isEmpty() ? t.title() : t.title() + " – " + t.artist();
      G.text(s, G.fit(name, w - 90F, 1F), x + 28F, ry, INK, 1F, false);
      String n = t.plays() + "x";
      G.text(s, n, x + w - 10F - G.width(n), ry, INK_SOFT, 1F, false);
    }
  }

  @Override
  protected boolean onClick(float mx, float my, boolean left) {
    if (!left) {
      return false;
    }
    float pw = this.pw();
    float px = this.px();
    float cx = px + 12F;
    float cw = pw - 24F;
    float cy = this.y + 8F + 10F;
    float tw = 100F;
    float tx = px + pw / 2F - tw - 4F;
    if (this.over(mx, my, tx, cy, tw, 20F)) {
      G.click();
      this.all = false;
      return true;
    }
    if (this.over(mx, my, tx + tw + 8F, cy, tw, 20F)) {
      G.click();
      this.all = true;
      return true;
    }
    if (!this.all) {
      float ny = cy + 30F;
      if (this.over(mx, my, cx, ny, 26F, 20F) && this.offset > Stats.oldestWeekOffset()) {
        G.click();
        this.offset--;
        return true;
      }
      if (this.over(mx, my, cx + cw - 26F, ny, 26F, 20F) && this.offset < 0) {
        G.click();
        this.offset++;
        return true;
      }
    }
    return false;
  }
}
