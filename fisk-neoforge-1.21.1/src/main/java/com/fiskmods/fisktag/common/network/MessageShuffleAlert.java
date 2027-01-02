package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.client.gui.HudElementAlerts;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.common.network.AbstractMessage;
import net.minecraft.client.resources.language.I18n;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageShuffleAlert (fisktag 1.7.10): alerta de embaralhamento (GamemodeShuffle).
 *  NOTA (1.21.1): o HudElementAlerts do cliente ainda nao existe no port (HUD fisktag é lote
 *  próprio) — o receive é no-op como o wire vazio do original. */
public class MessageShuffleAlert extends AbstractMessage<MessageShuffleAlert> {
   public MessageShuffleAlert() {
   }

   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   @Override
   public void receive() {
      int color = ScoreTeam.optional(this.getPlayer()).map(FTTeam::getUIColor, 16777215);
      HudElementAlerts.addAlert(
         color,
         I18n.get("fisktag.ingame.gamemode.shuffle.line1"),
         I18n.get("fisktag.ingame.gamemode.shuffle.line2")
      );
   }
}
