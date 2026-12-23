package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.google.common.collect.Iterables;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemCreetleChip extends ItemFood {
   public ItemCreetleChip() {
      super(1, 20.0F, false);
   }

   protected void func_77849_c(ItemStack stack, World world, EntityPlayer player) {
      if (!world.field_72995_K && world.field_73012_v.nextFloat() < 0.4F) {
         StatEffect effect = (StatEffect)Iterables.get(StatEffect.REGISTRY.getValues(), world.field_73012_v.nextInt(StatEffect.REGISTRY.getValues().size()));
         StatusEffect.add(player, effect, (int)(140.0F + 160.0F * world.field_73012_v.nextFloat()), 0);
      }
   }

   public int func_77626_a(ItemStack stack) {
      return 10;
   }
}
