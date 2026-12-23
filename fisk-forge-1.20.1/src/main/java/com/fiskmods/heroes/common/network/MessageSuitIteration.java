package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.container.ContainerSuitIterator;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.player.Player;

public class MessageSuitIteration extends AbstractMessage<MessageSuitIteration> {
   private int id;
   private int iterationId;

   public MessageSuitIteration() {
   }

   public MessageSuitIteration(Player player, int iteration) {
      this.id = player.getEntityId();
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
      Player player = this.getPlayer(this.id);
      if (player != null && player.openContainer instanceof ContainerSuitIterator) {
         ((ContainerSuitIterator)player.openContainer).updateIteration(this.iterationId);
      }
   }
}
