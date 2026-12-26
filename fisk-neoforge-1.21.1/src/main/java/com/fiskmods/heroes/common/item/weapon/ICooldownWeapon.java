package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ICooldownWeapon (1.7.10): armas com recuo/cooldown via Vars.RECOIL. */
public interface ICooldownWeapon {
   int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero);

   static DataVar.DataResult setRecoil(LivingEntity entity, ItemStack stack, Hero hero) {
      if (stack != null && stack.getItem() instanceof ICooldownWeapon) {
         int time = ((ICooldownWeapon) stack.getItem()).getCooldownTime(stack, entity, hero);
         Vars.PREV_WEAPON_COOLDOWN.set(entity, time);
      }

      return Vars.RECOIL.set(entity, 1.0F);
   }

   static DataVar.DataResult setRecoil(LivingEntity entity, ItemStack stack) {
      return setRecoil(entity, stack, HeroTracker.get(entity));
   }
}
