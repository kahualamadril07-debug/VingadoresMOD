package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTClassData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.player.Player;

public class MessageSelectClass extends AbstractMessage<MessageSelectClass> {
   private FTClassData classData;

   public MessageSelectClass() {
   }

   public MessageSelectClass(FTClassData classData) {
      this.classData = classData;
   }

   public void fromBytes(ByteBuf buf) {
      this.classData = new FTClassData();
      this.classData.fromBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      this.classData.toBytes(buf);
   }

   @Override
   public void receive() {
      Player sender = this.context.getServerHandler().playerEntity;
      FTPlayerData data = FTPlayerData.getData(sender);
      data.classData.copyFrom(this.classData);
   }
}
