package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTClassData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageSelectClass (fisktag 1.7.10): o cliente escolhe classe/alt no servidor. */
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
      // fiel: original usa o jogador da conexão (getServerHandler().player); aqui o sender do payload
      FTPlayerData.getData(this.sender).classData.copyFrom(this.classData);
   }
}
