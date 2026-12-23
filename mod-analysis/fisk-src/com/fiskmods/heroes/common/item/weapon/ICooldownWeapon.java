package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public interface ICooldownWeapon {
   int getCooldownTime(ItemStack var1, EntityLivingBase var2, Hero var3);

   static DataVar.DataResult setRecoil(EntityLivingBase entity, ItemStack stack, Hero hero) {
      if (stack != null && stack.func_77973_b() instanceof ICooldownWeapon) {
         int time = ((ICooldownWeapon)stack.func_77973_b()).getCooldownTime(stack, entity, hero);
         Vars.PREV_WEAPON_COOLDOWN.set(entity, time);
      }

      return Vars.RECOIL.set(entity, 1.0F);
   }

   static DataVar.DataResult setRecoil(EntityLivingBase entity, ItemStack stack) {
      return setRecoil(entity, stack, HeroTracker.get(entity));
   }
}
