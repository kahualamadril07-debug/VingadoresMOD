package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.projectile.EntityProjectile;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Port fiel de ModifierArrowCatching (1.7.10): aparar flechas (Gavião Arqueiro) — lógica original integral. */
public class ModifierArrowCatching extends Modifier {
   public ModifierArrowCatching() {
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      ItemStack heldItem = entity.getMainHandItem();
      Entity projectile = source.getEntity(); // fiel: func_76364_f() = directEntity
      if (projectile instanceof AbstractArrow
         && !(projectile instanceof EntityProjectile)
         && heldItem.isEmpty()
         && FiskServerUtils.isEntityLookingAt(entity, projectile)
         && this.canCatchArrow(entity, projectile)) {
         if (!entity.level().isClientSide()) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.CATCH);
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean canCatchArrow(LivingEntity entity, Entity projectile) {
      if (projectile instanceof EntityTrickArrow arrow) {
         return arrow.onCaught(entity);
      }

      ItemStack arrowItem = new ItemStack(Items.ARROW);
      entity.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, arrowItem); // fiel: func_70062_b(0, ...)
      projectile.discard(); // fiel: func_70106_y()
      return true;
   }
}
