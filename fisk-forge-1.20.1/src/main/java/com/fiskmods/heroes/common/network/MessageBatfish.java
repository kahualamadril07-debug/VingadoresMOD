package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.var.Vars;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.player.Player;

public class MessageBatfish extends AbstractMessage<MessageBatfish> {
   private int action;

   public MessageBatfish() {
   }

   public MessageBatfish(int action) {
      this.action = action;
   }

   public void fromBytes(ByteBuf buf) {
      this.action = buf.readByte();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.action);
   }

   @Override
   public void receive() {
      Player player = this.getPlayer();
      if (player != null) {
         switch (this.action) {
            case 0:
               player.triggerAchievement(SHAchievements.BATFISH);
               break;
            case 1:
               player.triggerAchievement(SHAchievements.SPODERMEN);
               Vars.SPODERMEN.set(player, true).sync();
         }
      }
   }
}
