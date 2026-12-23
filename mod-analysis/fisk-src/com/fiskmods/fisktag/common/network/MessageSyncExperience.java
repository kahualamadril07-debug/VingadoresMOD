package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class MessageSyncExperience extends AbstractMessage<MessageSyncExperience> {
   private int id;
   private Experience experience;

   public MessageSyncExperience() {
   }

   public MessageSyncExperience(EntityPlayer player, Experience experience) {
      this.id = player.func_145782_y();
      this.experience = experience;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.experience = new ExperienceImpl();
      this.experience.fromBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      this.experience.toBytes(buf);
   }

   @Override
   public void receive() {
      EntityPlayer player = this.getPlayer(this.id);
      if (player != null) {
         FTPlayerData.getData(player).getExperience().copyFrom(this.experience);
      }
   }
}
