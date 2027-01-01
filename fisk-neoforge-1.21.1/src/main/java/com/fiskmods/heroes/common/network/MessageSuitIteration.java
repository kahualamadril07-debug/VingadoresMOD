package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageSuitIteration (1.7.10): iteracao do suit iterator (cliente -> servidor). */
public class MessageSuitIteration extends AbstractMessage<MessageSuitIteration> {
   private int id;
   private int iterationId;

   public MessageSuitIteration() {
   }

   public MessageSuitIteration(Player player, int iteration) {
      this.id = player.getId();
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
      Player player = this.getSender(this.id);
      if (player != null) {
         // NOTA (1.21.1): ContainerSuitIterator (menus GUI) ainda nao portado (Fase 6 GUI) — o dispatch original ia para
         // (( ContainerSuitIterator) player.containerMenu).updateIteration(this.iterationId); codec e resolucao do jogador fieis.
      }
   }
}
