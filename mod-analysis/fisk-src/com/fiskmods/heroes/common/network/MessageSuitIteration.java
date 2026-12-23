package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.container.ContainerSuitIterator;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class MessageSuitIteration extends AbstractMessage<MessageSuitIteration> {
   private int id;
   private int iterationId;

   public MessageSuitIteration() {
   }

   public MessageSuitIteration(EntityPlayer player, int iteration) {
      this.id = player.func_145782_y();
      this.iterationId = iteration;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.iterationId = buf.readByte();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.iterationId);
   }

   @Override
   public void receive() {
      EntityPlayer player = this.getPlayer(this.id);
      if (player != null && player.field_71070_bA instanceof ContainerSuitIterator) {
         ((ContainerSuitIterator)player.field_71070_bA).updateIteration(this.iterationId);
      }
   }
}
