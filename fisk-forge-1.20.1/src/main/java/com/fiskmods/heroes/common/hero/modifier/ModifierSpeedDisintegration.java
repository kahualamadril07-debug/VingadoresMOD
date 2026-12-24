package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ModifierSpeedDisintegration extends Modifier {
   private final WeakHashMap<Entity, Float> distanceWalked = new WeakHashMap<>();
   private final WeakHashMap<Entity, Vec3> prevPos = new WeakHashMap<>();

   public ModifierSpeedDisintegration() {
      this.setFormatting("power.property.disintegration", PowerProperty.FACTOR, ItemStack.field_111284_a::format);
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.START && !entity.level.isClientSide) {
         Vec3 v = Vec3.create(entity.getX(), entity.getY(), entity.getZ());
         Vec3 v1 = this.prevPos.get(entity);
         float f = this.distanceWalked.getOrDefault(entity, 0.0F);
         if (enabled && v1 != null && (f = (float)(f + v.distanceTo(v1))) > 0.0F) {
            float f1 = entry.get(PowerProperty.FACTOR);

            while (f >= f1) {
               f -= f1;
               entity.hurtResistantTime = 0;
               double[] motion = new double[]{entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z};
               entity.hurt(ModDamageSources.DISINTEGRATE, 1.0F);
               entity.motionX = motion[0];
               entity.motionY = motion[1];
               entity.motionZ = motion[2];
            }
         }

         this.distanceWalked.put(entity, Math.max(f - 1.0F, 0.0F));
         this.prevPos.put(entity, v);
      }
   }
}
