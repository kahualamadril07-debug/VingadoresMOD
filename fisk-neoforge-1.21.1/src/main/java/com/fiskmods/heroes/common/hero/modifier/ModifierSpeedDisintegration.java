package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierSpeedDisintegration (1.7.10): desintegração por velocidade (Flash) — lógica original integral. */
public class ModifierSpeedDisintegration extends Modifier {
   private final WeakHashMap<Entity, Float> distanceWalked = new WeakHashMap<>();
   private final WeakHashMap<Entity, Vec3> prevPos = new WeakHashMap<>();

   public ModifierSpeedDisintegration() {
      this.setFormatting("power.property.disintegration", PowerProperty.FACTOR, t -> String.format("%.1f", t));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.START && !entity.level().isClientSide()) {
         Vec3 v = entity.position();
         Vec3 v1 = this.prevPos.get(entity);
         float f = this.distanceWalked.getOrDefault(entity, 0.0F);
         if (enabled && v1 != null && (f = (float)(f + v.distanceTo(v1))) > 0.0F) {
            float f1 = entry.get(PowerProperty.FACTOR);

            while (f >= f1) {
               f -= f1;
               entity.invulnerableTime = 0; // fiel: field_70172_ad = invulnerableTime
               Vec3 motion = entity.getDeltaMovement();
               entity.hurt(ModDamageSources.DISINTEGRATE.apply(entity), 1.0F);
               entity.setDeltaMovement(motion);
            }
         }

         this.distanceWalked.put(entity, Math.max(f - 1.0F, 0.0F));
         this.prevPos.put(entity, v);
      }
   }
}
