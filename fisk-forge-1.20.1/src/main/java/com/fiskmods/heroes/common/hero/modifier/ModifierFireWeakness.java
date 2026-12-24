package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.command.IEntitySelector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;

public class ModifierFireWeakness extends Modifier {
   public ModifierFireWeakness() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && !entity.level.isClientSide) {
         boolean flag = entity.isBurning();
         float radius;
         if (!flag && (radius = entry.get(PowerProperty.RADIUS)) > 0.0F) {
            AABB aabb = entity.getBoundingBox().expand(radius, radius, radius);
            flag = entity.level.func_147470_e(aabb);
            if (!flag) {
               for (Entity target : entity.level.selectEntitiesWithinAABB(Entity.class, aabb, IEntitySelector.selectAnything)) {
                  if (target.isBurning() && !(target instanceof HangingEntity)) {
                     flag = true;
                     break;
                  }
               }
            }
         }

         if (flag) {
            int duration = entry.get(PowerProperty.DURATION);
            if (duration > 0) {
               if (!entity.isPotionActive(MobEffect.confusion)) {
                  entry.dispatchSoundAtEntity(entity, SoundTrigger.INFLICT);
               }

               entity.addPotionEffect(new MobEffectInstance(MobEffect.confusion.id, duration, 0));
               entity.addPotionEffect(new MobEffectInstance(MobEffect.moveSlowdown.id, duration, 3));
               entity.addPotionEffect(new MobEffectInstance(MobEffect.weakness.id, duration, 2));
            }
         }
      }
   }

   @Override
   public float damageReduction(LivingEntity entity, Hero hero, ModifierEntry entry, DamageSource source, float reduction) {
      return source.isFireDamage() ? reduction / 2.0F : reduction;
   }
}
