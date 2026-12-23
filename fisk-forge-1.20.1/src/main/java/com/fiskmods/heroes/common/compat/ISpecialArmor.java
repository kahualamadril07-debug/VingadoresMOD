package com.fiskmods.heroes.common.compat;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel da interface ISpecialArmor (Forge 1.7.10, removido no Forge moderno). */
public interface ISpecialArmor {
   ISpecialArmor.ArmorProperties getProperties(LivingEntity player, ItemStack armor, DamageSource source, double damage, int slot);

   int getArmorDisplay(Player player, ItemStack armor, int slot);

   void damageArmor(LivingEntity entity, ItemStack stack, DamageSource source, int damage, int slot);

   class ArmorProperties {
      public int Priority = 0;
      public int Slot;
      public double AbsorbRatio;
      public double AbsorbMax;
      public boolean Absorb = true;

      public ArmorProperties(int priority, double ratio, double max) {
         this.Priority = priority;
         this.AbsorbRatio = ratio;
         this.AbsorbMax = max;
      }

      public static ArmorProperties AddArmorProperties(ArmorProperties a, ArmorProperties b) {
         double max = a.AbsorbMax + b.AbsorbMax;
         double ratio = (a.AbsorbRatio * a.AbsorbMax + b.AbsorbRatio * b.AbsorbMax) / (a.AbsorbMax + b.AbsorbMax + 1.0E-6);
         return new ArmorProperties(Math.max(a.Priority, b.Priority), ratio, max);
      }
   }
}
