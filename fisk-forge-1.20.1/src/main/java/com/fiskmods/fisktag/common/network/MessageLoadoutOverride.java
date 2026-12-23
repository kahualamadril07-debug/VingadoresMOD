package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.client.gui.GuiSelectWeapon;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

public class MessageLoadoutOverride extends AbstractMessage<MessageLoadoutOverride> {
   private String weaponKey;
   private int classIndex;

   public MessageLoadoutOverride() {
   }

   public MessageLoadoutOverride(int index, String weaponKey) {
      this.classIndex = index;
      this.weaponKey = weaponKey;
   }

   public void fromBytes(ByteBuf buf) {
      this.classIndex = buf.readUnsignedByte();
      if ((this.weaponKey = ByteBufUtils.readUTF8String(buf)).isEmpty()) {
         this.weaponKey = null;
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.classIndex);
      ByteBufUtils.writeUTF8String(buf, this.weaponKey != null ? this.weaponKey : "");
   }

   @Override
   public void receive() {
      GuiSelectWeapon.INSTANCE.weaponOverride.set(this.weaponKey);
      GuiSelectWeapon.INSTANCE.classOverride = this.classIndex;
   }
}
