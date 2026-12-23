package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.container.ContainerSuitAugmentor;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class MessageSuitUpgrade extends AbstractMessage<MessageSuitUpgrade> {
   private int id;
   private int index;

   public MessageSuitUpgrade() {
   }

   public MessageSuitUpgrade(EntityPlayer player, int buttonIndex) {
      this.id = player.func_145782_y();
      this.index = buttonIndex;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.index = buf.readByte();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.index);
   }

   @Override
   public void receive() {
      EntityPlayer player = this.getPlayer(this.id);
      if (player != null && player.field_71070_bA instanceof ContainerSuitAugmentor) {
         ((ContainerSuitAugmentor)player.field_71070_bA).upgradeSuit(this.index);
      }
   }
}
