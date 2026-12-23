package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.projectile.EntityProjectile;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;

public class ModifierArrowCatching extends Modifier {
   public ModifierArrowCatching() {
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      ItemStack heldItem = entity.getHeldItem();
      Entity projectile = source.getSourceOfDamage();
      if (projectile instanceof AbstractArrow
         && !(projectile instanceof EntityProjectile)
         && heldItem == null
         && FiskServerUtils.isEntityLookingAt(entity, projectile)
         && this.canCatchArrow(entity, projectile)) {
         if (!entity.worldObj.isRemote) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.CATCH);
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean canCatchArrow(LivingEntity entity, Entity projectile) {
      if (projectile instanceof EntityTrickArrow) {
         return ((EntityTrickArrow)projectile).onCaught(entity);
      }

      ItemStack arrowItem = new ItemStack(Items.arrow);
      if (arrowItem != null) {
         arrowItem.stackSize = 1;
         entity.setCurrentItemOrArmor(0, arrowItem);
      }

      projectile.setDead();
      return true;
   }
}
