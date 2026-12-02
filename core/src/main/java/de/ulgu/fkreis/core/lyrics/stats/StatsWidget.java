package de.ulgu.fkreis.core.lyrics.stats;

import de.ulgu.fkreis.core.L;
import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.render.ScreenText;
import net.labymod.api.client.gui.hud.hudwidget.HudWidgetConfig;
import net.labymod.api.client.gui.hud.hudwidget.SimpleHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** HUD-Widget "Lyrics-Statistik": Songs, Hoerdauer, meistgehoerter Song, Lieblingssong und -kuenstler. */
public class StatsWidget extends SimpleHudWidget<StatsWidget.Config> {

  public static class Config extends HudWidgetConfig {

    @SliderSetting(min = 0.5F, max = 2F, steps = 0.1F)
    private final ConfigProperty<Float> size = new ConfigProperty<>(1F);

    public ConfigProperty<Float> size() {
      return this.size;
    }
  }

  public StatsWidget() {
    super("fkreis_lyrics_stats", Config.class);
    this.setIcon(Icon.texture(ResourceLocation.create("fkreis", "textures/lyrics/icon.png")));
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean isEditorContext, HudSize size) {
    Stats.Summary s = Stats.summary();
    String[][] rows = {
        {L.t("lyrics.msg.wPlays"), String.valueOf(s.plays())},
        {L.t("lyrics.msg.wTime"), Stats.duration(s.totalMs())},
        {L.t("lyrics.msg.wTop"), s.topPlays() > 0 ? s.topSong() + " (" + s.topPlays() + "x)" : "–"},
        {L.t("lyrics.msg.wFavSong"), s.favoriteSong()},
        {L.t("lyrics.msg.wFavArtist"), s.favoriteArtist()},
    };
    float sc = this.config.size().get();
    float labelW = 0;
    float valueW = 0;
    for (String[] r : rows) {
      labelW = Math.max(labelW, ScreenText.width(context, r[0] + ": ", false));
      valueW = Math.max(valueW, ScreenText.width(context, r[1], false));
    }
    float lineH = 10F;
    size.set((labelW + valueW) * sc, rows.length * lineH * sc);
    if (!phase.canRender()) {
      return;
    }
    int label = LyricsModule.get().configuration().highlightColor().get().get() | 0xFF000000;
    int value = LyricsModule.get().configuration().textColor().get().get() | 0xFF000000;
    context.pushStack();
    context.scale(sc, sc, 1F);
    for (int i = 0; i < rows.length; i++) {
      context.canvas().submitText(rows[i][0] + ":", 0, i * lineH, label,
          net.labymod.api.client.gfx.pipeline.renderer.text.TextRenderingOptions.SHADOW);
      context.canvas().submitText(rows[i][1], labelW, i * lineH, value,
          net.labymod.api.client.gfx.pipeline.renderer.text.TextRenderingOptions.SHADOW);
    }
    context.popStack();
  }

  @Override
  public boolean isVisibleInGame() {
    LyricsModule addon = LyricsModule.get();
    return addon != null && addon.active() && addon.configuration().statsOn().get();
  }
}
