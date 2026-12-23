package com.fiskmods.heroes.common.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class MessageUpdateArmor extends AbstractMessage<MessageUpdateArmor> {
   private int id;
   private ItemStack[] armor = new ItemStack[4];

   public MessageUpdateArmor() {
   }

   public MessageUpdateArmor(EntityPlayer player) {
      this.id = player.func_145782_y();
      this.armor = player.field_71071_by.field_70460_b;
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
      EntityPlayer player = this.getPlayer(this.id);
      if (player != null) {
         player.field_71071_by.field_70460_b = this.armor;
      }
   }
}
