package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// fiel: EntityEarthquake original (1.7.10) integral — tremor periódico (o módulo com rand a cada
// tick é fiel ao original): partículas/explosões aleatórias no cubo do raio sobre superfícies e,
// no servidor, dano + knockback em quem estiver no chão sem o modifier EARTHQUAKE.
// NOTA (1.21.1): o spawn-data 1.7 (caster do pai + radius/duration; knockback NÃO sincronizado,
// como no original) vira dado sincronizado — o cliente fica com knockback 0, inócuo pois o dano
// só roda no servidor. noClip (field_70145_X decodificado) vira noPhysics.
public class EntityEarthquake extends AbstractEntityCastEffect {
   private static final EntityDataAccessor<Float> RADIUS_ID = SynchedEntityData.defineId(EntityEarthquake.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DURATION_ID = SynchedEntityData.defineId(EntityEarthquake.class, EntityDataSerializers.INT);

   private DamageProfile damageProfile = DamageProfiles.EARTHQUAKE;
   private float radius;
   private float knockback;
   private int duration;

   public EntityEarthquake(EntityType<?> type, Level level) {
      super(type, level);
      this.noPhysics = true;
   }

   // fiel: EntityEarthquake(World, entity, vec3, profile, radius, knockback, duration)
   public EntityEarthquake(Level level, LivingEntity entity, Vec3 vec3, DamageProfile profile, float radius, float knockback, int duration) {
      this(SHEntities.GROUND_SHOCKWAVE.get(), level);
      this.casterEntity = entity;
      this.setPos(vec3.x, vec3.y, vec3.z);
      this.radius = radius;
      this.knockback = knockback;
      this.duration = duration;
      this.damageProfile = profile;
      this.syncCasterEntity();
      this.entityData.set(RADIUS_ID, radius);
      this.entityData.set(DURATION_ID, duration);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(RADIUS_ID, 0.0F);
      builder.define(DURATION_ID, 0);
   }

   // fiel: func_70071_h_ (onUpdate) — o tremor
   @Override
   public void tick() {
      super.tick();
      this.resolveCasterEntity();
      this.radius = this.entityData.get(RADIUS_ID);
      this.duration = this.entityData.get(DURATION_ID);
      if (this.tickCount > this.duration) {
         this.discard();
      } else if (this.tickCount % (this.random.nextInt(5) + 1) == 0) {
         int r = Mth.floor(this.radius);

         for (int i = -r; i <= r; i++) {
            for (int j = -r; j <= r; j++) {
               for (int k = -r; k <= r; k++) {
                  int x = Mth.floor(this.getX()) + i;
                  int y = Mth.floor(this.getY()) + j;
                  int z = Mth.floor(this.getZ()) + k;
                  BlockPos pos = new BlockPos(x, y, z);
                  if (!this.level().isEmptyBlock(pos.below()) && this.level().isEmptyBlock(pos) && this.random.nextInt(200) == 0) {
                     this.level().addParticle(ParticleTypes.EXPLOSION, x + this.random.nextDouble(), y + this.random.nextDouble(), z + this.random.nextDouble(), 0.0, 0.0, 0.0);
                     this.level().playSound(null, x + this.random.nextDouble(), y + this.random.nextDouble(), z + this.random.nextDouble(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.5F, 1.0F - this.random.nextFloat() * 0.5F);
                  }
               }
            }
         }

         if (!this.level().isClientSide()) {
            AABB aabb = new AABB(
               this.getX() - this.radius,
               this.getY() - this.radius / 2.0F,
               this.getZ() - this.radius,
               this.getX() + this.radius,
               this.getY() + this.radius / 2.0F,
               this.getZ() + this.radius
            );

            for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, aabb)) {
               if (entity.onGround() && !Modifier.EARTHQUAKE.test(entity)) {
                  Vec3 motion = entity.getDeltaMovement();
                  double mx = motion.x + (this.random.nextDouble() - 0.5) * this.knockback;
                  double mz = motion.z + (this.random.nextDouble() - 0.5) * this.knockback;
                  double my = motion.y + this.random.nextDouble() * this.knockback * 0.5;
                  entity.setDeltaMovement(mx, my, mz);
                  entity.invulnerableTime = 0;
                  this.damageProfile.apply(entity, this.casterEntity, ModDamageSources.TREMOR.apply(this.casterEntity), false);
               }
            }
         }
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
