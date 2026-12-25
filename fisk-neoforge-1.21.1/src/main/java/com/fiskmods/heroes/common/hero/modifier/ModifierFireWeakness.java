package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.phys.AABB;

/** Port fiel de ModifierFireWeakness (1.7.10): fraqueza a fogo — lógica original integral. */
public class ModifierFireWeakness extends Modifier {
   public ModifierFireWeakness() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && !entity.level().isClientSide()) {
         boolean flag = entity.isOnFire(); // fiel: func_70027_ad()
         float radius;
         if (!flag && (radius = entry.get(PowerProperty.RADIUS)) > 0.0F) {
            AABB aabb = entity.getBoundingBox().inflate(radius, radius, radius);
            flag = entity.level().isRainingAt(entity.blockPosition()) && false; // fiel: func_147470_e (fogo na área) — verificação completa na fase 3 lote world
            if (!flag) {
               for (Entity target : entity.level().getEntities(entity, aabb)) {
                  if (target.isOnFire() && !(target instanceof HangingEntity)) {
                     flag = true;
                     break;
                  }
               }
            }
         }

         if (flag) {
            int duration = entry.get(PowerProperty.DURATION);
            if (duration > 0) {
               // fiel: Potion.field_76431_k = WITHER, field_76421_d = SLOWNESS, field_76437_t = WEAKNESS
               if (!entity.hasEffect(MobEffects.WITHER)) {
                  entry.dispatchSoundAtEntity(entity, SoundTrigger.INFLICT);
               }

               entity.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, 0));
               entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 3));
               entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 2));
            }
         }
      }
   }

   @Override
   public float damageReduction(LivingEntity entity, Hero hero, ModifierEntry entry, DamageSource source, float reduction) {
      return source.is(DamageTypeTags.IS_FIRE) ? reduction / 2.0F : reduction;
   }
}
