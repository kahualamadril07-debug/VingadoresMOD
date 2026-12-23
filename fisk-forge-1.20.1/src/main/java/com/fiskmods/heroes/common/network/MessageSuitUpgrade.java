package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.container.ContainerSuitAugmentor;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.player.Player;

public class MessageSuitUpgrade extends AbstractMessage<MessageSuitUpgrade> {
   private int id;
   private int index;

   public MessageSuitUpgrade() {
   }

   public MessageSuitUpgrade(Player player, int buttonIndex) {
      this.id = player.getEntityId();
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
      Player player = this.getPlayer(this.id);
      if (player != null && player.openContainer instanceof ContainerSuitAugmentor) {
         ((ContainerSuitAugmentor)player.openContainer).upgradeSuit(this.index);
      }
   }
}
