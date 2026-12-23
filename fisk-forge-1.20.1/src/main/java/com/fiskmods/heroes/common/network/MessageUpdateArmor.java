package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MessageUpdateArmor extends AbstractMessage<MessageUpdateArmor> {
   private int id;
   private ItemStack[] armor = new ItemStack[4];

   public MessageUpdateArmor() {
   }

   public MessageUpdateArmor(Player player) {
      this.id = player.getEntityId();
      this.armor = player.inventory.armorInventory;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();

      for (int i = 0; i < this.armor.length; i++) {
         this.armor[i] = ByteBufUtils.readItemStack(buf);
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);

      for (ItemStack stack : this.armor) {
         ByteBufUtils.writeItemStack(buf, stack);
      }
   }

   @Override
   public void receive() {
      Player player = this.getPlayer(this.id);
      if (player != null) {
         player.inventory.armorInventory = this.armor;
      }
   }
}
