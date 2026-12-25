package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.google.common.collect.Iterables;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.common.compat.item.ItemFood;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemCreetleChip extends ItemFood {
   public ItemCreetleChip() {
      super(1, 20.0F, false);
   }

   protected void onFoodEaten(ItemStack stack, Level world, Player player) {
      if (!world.isClientSide && world.random.nextFloat() < 0.4F) {
         StatEffect effect = (StatEffect)Iterables.get(StatEffect.REGISTRY.getValues(), world.random.nextInt(StatEffect.REGISTRY.getValues().size()));
         StatusEffect.add(player, effect, (int)(140.0F + 160.0F * world.random.nextFloat()), 0);
      }
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 10;
   }
}
