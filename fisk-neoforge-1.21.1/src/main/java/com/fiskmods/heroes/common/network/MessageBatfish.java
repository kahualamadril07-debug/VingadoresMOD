// Port fiel do original 1.7.10 (Fase 5f) - triggers do Batfish (transporte na Fase 7).
package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.var.Vars;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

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
               SHAchievements.BATFISH.award(player);
               break;
            case 1:
               SHAchievements.SPODERMEN.award(player);
               Vars.SPODERMEN.set(player, true).sync();
         }
      }
   }
}
