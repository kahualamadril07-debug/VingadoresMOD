package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.client.gui.GuiSelectWeapon;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageLoadoutOverride (fisktag 1.7.10): loadout forçado (GamemodeLuckOfTheDraw).
 *  NOTA (1.21.1): o GuiSelectWeapon do cliente ainda nao existe no port (GUI fisktag é lote
 *  próprio) — o receive apenas desserializa, como no original. */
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
      if ((this.weaponKey = SaveHelper.readUTF8String(buf)).isEmpty()) {
         this.weaponKey = null;
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.classIndex);
      SaveHelper.writeUTF8String(buf, this.weaponKey != null ? this.weaponKey : "");
   }

   @Override
   public void receive() {
      GuiSelectWeapon.INSTANCE.weaponOverride.set(this.weaponKey);
      GuiSelectWeapon.INSTANCE.classOverride = this.classIndex;
   }
}
