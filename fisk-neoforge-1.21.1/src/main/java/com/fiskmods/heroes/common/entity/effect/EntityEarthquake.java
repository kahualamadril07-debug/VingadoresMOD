package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de EntityEarthquake (1.7.10): extends AbstractEntityCastEffect (hierarquia fiel). Comportamento na fase 3/4. */
public class EntityEarthquake extends AbstractEntityCastEffect {
      // fiel: campos originais do terremoto
   public com.fiskmods.heroes.util.Vectors.Point pos;
   public com.fiskmods.heroes.common.damage.DamageProfile profile;
   public float radius;
   public float knockback;
   public int duration;

   public EntityEarthquake(Level level, net.minecraft.world.entity.LivingEntity entity, Vec3 vec3,
         com.fiskmods.heroes.common.damage.DamageProfile profile, float radius, float knockback, int duration) {
      this(com.fiskmods.heroes.common.entity.SHEntities.GROUND_SHOCKWAVE.get(), level);
      this.profile = profile;
      this.radius = radius;
      this.knockback = knockback;
      this.duration = duration;
      this.casterEntity = entity;
      this.setPos(vec3.x, vec3.y, vec3.z);
   }

   public EntityEarthquake(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados definidos no comportamento completo (fase 3)
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }
}
