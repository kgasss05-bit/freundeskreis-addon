package de.ulgu.fkreis.core.tag;

import de.ulgu.fkreis.core.FkreisAddon;
import java.util.UUID;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.network.NetworkPlayerInfo;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.render.PlayerNameTagRenderEvent;

/** Faerbt den Namen ueber dem Kopf (und in der Tab-Liste) in der gewaehlten Farbe oder dem gewaehlten Effekt. */
public class NameTagListener {

  private final FkreisAddon addon;

  public NameTagListener(FkreisAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onNameTag(PlayerNameTagRenderEvent event) {
    if (!this.addon.on()) {
      return;
    }
    NetworkPlayerInfo info = event.getPlayerInfo();
    if (info == null || info.profile() == null) {
      return;
    }
    UUID uuid = info.profile().getUniqueId();
    String name = info.profile().getUsername();
    if (uuid == null || name == null || (de.ulgu.fkreis.api.VanisherState.isHidden(uuid) && !uuid.equals(de.ulgu.fkreis.core.net.Net.self()))) {
      return;
    }
    String choice = this.addon.net().nameTags().choiceOf(uuid);
    if (choice.isEmpty()) {
      return;
    }
    Component colored = NameFx.render(name, choice, System.currentTimeMillis());
    if (colored != null) {
      event.setNameTag(colored);
    }
  }
}
