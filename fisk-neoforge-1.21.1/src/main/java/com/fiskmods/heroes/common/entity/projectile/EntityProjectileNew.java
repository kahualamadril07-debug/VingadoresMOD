// Port fiel de EntityProjectileNew (1.7.10): projétil-base legado com física própria
// (sem subclasses no original — base de arrow legada reimplementada).
// NOTA (1.21.1): metadata de bloco (inData) nao existe — 0; ASMHooks.getEntityGravity
// (ASM F7) substituido pela gravidade direta; spawn data (shooter) via SynchedEntityData.
package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityProjectileNew extends Projectile {
   private static final EntityDataAccessor<Integer> SHOOTER_ID = SynchedEntityData.defineId(EntityProjectileNew.class, EntityDataSerializers.INT);

   public Entity shootingEntity;
   protected String shooterName = null;
   private Block inTile = Blocks.AIR;
   protected int inData;
   protected int xTile = -1;
   protected int yTile = -1;
   protected int zTile = -1;
   protected int ticksInGround;
   protected int ticksInAir;
   public boolean inGround;
   public int arrowShake;

   public EntityProjectileNew(EntityType<? extends Projectile> type, Level level) {
      super(type, level);
      this.setNoGravity(false);
   }

   public EntityProjectileNew(EntityType<? extends Projectile> type, Level level, double x, double y, double z) {
      this(type, level);
      this.setPos(x, y, z);
   }

   public EntityProjectileNew(EntityType<? extends Projectile> type, Level level, LivingEntity entity) {
      this(type, level);
      this.shootingEntity = entity;
      this.setOwner(entity);
      this.entityData.set(SHOOTER_ID, entity.getId());
      this.shootFrom(entity);
   }

   protected void shootFrom(Entity shooter) {
      float eyeHeight = shooter instanceof LivingEntity living ? living.getEyeHeight() : 0.0F;
      this.setPos(shooter.getX(), shooter.getY() + eyeHeight, shooter.getZ());
      this.setYRot(shooter.getYRot());
      this.setXRot(shooter.getXRot());
      double backX = Mth.cos(shooter.getYRot() * (float)Math.PI / 180.0F) * 0.16F;
      double backZ = Mth.sin(shooter.getYRot() * (float)Math.PI / 180.0F) * 0.16F;
      this.setPos(this.getX() - backX, this.getY() - 0.1, this.getZ() - backZ);
      this.setDeltaMovement(0.0, 0.0, 0.0);
      this.setNoGravity(false);
      Vec3 motion = new Vec3(
         -Mth.sin(shooter.getYRot() * (float)Math.PI / 180.0F) * Mth.cos(shooter.getXRot() * (float)Math.PI / 180.0F),
         -Mth.sin(shooter.getXRot() * (float)Math.PI / 180.0F),
         Mth.cos(shooter.getYRot() * (float)Math.PI / 180.0F) * Mth.cos(shooter.getXRot() * (float)Math.PI / 180.0F)
      );
      this.shoot(motion.x, motion.y, motion.z, this.getVelocityFactor(), this.getStrayFactor());
   }

   public void shoot(double x, double y, double z, float speed, float stray) {
      float f = Mth.sqrt((float)(x * x + y * y + z * z));
      x /= f;
      y /= f;
      z /= f;
      x += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.0075 * stray;
      y += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.0075 * stray;
      z += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.0075 * stray;
      x *= speed;
      y *= speed;
      z *= speed;
      this.setDeltaMovement(x, y, z);
      float f1 = Mth.sqrt((float)(x * x + z * z));
      this.setYRot((float)(Math.atan2(x, z) * 180.0 / Math.PI));
      this.setXRot((float)(Math.atan2(y, f1) * 180.0 / Math.PI));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
      this.ticksInGround = 0;
   }

   private static Player findPlayerByName(Level level, String name) {
      for (Player player : level.players()) {
         if (player.getName().getString().equals(name)) {
            return player;
         }
      }

      return null;
   }

   public Entity getShooter() {
      if (this.shootingEntity == null && this.shooterName != null) {
         this.shootingEntity = findPlayerByName(this.level(), this.shooterName);
      }

      if (this.shootingEntity == null && this.entityData.get(SHOOTER_ID) >= 0) {
         this.shootingEntity = this.level().getEntity(this.entityData.get(SHOOTER_ID));
      }

      return this.shootingEntity;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(SHOOTER_ID, -1);
   }

   protected int getLifespan() {
      return 1200;
   }

   protected float getStrayFactor() {
      return 1.0F;
   }

   public float getVelocityFactor() {
      return 1.5F;
   }

   protected float getGravityVelocity() {
      return 0.05F;
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof net.minecraft.world.entity.monster.EnderMan);
   }

   protected void onImpact(HitResult mop) {
      if (mop.getType() != HitResult.Type.BLOCK) {
         this.onImpactEntity(mop);
      } else {
         this.onImpactBlock(mop);
      }
   }

   protected void onImpactBlock(HitResult mop) {
      if (mop instanceof BlockHitResult blockHit) {
         this.xTile = blockHit.getBlockPos().getX();
         this.yTile = blockHit.getBlockPos().getY();
         this.zTile = blockHit.getBlockPos().getZ();
         BlockState state = this.level().getBlockState(blockHit.getBlockPos());
         this.inTile = state.getBlock();
         Vec3 delta = mop.getLocation().subtract(this.position());
         this.setDeltaMovement(delta.x, delta.y, delta.z);
         Vec3 motion = this.getDeltaMovement();
         float velocity = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
         this.setPos(
            this.getX() - motion.x / velocity * 0.05,
            this.getY() - motion.y / velocity * 0.05,
            this.getZ() - motion.z / velocity * 0.05
         );
         this.level()
            .playSound(
               null,
               blockHit.getBlockPos(),
               SoundEvents.ARROW_HIT,
               SoundSource.BLOCKS,
               1.0F,
               1.2F / (this.getRandom().nextFloat() * 0.2F + 0.9F)
            );
         this.inGround = true;
         this.arrowShake = 7;
         if (!state.isAir()) {
            state.onProjectileHit(this.level(), state, blockHit, this);
         }
      }
   }

   protected void onImpactEntity(HitResult mop) {
   }

   // fiel: (comportamento completo do Entity.java vanilla com override de rotações)
   @Override
   public void tick() {
      super.tick();
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         Vec3 motion = this.getDeltaMovement();
         float f = Mth.sqrt((float)(motion.x * motion.x + motion.z * motion.z));
         this.yRotO = (float)(Math.atan2(motion.x, motion.z) * 180.0 / Math.PI);
         this.xRotO = (float)(Math.atan2(motion.y, f) * 180.0 / Math.PI);
      }

      BlockPos tilePos = new BlockPos(this.xTile, this.yTile, this.zTile);
      BlockState block = this.level().getBlockState(tilePos);
      if (!block.isAir()) {
         block.getBlock().stepOn(this.level(), tilePos, block, this);
         if (!block.getCollisionShape(this.level(), tilePos).isEmpty()) {
            AABB collision = block.getCollisionShape(this.level(), tilePos).bounds();
            if (collision.contains(this.position())) {
               this.inGround = true;
            }
         }
      }

      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         if (block.getBlock() == this.inTile) {
            this.ticksInGround++;
            if (this.ticksInGround == this.getLifespan()) {
               this.discard();
            }
         } else {
            this.inGround = false;
            Vec3 motion = this.getDeltaMovement();
            float f = this.getRandom().nextFloat() * 0.2F;
            this.setDeltaMovement(motion.x * f, motion.y * f, motion.z * f);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         }
      } else {
         this.ticksInAir++;
         Vec3 vec31 = this.position();
         Vec3 vec3 = vec31.add(this.getDeltaMovement());
         HitResult mop = this.level()
            .clip(
               new ClipContext(
                  vec31,
                  vec3,
                  ClipContext.Block.OUTLINE,
                  ClipContext.Fluid.NONE,
                  this
               )
            );
         vec31 = this.position();
         if (mop.getType() != HitResult.Type.MISS) {
            vec3 = mop.getLocation();
         }

         java.util.List<Entity> list = this.level()
            .getEntities(this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0, 1.0, 1.0));
         Entity entity = null;
         double d0 = 0.0;

         for (Entity entity1 : list) {
            if (entity1.isPickable() && (entity1 != this.shootingEntity || this.ticksInAir >= 5)) {
               AABB aabb = entity1.getBoundingBox().inflate(0.3F, 0.3F, 0.3F);
               HitResult mop1 = aabb.clip(vec31, vec3).map(v -> new EntityHitResult(entity1, v)).orElse(null);
               if (mop1 != null) {
                  double d1 = vec31.distanceTo(mop1.getLocation());
                  if (d1 < d0 || d0 == 0.0) {
                     entity = entity1;
                     d0 = d1;
                  }
               }
            }
         }

         if (entity != null) {
            mop = new EntityHitResult(entity);
         }

         if (mop != null && mop.getType() == HitResult.Type.ENTITY && mop instanceof EntityHitResult entityHit
            && entityHit.getEntity() instanceof Player player) {
            if (player.isSpectator() || this.shootingEntity instanceof Player shooter && !player.canHarmPlayer(shooter)) {
               mop = null;
            }
         }

         if (mop != null && mop.getType() != HitResult.Type.MISS) {
            this.onImpact(mop);
            this.setDeltaMovement(0.0, 0.0, 0.0);
         }

         if (!this.inGround) {
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
         } else {
            this.setDeltaMovement(0.0, 0.0, 0.0);
         }

         Vec3 motion = this.getDeltaMovement();
         float prevXRot = this.xRotO;
         float prevYRot = this.yRotO;
         float f2 = Mth.sqrt((float)(motion.x * motion.x + motion.z * motion.z));
         float newXRot = (float)(Math.atan2(motion.y, f2) * 180.0 / Math.PI);
         float newYRot = (float)(Math.atan2(motion.x, motion.z) * 180.0 / Math.PI);

         while (newXRot - prevXRot < -180.0F) {
            prevXRot -= 360.0F;
         }

         while (newXRot - prevXRot >= 180.0F) {
            prevXRot += 360.0F;
         }

         while (newYRot - prevYRot < -180.0F) {
            prevYRot -= 360.0F;
         }

         while (newYRot - prevYRot >= 180.0F) {
            prevYRot += 360.0F;
         }

         this.setXRot(prevXRot + (newXRot - prevXRot) * 0.2F);
         this.setYRot(prevYRot + (newYRot - prevYRot) * 0.2F);
         float f3 = 0.99F;
         float f1 = 0.05F;
         if (this.isUnderWater()) {
            for (int l = 0; l < 4; l++) {
               float f4 = 0.25F;
               this.level()
                  .addParticle(
                     ParticleTypes.BUBBLE,
                     this.getX() - motion.x * f4,
                     this.getY() - motion.y * f4,
                     this.getZ() - motion.z * f4,
                     motion.x,
                     motion.y,
                     motion.z
                  );
            }

            f3 = 0.8F;
         }

         if (this.onGround()) {
            this.setDeltaMovement(0.0, 0.0, 0.0);
         }

         Vec3 scaled = this.getDeltaMovement().multiply(f3, f3, f3);
         this.setDeltaMovement(scaled.x, scaled.y - f1, scaled.z);
         this.setPos(this.getX(), this.getY(), this.getZ());
         this.checkInsideBlocks();
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putShort("xTile", (short)this.xTile);
      compound.putShort("yTile", (short)this.yTile);
      compound.putShort("zTile", (short)this.zTile);
      compound.putShort("life", (short)this.ticksInGround);
      compound.putByte("inData", (byte)this.inData);
      compound.putByte("shake", (byte)this.arrowShake);
      compound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
      if ((this.shooterName == null || this.shooterName.isEmpty()) && this.shootingEntity instanceof Player player) {
         this.shooterName = player.getName().getString();
      }

      compound.putString("shooter", this.shooterName == null ? "" : this.shooterName);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.xTile = compound.getShort("xTile");
      this.yTile = compound.getShort("yTile");
      this.zTile = compound.getShort("zTile");
      this.ticksInGround = compound.getShort("life");
      this.inData = compound.getByte("inData") & 255;
      this.inData = 0;
      this.arrowShake = compound.getByte("shake") & 255;
      this.inGround = compound.getByte("inGround") == 1;
      this.shooterName = compound.getString("shooter");
      if (this.shooterName != null && this.shooterName.isEmpty()) {
         this.shooterName = null;
      }
   }

   @Override
   public boolean isPickable() {
      return false;
   }

   @Override
   public boolean isAttackable() {
      return false;
   }
}
