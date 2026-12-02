package de.ulgu.fkreis.core.lyrics.hud;

import de.ulgu.fkreis.core.lyrics.LyricsModule;
import de.ulgu.fkreis.core.lyrics.config.Animation;
import de.ulgu.fkreis.core.lyrics.render.LyricsView;
import de.ulgu.fkreis.core.lyrics.render.ScreenText;
import de.ulgu.fkreis.core.lyrics.render.Wrap;
import net.labymod.api.client.gui.hud.hudwidget.SimpleHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * HUD-Widget "Lyrics": aktuelle Zeile (lange Zeilen auf zwei Zeilen verteilt), das gesungene Wort
 * farbig markiert, darunter optional die naechste Zeile. In Pausen ein kleiner Equalizer.
 */
public class LyricsWidget extends SimpleHudWidget<LyricsWidgetConfig> {

  private static final float NEXT_SCALE = 0.75F;
  private static final float LINE_GAP = 3F;
  private static final int MAX_CHARS = 42;

  public LyricsWidget() {
    super("fkreis_lyrics", LyricsWidgetConfig.class);
    this.setIcon(Icon.texture(ResourceLocation.create("fkreis", "textures/lyrics/icon.png")));
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean isEditorContext, HudSize size) {
    LyricsView view = LyricsView.current();
    if (view.isEmpty() && isEditorContext) {
      view = LyricsView.preview();
    }
    float s = this.config.size().get();
    boolean bold = this.config.bold().get();
    boolean showNext = this.config.showNext().get() && !view.next().isEmpty();

    int split = Wrap.splitPoint(view.now(), MAX_CHARS);
    String a = Wrap.first(view.now(), split);
    String b = Wrap.second(view.now(), split);
    float lineH = 9F * s;
    float wNow = Math.max(ScreenText.width(context, a, bold), ScreenText.width(context, b, bold)) * s;
    float wNext = showNext ? ScreenText.width(context, view.next(), false) * s * NEXT_SCALE : 0;
    float width = Math.max(60 * s, Math.max(wNow, wNext));
    float hNow = view.visualizer() ? lineH * 1.2F : (split < 0 ? lineH : lineH * 2 + 2 * s);
    float height = hNow + (showNext ? LINE_GAP * s + 9F * s * NEXT_SCALE : 0);
    size.set(width, height);

    if (!phase.canRender()) {
      return;
    }
    float cx = width / 2F;
    Animation anim = view.animate() ? LyricsModule.get().configuration().animation().get() : null;
    if (view.visualizer()) {
      LyricsModule addon = LyricsModule.get();
      ScreenText.visualizer(context, cx, 0, Math.min(width, 70 * s), hNow, 1F,
          addon.engine().tempo(addon.engine().position()));
    } else {
      ScreenText.drawCentered(context, a, Wrap.firstColors(view.nowColors(), split), cx, 0, s, 1F, bold,
          anim, view.nowSince());
      if (split >= 0) {
        ScreenText.drawCentered(context, b, Wrap.secondColors(view.nowColors(), split), cx, lineH + 2 * s, s, 1F,
            bold, anim, Math.max(0, view.nowSince() - 120));
      }
    }
    if (showNext) {
      ScreenText.drawCentered(context, view.next(), view.nextColors(), cx, hNow + LINE_GAP * s,
          s * NEXT_SCALE, 1F, false, null, 0);
    }
  }

  @Override
  public boolean isVisibleInGame() {
    LyricsModule addon = LyricsModule.get();
    return addon != null && addon.configuration().hudOn().get() && addon.shouldShow() && !LyricsView.current().isEmpty();
  }
}
