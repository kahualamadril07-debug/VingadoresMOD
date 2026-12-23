package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

public class MessageSelectWeapon extends AbstractMessage<MessageSelectWeapon> {
   private String key;

   public MessageSelectWeapon() {
   }

   public MessageSelectWeapon(String key) {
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
      FTPlayerData data = FTPlayerData.getData(this.getPlayer());
      data.weapon.set(this.key);
   }
}
