package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

public class MessageSetConfiguration extends AbstractMessage<MessageSetConfiguration> {
   private String key;

   public MessageSetConfiguration() {
   }

   public MessageSetConfiguration(String key) {
      this.key = key;
   }

   public void fromBytes(ByteBuf buf) {
      if ((this.key = ByteBufUtils.readUTF8String(buf)).isEmpty()) {
         this.key = null;
      }
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.key != null ? this.key : "");
   }

   @Override
   public void receive() {
      FTMapData.get(this.getWorld()).setConfig(this.key);
   }
}
