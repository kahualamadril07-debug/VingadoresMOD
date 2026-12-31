package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.entity.SHEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// fiel: EntityGravityWave original (1.7.10) integral — no primeiro tick, aplica a gravidade do
// SHMapData a tudo no raio (menos o caster e quem ele estiver montando, salvo includeCaster) e
// vive 30 ticks. O spawn-data 1.7 (caster do pai + radius/gravity/sideHit/includeCaster) vira
// dado sincronizado.
public class EntityGravityWave extends AbstractEntityCastEffect {
   private static final EntityDataAccessor<Float> RADIUS_ID = SynchedEntityData.defineId(EntityGravityWave.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> GRAVITY_ID = SynchedEntityData.defineId(EntityGravityWave.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> SIDE_ID = SynchedEntityData.defineId(EntityGravityWave.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> INCLUDE_ID = SynchedEntityData.defineId(EntityGravityWave.class, EntityDataSerializers.BOOLEAN);

   public float radius;
   public float gravity;
   public int sideHit;
   public boolean includeCaster;

   public EntityGravityWave(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: EntityGravityWave(World, caster, vec3, side, r, amount, include)
   public EntityGravityWave(Level level, LivingEntity caster, Vec3 vec3, int side, float r, float amount, boolean include) {
      this(SHEntities.GRAVITY_WAVE.get(), level);
      this.casterEntity = caster;
      this.setPos(vec3.x, vec3.y, vec3.z);
      this.radius = r;
      this.gravity = amount;
      this.sideHit = side;
      this.includeCaster = include;
      this.syncCasterEntity();
      this.entityData.set(RADIUS_ID, r);
      this.entityData.set(GRAVITY_ID, amount);
      this.entityData.set(SIDE_ID, side);
      this.entityData.set(INCLUDE_ID, include);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(RADIUS_ID, 0.0F);
      builder.define(GRAVITY_ID, 0.0F);
      builder.define(SIDE_ID, 0);
      builder.define(INCLUDE_ID, false);
   }

   // fiel: func_70071_h_ (onUpdate) — a onda de gravidade no primeiro tick
   @Override
   public void tick() {
      super.tick();
      this.resolveCasterEntity();
      this.radius = this.entityData.get(RADIUS_ID);
      this.gravity = this.entityData.get(GRAVITY_ID);
      this.sideHit = this.entityData.get(SIDE_ID);
      this.includeCaster = this.entityData.get(INCLUDE_ID);
      if (this.tickCount == 1) {
         SHMapData data = SHMapData.get(this.level());
         AABB aabb = this.getBoundingBox().inflate(this.radius);

         for (Entity entity : this.level().getEntities(this, aabb)) {
            if (this.includeCaster || (entity != this.casterEntity && !entity.getPassengers().contains(this.casterEntity))) {
               data.setGravity(entity, this.gravity);
            }
         }
      }

      if (this.tickCount > 30) {
         this.discard();
      }
   }

   // fiel: func_70039_c/func_70037_a do original — sem persistência além do spawn
   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
   }
}
