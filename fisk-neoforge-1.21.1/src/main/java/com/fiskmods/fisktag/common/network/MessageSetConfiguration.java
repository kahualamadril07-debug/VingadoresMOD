package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageSetConfiguration (fisktag 1.7.10): chave de configuração ativa do mundo (null = vazia no fio). */
public class MessageSetConfiguration extends AbstractMessage<MessageSetConfiguration> {
   private String key;

   public MessageSetConfiguration() {
   }

   public MessageSetConfiguration(String key) {
      this.key = key;
   }

   public void fromBytes(ByteBuf buf) {
      if ((this.key = SaveHelper.readUTF8String(buf)).isEmpty()) {
         this.key = null;
      }
   }

   public void toBytes(ByteBuf buf) {
      SaveHelper.writeUTF8String(buf, this.key != null ? this.key : "");
   }

   @Override
   public void receive() {
      FTMapData.get(this.getWorld()).setConfig(this.key);
   }
}
