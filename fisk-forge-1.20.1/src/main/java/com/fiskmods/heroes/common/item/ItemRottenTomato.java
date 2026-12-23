package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.entity.projectile.EntityRottenTomato;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemRottenTomato extends Item {
   public ItemRottenTomato() {
      this.setMaxStackSize(16);
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (!player.getAbilities.instabuild) {
         stack.stackSize--;
      }

      world.playSound(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
      player.swingItem();
      if (!world.isClientSide) {
         world.addFreshEntity(new EntityRottenTomato(world, player));
      }

      return stack;
   }
}
