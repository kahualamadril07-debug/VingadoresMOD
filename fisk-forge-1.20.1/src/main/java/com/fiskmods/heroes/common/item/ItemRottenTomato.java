package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.entity.projectile.EntityRottenTomato;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

public class ItemRottenTomato extends Item {
   public ItemRottenTomato() {
      this.setMaxStackSize(16);
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (!player.capabilities.isCreativeMode) {
         stack.stackSize--;
      }

      world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
      player.swingItem();
      if (!world.isRemote) {
         world.spawnEntityInWorld(new EntityRottenTomato(world, player));
      }

      return stack;
   }
}
