package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public interface ShieldInfo {
   ShieldInfo DEFAULT = new DefaultShieldInfo();

   void onShieldHit(EntityLivingBase var1, ItemStack var2, float var3, boolean var4);

   Shield getShield();

   Coverage getCoverage();

   float getKnockback();

   ShieldInfo.ShieldType getShieldType();

   @Nullable
   static ShieldInfo from(EntityLivingBase entity, Hero hero) {
      ModifierEntry e;
      return hero != null && (e = hero.getEnabledModifier(entity, Modifier.SHIELD)) != null ? new SuitShieldInfo(e) : null;
   }

   @Nullable
   static ShieldInfo from(ItemStack stack) {
      return stack != null && stack.func_77973_b() instanceof ShieldInfoProvider ? ((ShieldInfoProvider)stack.func_77973_b()).getShieldInfo(stack) : null;
   }

   enum ShieldType {
      SUIT,
      ITEM;

      ShieldType() {
      }
   }
}
