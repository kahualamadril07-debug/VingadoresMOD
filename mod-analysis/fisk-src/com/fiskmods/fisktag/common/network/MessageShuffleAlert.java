package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.client.gui.HudElementAlerts;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.resources.I18n;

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
         I18n.func_135052_a("fisktag.ingame.gamemode.shuffle.line1", new Object[0]),
         I18n.func_135052_a("fisktag.ingame.gamemode.shuffle.line2", new Object[0])
      );
   }
}
