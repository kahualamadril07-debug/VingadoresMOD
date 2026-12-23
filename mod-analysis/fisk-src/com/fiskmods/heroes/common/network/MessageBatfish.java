package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.var.Vars;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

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
      EntityPlayer player = this.getPlayer();
      if (player != null) {
         switch (this.action) {
            case 0:
               player.func_71029_a(SHAchievements.BATFISH);
               break;
            case 1:
               player.func_71029_a(SHAchievements.SPODERMEN);
               Vars.SPODERMEN.set(player, true).sync();
         }
      }
   }
}
