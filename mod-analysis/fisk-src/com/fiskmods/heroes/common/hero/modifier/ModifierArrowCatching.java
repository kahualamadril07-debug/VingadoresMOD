package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.projectile.EntityProjectile;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public class ModifierArrowCatching extends Modifier {
   public ModifierArrowCatching() {
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      ItemStack heldItem = entity.func_70694_bm();
      Entity projectile = source.func_76364_f();
      if (projectile instanceof EntityArrow
         && !(projectile instanceof EntityProjectile)
         && heldItem == null
         && FiskServerUtils.isEntityLookingAt(entity, projectile)
         && this.canCatchArrow(entity, projectile)) {
         if (!entity.field_70170_p.field_72995_K) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.CATCH);
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean canCatchArrow(EntityLivingBase entity, Entity projectile) {
      if (projectile instanceof EntityTrickArrow) {
         return ((EntityTrickArrow)projectile).onCaught(entity);
      }

      ItemStack arrowItem = new ItemStack(Items.field_151032_g);
      if (arrowItem != null) {
         arrowItem.field_77994_a = 1;
         entity.func_70062_b(0, arrowItem);
      }

      projectile.func_70106_y();
      return true;
   }
}
