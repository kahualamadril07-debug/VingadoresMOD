package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHReflection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// fiel: EntityEarthCrack original (1.7.10) integral — rachadura sob o alvo: zera o movimento XY,
// levanta o alvo (curva de FiskMath) e o afunda no fim; ao sair ou se o alvo montar em algo, aplica
// o dano (creeper explode via SHReflection em vez de dano) e some. O spawn-data 1.7 (ids de
// caster/alvo) vira dado sincronizado resolvido no cliente.
// NOTA (1.21.1): noClip (field_70145_X decodificado) vira noPhysics; o restante do ctor 1.7
// (ignoreFrustumCheck/renderDistanceWeight/preventEntitySpawning/setSize 0.1) sem equivalente
// utilizável (molde EntityGrappleArrow — o tamanho mora no registro do EntityType); o
// getEyeHeight 0.0F do cliente é final na 1.21.1 (ignorado) e shouldRenderInPass(1) morreu com
// os passes (renderer = assets F6). A superfície usa o topo da forma de colisão (o
// getBlockBoundsMaxY 1.7 truncado a int, como no original).
public class EntityEarthCrack extends Entity {
   private static final EntityDataAccessor<Integer> CASTER_ID = SynchedEntityData.defineId(EntityEarthCrack.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> TARGET_ID = SynchedEntityData.defineId(EntityEarthCrack.class, EntityDataSerializers.INT);

   public LivingEntity caster;
   public LivingEntity target;
   private DamageProfile damageProfile = DamageProfiles.EARTH_CRACK;

   public EntityEarthCrack(EntityType<?> type, Level level) {
      super(type, level);
      this.noPhysics = true;
   }

   // fiel: EntityEarthCrack(World, caster, target, profile) — pousa na superfície sólida abaixo do alvo
   public EntityEarthCrack(Level level, LivingEntity caster, LivingEntity target, DamageProfile profile) {
      this(SHEntities.EARTH_CRACK.get(), level);
      this.caster = caster;
      this.target = target;
      int x = Mth.floor(target.getX());
      int y = Mth.floor(target.getY()) - 1;
      int z = Mth.floor(target.getZ());
      BlockState blockState = null;

      while (y > 0 && ((blockState = level.getBlockState(new BlockPos(x, y, z))).isAir() || !blockState.isFaceSturdy(level, new BlockPos(x, y, z), Direction.UP))) {
         y--;
      }

      if (blockState != null) {
         net.minecraft.world.phys.shapes.VoxelShape shape = blockState.getCollisionShape(level, new BlockPos(x, y, z));
         double maxY = shape.isEmpty() ? 1.0 : shape.max(Direction.Axis.Y);
         y = (int)(y + maxY);
      }

      this.setPos(x + 0.5, y, z + 0.5);
      this.damageProfile = profile;
      this.syncIds();
   }

   // fiel: func_70071_h_ (onUpdate) — levanta/afunda o alvo e aplica o dano no fim
   @Override
   public void tick() {
      super.tick();
      this.resolveSynched();
      if (this.target != null) {
         int ticks = 60;
         Vec3 motion = this.target.getDeltaMovement();
         if (this.tickCount < ticks / 2.5F) {
            this.target.setDeltaMovement(0.0, motion.y + (0.075 + 0.04 * FiskMath.curveCrests(Math.min(this.tickCount * 2.5F / ticks, 1.0F))), 0.0);
         } else if (this.tickCount < ticks - 5) {
            this.target.setDeltaMovement(0.0, motion.y * 0.9 + 0.075, 0.0);
         } else {
            this.target.setDeltaMovement(0.0, motion.y - 0.65, 0.0);
            this.target.fallDistance = 0.0F;
         }
      }

      if (this.tickCount > 60 || (this.target != null && this.target.getVehicle() != null)) {
         if (this.target != null && this.target.getVehicle() == null && !this.level().isClientSide()) {
            if (this.target instanceof Creeper creeper) {
               SHReflection.creeperExplode(creeper);
            } else {
               this.target.invulnerableTime = 0;
               this.damageProfile.apply(this.target, SHHelper.filterDuplicate(this.caster), ModDamageSources.EARTH_CRACK.apply(this.caster), false);
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 2.0F, 1.5F);
            }
         }

         this.discard();
      }
   }

   // fiel: func_70027_ad (isBurning) false do original — o efeito nunca pega fogo
   @Override
   public boolean isOnFire() {
      return false;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(CASTER_ID, -1);
      builder.define(TARGET_ID, -1);
   }

   // fiel: writeSpawnData 1.7 (ids do caster e do alvo) — gravados como dados sincronizados
   private void syncIds() {
      if (this.caster != null) {
         this.entityData.set(CASTER_ID, this.caster.getId());
      }

      if (this.target != null) {
         this.entityData.set(TARGET_ID, this.target.getId());
      }
   }

   // fiel: readSpawnData 1.7 — resolve caster/alvo pelos ids (lado cliente)
   private void resolveSynched() {
      if (this.caster == null && this.entityData.get(CASTER_ID) >= 0) {
         this.caster = this.resolveLiving(this.entityData.get(CASTER_ID));
      }

      if (this.target == null && this.entityData.get(TARGET_ID) >= 0) {
         this.target = this.resolveLiving(this.entityData.get(TARGET_ID));
      }
   }

   private LivingEntity resolveLiving(int id) {
      if (this.level() == null) {
         return null;
      }

      for (LivingEntity entity : this.level().getEntities(EntityTypeTest.forClass(LivingEntity.class), new AABB(-3.0E7, -2048.0, -3.0E7, 3.0E7, 2048.0, 3.0E7), e -> e.getId() == id)) {
         return entity;
      }

      return null;
   }

   // fiel: func_70039_c/func_70037_a/func_70014_b do original — sem persistência (efeito efêmero)
   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
   }
}
