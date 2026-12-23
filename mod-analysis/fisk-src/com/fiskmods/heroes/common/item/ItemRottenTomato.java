package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.entity.projectile.EntityRottenTomato;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemRottenTomato extends Item {
   public ItemRottenTomato() {
      this.func_77625_d(16);
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (!player.field_71075_bZ.field_75098_d) {
         stack.field_77994_a--;
      }

      world.func_72956_a(player, "random.bow", 0.5F, 0.4F / (field_77697_d.nextFloat() * 0.4F + 0.8F));
      player.func_71038_i();
      if (!world.field_72995_K) {
         world.func_72838_d(new EntityRottenTomato(world, player));
      }

      return stack;
   }
}
