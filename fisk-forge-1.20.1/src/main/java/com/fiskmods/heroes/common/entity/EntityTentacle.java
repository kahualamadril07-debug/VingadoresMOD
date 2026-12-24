package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import com.fiskmods.heroes.common.hero.modifier.ModifierTentacles;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Climbing;
import com.fiskmods.heroes.common.hero.power.prop.TentacleStrike;
import com.fiskmods.heroes.common.hero.power.prop.Tentacles;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import com.fiskmods.heroes.common.network.MessageTentacle;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityTentacle extends Entity implements IEntityAdditionalSpawnData, MessageHookEntity.IHookingEntity, IPiercingProjectile {
   public static final int STATE = 3;
   public static final int STATE_CHARGE = 1;
   public static final int STATE_LUNGE = 2;
   public static final int TYPE = 12;
   public static final int TYPE_GRAB = 4;
   public static final int TYPE_STRIKE = 8;
   private DamageProfile damageProfileJab = DamageProfiles.TENTACLE_JAB;
   private DamageProfile damageProfileStrike = DamageProfiles.TENTACLE_STRIKE;
   private LivingEntity casterEntity;
   private String casterName;
   private ModifierEntry modifierEntry;
   private Vec3 idleOffset;
   private int[] zones;
   private int index;
   private float reachRange;
   private float climbRange;
   private float climbTolerance;
   private int maxStrikeCharge;
   private boolean breakGlass;
   public Vec3 anchorDir = Vec3.create(0.0, 0.0, 0.0);
   private Vec3 anchorPoint;
   private int anchorCooldown;
   private int anchorX;
   private int anchorY;
   private int anchorZ;
   private int anchorSide;
   private boolean anchorSet;
   private boolean isLifting;
   public Entity hookedEntity;
   public int strikeCharge;
   private boolean strikeFinished;
   private double casterPrevX;
   private double casterPrevY;
   private double casterPrevZ;
   public float grabTimer;
   public float prevGrabTimer;
   public float strikeTimer;
   public float prevStrikeTimer;
   public float anchorTimer;
   public float prevAnchorTimer;

   public EntityTentacle(Level world) {
      super(world);
      this.noClip = true;
      this.isImmuneToFire = true;
      this.preventEntitySpawning = false;
      this.refreshDimensions(0.4F, 0.4F);
   }

   public EntityTentacle(
      Level world,
      LivingEntity caster,
      ModifierEntry entry,
      Vec3 offset,
      int i,
      Climbing c,
      DamageProfile jabProfile,
      DamageProfile strikeProfile,
      int chargeTime,
      float range,
      boolean grief
   ) {
      this(world);
      this.casterEntity = caster;
      this.modifierEntry = entry;
      this.idleOffset = offset;
      this.index = i;
      this.zones = c.zones != null && i < c.zones.length ? c.zones[i] : new int[]{0, 0, 0};
      this.climbRange = c.getRange();
      this.climbTolerance = c.getTolerance();
      this.damageProfileJab = jabProfile;
      this.damageProfileStrike = strikeProfile;
      this.maxStrikeCharge = chargeTime;
      this.reachRange = range;
      this.breakGlass = grief;
      Vec3 v = Vectors.getYawOffset(caster, offset.x, offset.y, offset.z);
      this.moveTo(v.x, v.y, v.z, 0.0F, 0.0F);
   }

   public LivingEntity getCaster() {
      if (this.casterEntity == null
         && this.casterName != null
         && this.casterName.length() > 0
         && (this.casterEntity = this.level.getPlayerByName(this.casterName)) != null
         && !this.level.isClientSide) {
         List<Integer> list = Vars.TENTACLES.get(this.casterEntity);
         if (list != null && list.size() != 4) {
            list = new ArrayList<>(list);
         } else {
            list = new ArrayList<>();
         }

         list.add(this.getId());
         Vars.TENTACLES.set(this.casterEntity, list);
         Vars.TENTACLES.sync((Player)this.casterEntity);
         if (this.isLifting) {
            Vars.TENTACLE_LIFT.set(this.casterEntity, true).sync();
         }
      }

      return this.casterEntity;
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return (this.getJabbing() & 12) != 8;
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public boolean isBurning() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return this.getJabbing() > 0;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() != null && this.getCaster() != null && source.getEntity() != this.getCaster() && this.canBeCollidedWith()) {
         if (this.hookedEntity != null) {
            this.hookWithNotify(null);
         }

         this.setJabbing(0);
         return this.getCaster().hurt(source, amount / 2.0F);
      } else {
         return false;
      }
   }

   @Override
   public void hook(Entity entity) {
      LivingEntity caster = this.getCaster();
      if (entity != null && caster != null) {
         ModifierTentacles.forEach(caster, Vars.TENTACLES.get(caster), t -> t != this && t.hookedEntity != entity, t -> t.hookedEntity = null);
         float scale = Vars.SCALE.get(caster);
         float range = this.reachRange * scale;
         Vars.GRAB_DISTANCE.set(caster, Math.max(caster.getDistanceToEntity(entity) - 2.0F, 0.0F) / range);
         Vars.GRABBED_BY.set(entity, caster.getId());
         Vars.GRAB_ID.set(caster, entity.getId());
         this.setJabbing(4);
      } else {
         if (caster != null && !ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), t -> t != this && t.hookedEntity == this.hookedEntity)) {
            Vars.GRAB_ID.set(caster, -1);
         }

         this.setJabbing(0);
      }

      this.hookedEntity = entity;
      if (this.modifierEntry != null && this.level.isClientSide) {
         this.modifierEntry.dispatchSoundAtEntity(this, entity != null ? SoundTrigger.GRAB : SoundTrigger.RELEASE);
      }
   }

   public void onUpdate() {
      this.xo = this.lastTickPosX = this.getX();
      this.yo = this.lastTickPosY = this.getY();
      this.zo = this.lastTickPosZ = this.getZ();
      super.onUpdate();
      if ((this.getJabbing() & 3) == 2) {
         Vec3 src = Vec3.create(this.getX(), this.getY(), this.getZ());
         Vec3 dst = Vec3.create(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);
         MovingObjectPosition mop = this.level.rayTraceBlocks(Vectors.copy(src), Vectors.copy(dst), false, false, false);
         if (mop != null) {
            dst = Vec3.create(mop.hitVec.x, mop.hitVec.y, mop.hitVec.z);
         }

         if (!this.level.isClientSide) {
            Entity entity = null;
            LivingEntity caster = this.getCaster();
            List<Entity> list = this.level
               .getEntities(this, this.getBoundingBox().addCoord(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z).expand(1.0, 1.0, 1.0));
            float f = this.isGrabbing() ? 0.6F : 0.3F;
            double d = 0.0;

            for (Entity entity1 : list) {
               if (entity1 != caster && this.canImpact(entity1)) {
                  AABB aabb = entity1.getBoundingBox().expand(f, f, f);
                  MovingObjectPosition mop1 = aabb.calculateIntercept(src, dst);
                  if (mop1 != null) {
                     double d1 = src.distanceTo(mop1.hitVec);
                     if (d1 < d || d == 0.0) {
                        entity = entity1;
                        d = d1;
                     }
                  }
               }
            }

            if (entity != null) {
               mop = new MovingObjectPosition(entity);
            }
         }

         if (mop != null) {
            this.onImpact(mop);
         }
      }

      this.posX = this.getX() + this.getDeltaMovement().x;
      this.posY = this.getY() + this.getDeltaMovement().y;
      this.posZ = this.getZ() + this.getDeltaMovement().z;
      float f1 = Mth.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      this.yRot = (float)(Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * 180.0 / Math.PI);
      this.xRot = (float)(Math.atan2(this.getDeltaMovement().y, f1) * 180.0 / Math.PI);

      while (this.xRot - this.xRotO < -180.0F) {
         this.xRotO -= 360.0F;
      }

      while (this.xRot - this.xRotO >= 180.0F) {
         this.xRotO += 360.0F;
      }

      while (this.yRot - this.yRotO < -180.0F) {
         this.yRotO -= 360.0F;
      }

      while (this.yRot - this.yRotO >= 180.0F) {
         this.yRotO += 360.0F;
      }

      this.xRot = this.xRotO + (this.xRot - this.xRotO) * 0.2F;
      this.yRot = this.yRotO + (this.yRot - this.yRotO) * 0.2F;
      float f2 = 0.99F;
      if (this.isInWater()) {
         for (int i = 0; i < 4; i++) {
            float f4 = 0.25F;
            this.level
               .spawnParticle(
                  "bubble",
                  this.getX() - this.getDeltaMovement().x * f4,
                  this.getY() - this.getDeltaMovement().y * f4,
                  this.getZ() - this.getDeltaMovement().z * f4,
                  this.getDeltaMovement().x,
                  this.getDeltaMovement().y,
                  this.getDeltaMovement().z
               );
         }

         f2 = 0.8F;
      }

      this.getDeltaMovement().x *= f2;
      this.getDeltaMovement().y *= f2;
      this.getDeltaMovement().z *= f2;
      this.setPos(this.getX(), this.getY(), this.getZ());
   }

   public void setInPortal() {
   }

   public void baseTick() {
      super.baseTick();
      this.prevGrabTimer = this.grabTimer;
      this.prevStrikeTimer = this.strikeTimer;
      this.prevAnchorTimer = this.anchorTimer;
      LivingEntity caster = this.getCaster();
      if (caster != null) {
         if (!this.level.isClientSide && (this.dimension != caster.dimension || this.distanceToSqr(caster) > 4096.0)) {
            Vars.TENTACLES.set(caster, null).sync();
            this.discard();
         }

         if (this.hookedEntity != null
            && (
               !this.hookedEntity.isAlive()
                  || !this.canImpact(this.hookedEntity)
                  || this.distanceToSqr(this.hookedEntity) > (this.reachRange + 32.0F) * (this.reachRange + 32.0F)
            )) {
            this.hook(null);
         }

         if (this.anchorCooldown > 0 && --this.anchorCooldown == 0 && this.anchorSet) {
            if (this.level.isClientSide && this.modifierEntry != null) {
               this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.ANCHOR);
            }

            this.anchorSet = false;
         }

         Vec3 v = Vectors.getYawOffset(caster, this.idleOffset.x, this.idleOffset.y, this.idleOffset.z);
         boolean extended = !Vars.TENTACLES_RETRACTING.get(caster);
         boolean lift = this.climbRange > 0.0F && Vars.TENTACLE_LIFT.get(caster);
         int jab = this.getJabbing();
         if (extended && (lift && this.isAvailable() || this.hookedEntity != null || (jab & 12) > 0)) {
            if (this.grabTimer < 1.0F) {
               this.grabTimer += 0.33333334F;
            }
         } else if (this.grabTimer > 0.0F) {
            this.grabTimer -= 0.33333334F;
         }

         if (extended && this.strikeCharge >= this.maxStrikeCharge) {
            if (this.strikeTimer < 1.0F) {
               this.strikeTimer += 0.33333334F;
            }
         } else if (this.strikeTimer > 0.0F) {
            this.strikeTimer -= 0.33333334F;
         }

         if (extended && lift && this.anchorPoint != null && this.isAvailable()) {
            if (this.anchorTimer < 1.0F) {
               this.anchorTimer += 0.2F;
            }
         } else if (this.anchorTimer > 0.0F) {
            this.anchorTimer -= 0.2F;
         }

         if (!this.isStriking()) {
            this.strikeCharge = 0;
         } else if ((jab & 3) == 1 && ++this.strikeCharge == this.maxStrikeCharge && this.level.isClientSide && this.modifierEntry != null) {
            this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.STRIKE_CHARGED);
         }

         if (jab == 0 && lift) {
            if (!this.level.isClientSide) {
               if (this.anchorPoint != null && this.level.isEmptyBlock(this.anchorX, this.anchorY, this.anchorZ)) {
                  this.setAnchorPoint(null);
               }

               Vec3 src = Vectors.centerOf(caster);
               float f = this.climbTolerance * this.climbTolerance;
               float f1 = 6.0F;
               src.x = src.x + (caster.getX() - this.casterPrevX) * f1;
               src.y = src.y + (caster.getY() - this.casterPrevY) * f1 / 2.0;
               src.z = src.z + (caster.getZ() - this.casterPrevZ) * f1;
               if (this.anchorPoint == null
                  || this.isAnchored() && this.anchorPoint.distanceToSqr(src) > f && this.anchorPoint.distanceToSqr(Vectors.centerOf(caster)) > f) {
                  MovingObjectPosition mop = this.findAnchorPoint(src, this.climbRange);
                  if (mop != null && mop.hitVec != null) {
                     this.setAnchorPoint(mop);
                  } else {
                     this.setAnchorPoint(null);
                  }
               }
            }

            if (this.isAnchored()) {
               v = this.anchorPoint;
            }
         } else if (jab > 0) {
            this.anchorCooldown = 15;
            if (this.hookedEntity != null) {
               v = Vec3.create(0.0, 0.0, -(Math.min(this.hookedEntity.width, this.hookedEntity.height) + this.width) / 2.0F);
               v.xRot(-((float)Math.toRadians(caster.xRot)));
               v.yRot(-((float)Math.toRadians(caster.yRot)));
               v = v.addVector(
                  this.hookedEntity.getX(),
                  this.hookedEntity.getBoundingBox().minY + (this.hookedEntity.height - this.height) / 2.0F,
                  this.hookedEntity.getZ()
               );
            } else {
               if (this.isStriking()) {
                  v = Vectors.getOffsetCoords(caster, 0.5F * (this.idleOffset.x > 0.0 ? 1 : -1), 0.0, 0.5);
               }

               if (!this.level.isClientSide) {
                  this.setAnchorPoint(null);
                  if ((jab & 3) == 2) {
                     double range = this.reachRange * Vars.SCALE.get(caster);
                     if (Vectors.centerOf(caster).distanceToSqr(this.getX(), this.getY(), this.getZ()) > range * range) {
                        jab = this.setJabbing(0);
                     }
                  } else if (!this.isStriking() && v.distanceToSqr(this.getX(), this.getY(), this.getZ()) < 1.0) {
                     jab = this.setJabbing(2 | jab & 12);
                  }
               }
            }
         }

         if ((jab & 3) != 2) {
            boolean charging = (jab & 3) == 1;
            float f = charging ? 0.2F : 0.2F;
            float f1 = 0.4F;
            this.getDeltaMovement().x *= f1;
            this.getDeltaMovement().y *= f1;
            this.getDeltaMovement().z *= f1;
            this.motionX = this.getDeltaMovement().x + (v.x - this.getX()) * f;
            this.motionY = this.getDeltaMovement().y + (v.y - this.getY()) * f;
            this.motionZ = this.getDeltaMovement().z + (v.z - this.getZ()) * f;
         }

         if (this.anchorSide != -1) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.anchorSide);
            float f = 0.2F;
            this.anchorDir.x = this.anchorDir.x + (-dir.offsetX - this.anchorDir.x) * f;
            this.anchorDir.y = this.anchorDir.y + (-dir.offsetY - this.anchorDir.y) * f;
            this.anchorDir.z = this.anchorDir.z + (-dir.offsetZ - this.anchorDir.z) * f;
         }

         if (this.strikeFinished) {
            this.setJabbing(10);
            this.strikeFinished = false;
         }

         this.grabTimer = Mth.clamp(this.grabTimer, 0.0F, 1.0F);
         this.strikeTimer = Mth.clamp(this.strikeTimer, 0.0F, 1.0F);
         this.anchorTimer = Mth.clamp(this.anchorTimer, 0.0F, 1.0F);
         this.casterPrevX = caster.getX();
         this.casterPrevY = caster.getY();
         this.casterPrevZ = caster.getZ();
      }
   }

   public boolean canImpact(Entity entity) {
      if (entity instanceof EntityTentacle) {
         return false;
      } else if (this.isGrabbing()) {
         return Vars.SCALE.get(entity) < 0.25F ? false : SHHelper.canBeHeld(entity, true);
      } else {
         return entity.canBeCollidedWith();
      }
   }

   public void onImpact(MovingObjectPosition mop) {
      if (!this.level.isClientSide) {
         int type = this.getJabbing() & 12;
         if (mop.typeOfHit == MovingObjectType.BLOCK) {
            int x = mop.blockX;
            int y = mop.blockY;
            int z = mop.blockZ;
            Vec3 v = mop.hitVec.addVector(-x, -y, -z);
            Block block = this.level.getBlockState(x, y, z);
            boolean flag = true;
            if (type != 4) {
               if (this.breakGlass && block.defaultBlockState() == Material.glass && GriefRules.TENTACLEJAB.get()) {
                  this.level.onRemove(x, y, z, true);
               }

               block.onFallenUpon(this.level, x, y, z, this, 4.0F);
            } else if (this.getCaster() instanceof ServerPlayer) {
               ((ServerPlayer)this.getCaster())
                  .theItemInWorldManager
                  .activateBlockOrUseItem(
                     (Player)this.getCaster(),
                     this.level,
                     null,
                     x,
                     y,
                     z,
                     mop.sideHit,
                     (float)v.x,
                     (float)v.y,
                     (float)v.z
                  );
               this.setJabbing(0);
               flag = false;
            }

            if (flag && block.getCollisionShape(this.level, x, y, z) == null) {
               return;
            }
         }

         if (this.modifierEntry != null) {
            this.modifierEntry
               .dispatchSoundAtEntity(this, type == 8 ? SoundTrigger.STRIKE_IMPACT : (type == 4 ? SoundTrigger.GRAB_IMPACT : SoundTrigger.JAB_IMPACT));
         }

         if (mop.entityHit != null) {
            if (type == 4) {
               this.hookWithNotify(mop.entityHit);
               return;
            }

            LivingEntity caster = this.getCaster();
            DamageProfile profile = this.damageProfileJab;
            float mult = 1.0F;
            if (type == 8) {
               mult = Math.min((float)this.strikeCharge / this.maxStrikeCharge, 1.0F);
               mult *= mult;
               profile = this.damageProfileStrike;
            }

            profile.apply(mop.entityHit, caster, ModDamageSources.causeTentacleDamage(this, caster), mult, false);
         }

         this.setJabbing(0);
      }
   }

   protected void defineSynchedData() {
      this.entityData.addObject(2, (byte)0);
   }

   public void startJab(int type) {
      if (!this.level.isClientSide && this.getJabbing() == 0) {
         LivingEntity caster = this.getCaster();
         if (type == 8 && ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), EntityTentacle::isStriking)) {
            return;
         }

         this.setJabbing(1 | type);
      }
   }

   public void finishStrike() {
      if (!this.level.isClientSide) {
         this.strikeFinished = true;
      }
   }

   public int setJabbing(int i) {
      if ((i & 3) == 2) {
         LivingEntity caster = this.getCaster();
         if (this.modifierEntry != null && !this.level.isClientSide) {
            this.modifierEntry
               .dispatchSoundAtEntity(caster, (i & 12) == 8 ? SoundTrigger.STRIKE_START : ((i & 12) == 4 ? SoundTrigger.GRAB_START : SoundTrigger.JAB_START));
         }

         float f;
         Vec3 v;
         label34: {
            f = 2.0F;
            double range = this.reachRange * Vars.SCALE.get(caster);
            MovingObjectPosition mop = Raytrace.rayTrace(caster, range, 0, 1.0F);
            if (mop != null) {
               v = mop.hitVec;
               if (mop.hitVec != null) {
                  break label34;
               }
            }

            v = Vectors.getOffsetCoords(caster, 0.0, 0.0, range);
         }

         if ((i & 12) == 8) {
            f = Math.min((float)this.strikeCharge / this.maxStrikeCharge, 1.0F);
            f *= f;
            if (!(f > 0.3F)) {
               return this.setJabbing(0);
            }

            f = 1.5F + f * 2.0F;
         }

         v = v.addVector(-this.getX(), -this.getY(), -this.getZ()).normalize();
         this.motionX = v.x * f;
         this.motionY = v.y * f;
         this.motionZ = v.z * f;
      }

      i = i & 3 | i & 12;
      this.entityData.updateObject(2, (byte)i);
      return i;
   }

   public int getJabbing() {
      return this.entityData.getWatchableObjectByte(2);
   }

   public boolean isGrabbing() {
      return (this.getJabbing() & 12) == 4;
   }

   public boolean isStriking() {
      return (this.getJabbing() & 12) == 8;
   }

   public int getIndex() {
      return this.index;
   }

   public boolean isAvailable() {
      return this.anchorCooldown == 0 && this.getJabbing() == 0;
   }

   public boolean isAnchored() {
      return this.anchorPoint != null && this.anchorCooldown == 0;
   }

   public void setAnchorPoint(Vec3 vec3, int side) {
      if (side != this.anchorSide || !Vectors.equal(vec3, this.anchorPoint)) {
         if (this.anchorPoint != null) {
            this.anchorCooldown = 3;
         }

         this.anchorPoint = vec3;
         this.anchorSide = side;
         this.anchorSet = vec3 != null;
         if (!this.level.isClientSide) {
            SHNetworkManager.wrapper.sendToDimension(new MessageTentacle.Anchor(this, vec3, side), this.dimension);
         } else if (this.modifierEntry != null && (vec3 == null || this.anchorCooldown == 0)) {
            this.modifierEntry.dispatchSoundAtEntity(this, vec3 == null ? SoundTrigger.UNANCHOR : SoundTrigger.ANCHOR);
         }
      }
   }

   public void setAnchorPoint(MovingObjectPosition mop) {
      Vec3 vec3 = null;
      int side = -1;
      if (mop != null) {
         vec3 = mop.hitVec;
         side = mop.sideHit;
         this.anchorX = mop.blockX;
         this.anchorY = mop.blockY;
         this.anchorZ = mop.blockZ;
      } else {
         this.anchorX = this.anchorY = this.anchorZ = 0;
      }

      this.setAnchorPoint(vec3, side);
   }

   public MovingObjectPosition findAnchorPoint(Vec3 src, float radius) {
      List<MovingObjectPosition> list = this.collect(src, radius);
      if (!list.isEmpty()) {
         Vec3 p = Vec3.create(this.zones[0] * radius, this.zones[1] * radius, this.zones[2] * radius);
         p.yRot(-this.getCaster().yRot * (float) Math.PI / 180.0F);
         p.x = p.x + src.x;
         p.y = p.y + src.y;
         p.z = p.z + src.z;
         list.sort(Comparator.comparingDouble(t -> t.hitVec.distanceToSqr(p)));
         return list.get(
            Mth.floor(
               this.random.nextInt(list.size()) * this.random.nextFloat() * this.random.nextFloat() * this.random.nextFloat()
            )
         );
      } else {
         return null;
      }
   }

   public List<MovingObjectPosition> collect(Vec3 src, float radius) {
      List<MovingObjectPosition> list = new ArrayList<>();
      int x = Mth.floor(src.x);
      int y = Mth.floor(src.y);
      int z = Mth.floor(src.z);
      int r = Mth.floor(radius);

      for (int i = -r; i <= r; i++) {
         for (int j = -r; j <= r; j++) {
            for (int k = -r; k <= r; k++) {
               if (!this.level.isEmptyBlock(x + i, y + j, z + k)) {
                  MovingObjectPosition mop = this.level
                     .rayTraceBlocks(Vectors.copy(src), Vec3.create(x + i + 0.5, y + j + 0.5, z + k + 0.5), false, true, false);
                  if (mop != null && mop.hitVec != null) {
                     list.add(mop);
                  }
               }
            }
         }
      }

      return list;
   }

   public void discard() {
      super.discard();
      if (this.hookedEntity != null && this.getCaster() != null && this.hookedEntity.getId() == Vars.GRAB_ID.get(this.getCaster())) {
         Vars.GRAB_ID.set(this.getCaster(), -1);
      }
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      this.index = nbt.getByte("Index") & 255;
      this.idleOffset = Vec3.create(0.0, 0.0, 0.0);
      this.zones = new int[]{0, 0, 0};
      this.setJabbing(nbt.getByte("Jabbing") & 255);
      if (nbt.contains("ModifierEntry", 10) && (this.modifierEntry = ModifierEntry.readFromNBT(nbt.getCompound("ModifierEntry"))) != null) {
         Tentacles t = this.modifierEntry.get(PowerProperty.TENTACLES);
         Climbing c = this.modifierEntry.get(PowerProperty.CLIMBING);
         TentacleStrike strike = this.modifierEntry.get(PowerProperty.TENTACLE_STRIKE);
         if (this.index < t.positions.length) {
            this.idleOffset = t.positions[this.index];
         }

         if (c.zones != null && this.index < c.zones.length) {
            this.zones = c.zones[this.index];
         }

         this.climbRange = c.getRange();
         this.climbTolerance = c.getTolerance();
         this.damageProfileJab = this.modifierEntry.get(PowerProperty.DAMAGE_PROFILE);
         this.damageProfileStrike = strike.getProfile();
         this.maxStrikeCharge = strike.getChargeTime();
         this.reachRange = this.modifierEntry.get(PowerProperty.RANGE);
         this.breakGlass = this.modifierEntry.get(PowerProperty.CAN_BREAK_GLASS);
      }

      if (nbt.contains("AnchorPoint", 10)) {
         CompoundTag compound = nbt.getCompound("AnchorPoint");
         this.anchorPoint = Vec3.create(compound.getDouble("x"), compound.getDouble("y"), compound.getDouble("z"));
         this.anchorSide = compound.getByte("side");
         this.anchorX = compound.getInt("blockX");
         this.anchorY = compound.getInt("blockY");
         this.anchorZ = compound.getInt("blockZ");
      }

      this.isLifting = nbt.getBoolean("IsLifting");
      this.casterName = nbt.getString("CasterName");
      if (this.casterName != null && this.casterName.length() == 0) {
         this.casterName = null;
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      nbt.putByte("Index", (byte)this.index);
      nbt.putByte("Jabbing", (byte)this.getJabbing());
      if (this.modifierEntry != null) {
         nbt.put("ModifierEntry", this.modifierEntry.save(new CompoundTag()));
      }

      if (this.anchorPoint != null) {
         CompoundTag compound = new CompoundTag();
         compound.putDouble("x", this.anchorPoint.x);
         compound.putDouble("y", this.anchorPoint.y);
         compound.putDouble("z", this.anchorPoint.z);
         compound.putByte("side", (byte)this.anchorSide);
         compound.putInt("blockX", this.anchorX);
         compound.putInt("blockY", this.anchorY);
         compound.putInt("blockZ", this.anchorZ);
         nbt.put("AnchorPoint", compound);
      }

      if (this.casterEntity != null && this.casterEntity instanceof Player) {
         if (this.casterName == null || this.casterName.length() == 0) {
            this.casterName = this.casterEntity.getName().getString();
         }

         nbt.putBoolean("IsLifting", Vars.TENTACLE_LIFT.get(this.casterEntity));
      }

      nbt.putString("CasterName", this.casterName == null ? "" : this.casterName);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.getId() : -1);
      if (this.casterName != null) {
         buf.writeBoolean(true);
         ByteBufUtils.writeUTF8String(buf, this.casterName);
         this.writeSyncData(buf);
      } else {
         buf.writeBoolean(false);
      }

      if (this.modifierEntry != null) {
         buf.writeBoolean(true);
         this.modifierEntry.toBytes(buf);
      } else {
         buf.writeBoolean(false);
      }

      buf.writeFloat((float)this.idleOffset.x);
      buf.writeFloat((float)this.idleOffset.y);
      buf.writeFloat((float)this.idleOffset.z);
      buf.writeByte(this.index & 0xFF);
      buf.writeFloat(this.reachRange);
      buf.writeFloat(this.climbRange);
      buf.writeShort(this.maxStrikeCharge & 65535);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.casterEntity = (LivingEntity)entity;
      }

      if (buf.readBoolean()) {
         this.casterName = ByteBufUtils.readUTF8String(buf);
         this.readSyncData(buf);
      }

      if (buf.readBoolean()) {
         this.modifierEntry = ModifierEntry.fromBytes(buf);
      }

      this.idleOffset = Vec3.create(buf.readFloat(), buf.readFloat(), buf.readFloat());
      this.index = buf.readByte() & 255;
      this.reachRange = buf.readFloat();
      this.climbRange = buf.readFloat();
      this.maxStrikeCharge = buf.readShort() & '\uffff';
   }

   public void writeSyncData(ByteBuf buf) {
      buf.writeInt(this.hookedEntity != null ? this.hookedEntity.getId() : -1);
      if (this.anchorPoint != null) {
         buf.writeBoolean(true);
         buf.writeFloat((float)this.anchorPoint.x);
         buf.writeFloat((float)this.anchorPoint.y);
         buf.writeFloat((float)this.anchorPoint.z);
         buf.writeByte(this.anchorSide);
      } else {
         buf.writeBoolean(false);
      }
   }

   public void readSyncData(ByteBuf buf) {
      this.hook(this.level.getEntityByID(buf.readInt()));
      if (buf.readBoolean()) {
         this.anchorPoint = Vec3.create(buf.readFloat(), buf.readFloat(), buf.readFloat());
         this.anchorSide = buf.readByte();
         this.anchorSet = this.anchorPoint != null;
      }
   }
}
