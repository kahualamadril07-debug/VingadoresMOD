package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageSuitUpgrade (1.7.10): upgrade do suit augmentor (cliente -> servidor). */
public class MessageSuitUpgrade extends AbstractMessage<MessageSuitUpgrade> {
   private int id;
   private int index;

   public MessageSuitUpgrade() {
   }

   public MessageSuitUpgrade(Player player, int buttonIndex) {
      this.id = player.getId();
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
      Player player = this.getSender(this.id);
      if (player != null) {
         // NOTA (1.21.1): ContainerSuitAugmentor (menus GUI) ainda nao portado (Fase 6 GUI) — o dispatch original ia para
         // (( ContainerSuitAugmentor) player.containerMenu).upgradeSuit(this.index); codec e resolucao do jogador fieis.
      }
   }
}
