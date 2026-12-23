package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import java.util.Set;

public class MessageUpdateUnlockedSuits extends AbstractMessage<MessageUpdateUnlockedSuits> {
   private Set<String> unlocked;

   public MessageUpdateUnlockedSuits() {
   }

   public MessageUpdateUnlockedSuits(Set<String> set) {
      this.unlocked = set;
   }

   public void fromBytes(ByteBuf buf) {
      this.unlocked = new HashSet<>();
      int i = buf.readShort() & '\uffff';

      for (int j = 0; j < i; j++) {
         this.unlocked.add(ByteBufUtils.readUTF8String(buf));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeShort(this.unlocked.size());
      this.unlocked.forEach(t -> ByteBufUtils.writeUTF8String(buf, t));
   }

   @Override
   public void receive() {
      FabricatorData.get(this.getPlayer()).setUnlocks(this.unlocked);
   }
}
