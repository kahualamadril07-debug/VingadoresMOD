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
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;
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
   public Vec3 anchorDir = Vec3.createVectorHelper(0.0, 0.0, 0.0);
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
      this.setSize(0.4F, 0.4F);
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
      Vec3 v = Vectors.getYawOffset(caster, offset.xCoord, offset.yCoord, offset.zCoord);
      this.setLocationAndAngles(v.xCoord, v.yCoord, v.zCoord, 0.0F, 0.0F);
   }

   public LivingEntity getCaster() {
      if (this.casterEntity == null
         && this.casterName != null
         && this.casterName.length() > 0
         && (this.casterEntity = this.worldObj.getPlayerEntityByName(this.casterName)) != null
         && !this.worldObj.isRemote) {
         List<Integer> list = Vars.TENTACLES.get(this.casterEntity);
         if (list != null && list.size() != 4) {
            list = new ArrayList<>(list);
         } else {
            list = new ArrayList<>();
         }

         list.add(this.getEntityId());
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

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (source.getEntity() != null && this.getCaster() != null && source.getEntity() != this.getCaster() && this.canBeCollidedWith()) {
         if (this.hookedEntity != null) {
            this.hookWithNotify(null);
         }

         this.setJabbing(0);
         return this.getCaster().attackEntityFrom(source, amount / 2.0F);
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
         Vars.GRABBED_BY.set(entity, caster.getEntityId());
         Vars.GRAB_ID.set(caster, entity.getEntityId());
         this.setJabbing(4);
      } else {
         if (caster != null && !ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), t -> t != this && t.hookedEntity == this.hookedEntity)) {
            Vars.GRAB_ID.set(caster, -1);
         }

         this.setJabbing(0);
      }

      this.hookedEntity = entity;
      if (this.modifierEntry != null && this.worldObj.isRemote) {
         this.modifierEntry.dispatchSoundAtEntity(this, entity != null ? SoundTrigger.GRAB : SoundTrigger.RELEASE);
      }
   }

   public void onUpdate() {
      this.prevPosX = this.lastTickPosX = this.posX;
      this.prevPosY = this.lastTickPosY = this.posY;
      this.prevPosZ = this.lastTickPosZ = this.posZ;
      super.onUpdate();
      if ((this.getJabbing() & 3) == 2) {
         Vec3 src = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         Vec3 dst = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         MovingObjectPosition mop = this.worldObj.rayTraceBlocks(Vectors.copy(src), Vectors.copy(dst), false, false, false);
         if (mop != null) {
            dst = Vec3.createVectorHelper(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         }

         if (!this.worldObj.isRemote) {
            Entity entity = null;
            LivingEntity caster = this.getCaster();
            List<Entity> list = this.worldObj
               .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
            float f = this.isGrabbing() ? 0.6F : 0.3F;
            double d = 0.0;

            for (Entity entity1 : list) {
               if (entity1 != caster && this.canImpact(entity1)) {
                  AABB aabb = entity1.boundingBox.expand(f, f, f);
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

      this.posX = this.posX + this.motionX;
      this.posY = this.posY + this.motionY;
      this.posZ = this.posZ + this.motionZ;
      float f1 = Mth.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
      this.rotationPitch = (float)(Math.atan2(this.motionY, f1) * 180.0 / Math.PI);

      while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
      float f2 = 0.99F;
      if (this.isInWater()) {
         for (int i = 0; i < 4; i++) {
            float f4 = 0.25F;
            this.worldObj
               .spawnParticle(
                  "bubble",
                  this.posX - this.motionX * f4,
                  this.posY - this.motionY * f4,
                  this.posZ - this.motionZ * f4,
                  this.motionX,
                  this.motionY,
                  this.motionZ
               );
         }

         f2 = 0.8F;
      }

      this.motionX *= f2;
      this.motionY *= f2;
      this.motionZ *= f2;
      this.setPosition(this.posX, this.posY, this.posZ);
   }

   public void setInPortal() {
   }

   public void onEntityUpdate() {
      super.onEntityUpdate();
      this.prevGrabTimer = this.grabTimer;
      this.prevStrikeTimer = this.strikeTimer;
      this.prevAnchorTimer = this.anchorTimer;
      LivingEntity caster = this.getCaster();
      if (caster != null) {
         if (!this.worldObj.isRemote && (this.dimension != caster.dimension || this.getDistanceSqToEntity(caster) > 4096.0)) {
            Vars.TENTACLES.set(caster, null).sync();
            this.setDead();
         }

         if (this.hookedEntity != null
            && (
               !this.hookedEntity.isEntityAlive()
                  || !this.canImpact(this.hookedEntity)
                  || this.getDistanceSqToEntity(this.hookedEntity) > (this.reachRange + 32.0F) * (this.reachRange + 32.0F)
            )) {
            this.hook(null);
         }

         if (this.anchorCooldown > 0 && --this.anchorCooldown == 0 && this.anchorSet) {
            if (this.worldObj.isRemote && this.modifierEntry != null) {
               this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.ANCHOR);
            }

            this.anchorSet = false;
         }

         Vec3 v = Vectors.getYawOffset(caster, this.idleOffset.xCoord, this.idleOffset.yCoord, this.idleOffset.zCoord);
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
         } else if ((jab & 3) == 1 && ++this.strikeCharge == this.maxStrikeCharge && this.worldObj.isRemote && this.modifierEntry != null) {
            this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.STRIKE_CHARGED);
         }

         if (jab == 0 && lift) {
            if (!this.worldObj.isRemote) {
               if (this.anchorPoint != null && this.worldObj.isAirBlock(this.anchorX, this.anchorY, this.anchorZ)) {
                  this.setAnchorPoint(null);
               }

               Vec3 src = Vectors.centerOf(caster);
               float f = this.climbTolerance * this.climbTolerance;
               float f1 = 6.0F;
               src.xCoord = src.xCoord + (caster.posX - this.casterPrevX) * f1;
               src.yCoord = src.yCoord + (caster.posY - this.casterPrevY) * f1 / 2.0;
               src.zCoord = src.zCoord + (caster.posZ - this.casterPrevZ) * f1;
               if (this.anchorPoint == null
                  || this.isAnchored() && this.anchorPoint.squareDistanceTo(src) > f && this.anchorPoint.squareDistanceTo(Vectors.centerOf(caster)) > f) {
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
               v = Vec3.createVectorHelper(0.0, 0.0, -(Math.min(this.hookedEntity.width, this.hookedEntity.height) + this.width) / 2.0F);
               v.rotateAroundX(-((float)Math.toRadians(caster.rotationPitch)));
               v.rotateAroundY(-((float)Math.toRadians(caster.rotationYaw)));
               v = v.addVector(
                  this.hookedEntity.posX,
                  this.hookedEntity.boundingBox.minY + (this.hookedEntity.height - this.height) / 2.0F,
                  this.hookedEntity.posZ
               );
            } else {
               if (this.isStriking()) {
                  v = Vectors.getOffsetCoords(caster, 0.5F * (this.idleOffset.xCoord > 0.0 ? 1 : -1), 0.0, 0.5);
               }

               if (!this.worldObj.isRemote) {
                  this.setAnchorPoint(null);
                  if ((jab & 3) == 2) {
                     double range = this.reachRange * Vars.SCALE.get(caster);
                     if (Vectors.centerOf(caster).squareDistanceTo(this.posX, this.posY, this.posZ) > range * range) {
                        jab = this.setJabbing(0);
                     }
                  } else if (!this.isStriking() && v.squareDistanceTo(this.posX, this.posY, this.posZ) < 1.0) {
                     jab = this.setJabbing(2 | jab & 12);
                  }
               }
            }
         }

         if ((jab & 3) != 2) {
            boolean charging = (jab & 3) == 1;
            float f = charging ? 0.2F : 0.2F;
            float f1 = 0.4F;
            this.motionX *= f1;
            this.motionY *= f1;
            this.motionZ *= f1;
            this.motionX = this.motionX + (v.xCoord - this.posX) * f;
            this.motionY = this.motionY + (v.yCoord - this.posY) * f;
            this.motionZ = this.motionZ + (v.zCoord - this.posZ) * f;
         }

         if (this.anchorSide != -1) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.anchorSide);
            float f = 0.2F;
            this.anchorDir.xCoord = this.anchorDir.xCoord + (-dir.offsetX - this.anchorDir.xCoord) * f;
            this.anchorDir.yCoord = this.anchorDir.yCoord + (-dir.offsetY - this.anchorDir.yCoord) * f;
            this.anchorDir.zCoord = this.anchorDir.zCoord + (-dir.offsetZ - this.anchorDir.zCoord) * f;
         }

         if (this.strikeFinished) {
            this.setJabbing(10);
            this.strikeFinished = false;
         }

         this.grabTimer = Mth.clamp_float(this.grabTimer, 0.0F, 1.0F);
         this.strikeTimer = Mth.clamp_float(this.strikeTimer, 0.0F, 1.0F);
         this.anchorTimer = Mth.clamp_float(this.anchorTimer, 0.0F, 1.0F);
         this.casterPrevX = caster.posX;
         this.casterPrevY = caster.posY;
         this.casterPrevZ = caster.posZ;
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
      if (!this.worldObj.isRemote) {
         int type = this.getJabbing() & 12;
         if (mop.typeOfHit == MovingObjectType.BLOCK) {
            int x = mop.blockX;
            int y = mop.blockY;
            int z = mop.blockZ;
            Vec3 v = mop.hitVec.addVector(-x, -y, -z);
            Block block = this.worldObj.getBlock(x, y, z);
            boolean flag = true;
            if (type != 4) {
               if (this.breakGlass && block.getMaterial() == Material.glass && GriefRules.TENTACLEJAB.get()) {
                  this.worldObj.breakBlock(x, y, z, true);
               }

               block.onFallenUpon(this.worldObj, x, y, z, this, 4.0F);
            } else if (this.getCaster() instanceof ServerPlayer) {
               ((ServerPlayer)this.getCaster())
                  .theItemInWorldManager
                  .activateBlockOrUseItem(
                     (Player)this.getCaster(),
                     this.worldObj,
                     null,
                     x,
                     y,
                     z,
                     mop.sideHit,
                     (float)v.xCoord,
                     (float)v.yCoord,
                     (float)v.zCoord
                  );
               this.setJabbing(0);
               flag = false;
            }

            if (flag && block.getCollisionBoundingBoxFromPool(this.worldObj, x, y, z) == null) {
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

   protected void entityInit() {
      this.dataWatcher.addObject(2, (byte)0);
   }

   public void startJab(int type) {
      if (!this.worldObj.isRemote && this.getJabbing() == 0) {
         LivingEntity caster = this.getCaster();
         if (type == 8 && ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), EntityTentacle::isStriking)) {
            return;
         }

         this.setJabbing(1 | type);
      }
   }

   public void finishStrike() {
      if (!this.worldObj.isRemote) {
         this.strikeFinished = true;
      }
   }

   public int setJabbing(int i) {
      if ((i & 3) == 2) {
         LivingEntity caster = this.getCaster();
         if (this.modifierEntry != null && !this.worldObj.isRemote) {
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

         v = v.addVector(-this.posX, -this.posY, -this.posZ).normalize();
         this.motionX = v.xCoord * f;
         this.motionY = v.yCoord * f;
         this.motionZ = v.zCoord * f;
      }

      i = i & 3 | i & 12;
      this.dataWatcher.updateObject(2, (byte)i);
      return i;
   }

   public int getJabbing() {
      return this.dataWatcher.getWatchableObjectByte(2);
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
         if (!this.worldObj.isRemote) {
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
         Vec3 p = Vec3.createVectorHelper(this.zones[0] * radius, this.zones[1] * radius, this.zones[2] * radius);
         p.rotateAroundY(-this.getCaster().rotationYaw * (float) Math.PI / 180.0F);
         p.xCoord = p.xCoord + src.xCoord;
         p.yCoord = p.yCoord + src.yCoord;
         p.zCoord = p.zCoord + src.zCoord;
         list.sort(Comparator.comparingDouble(t -> t.hitVec.squareDistanceTo(p)));
         return list.get(
            Mth.floor_float(
               this.rand.nextInt(list.size()) * this.rand.nextFloat() * this.rand.nextFloat() * this.rand.nextFloat()
            )
         );
      } else {
         return null;
      }
   }

   public List<MovingObjectPosition> collect(Vec3 src, float radius) {
      List<MovingObjectPosition> list = new ArrayList<>();
      int x = Mth.floor_double(src.xCoord);
      int y = Mth.floor_double(src.yCoord);
      int z = Mth.floor_double(src.zCoord);
      int r = Mth.floor_double(radius);

      for (int i = -r; i <= r; i++) {
         for (int j = -r; j <= r; j++) {
            for (int k = -r; k <= r; k++) {
               if (!this.worldObj.isAirBlock(x + i, y + j, z + k)) {
                  MovingObjectPosition mop = this.worldObj
                     .rayTraceBlocks(Vectors.copy(src), Vec3.createVectorHelper(x + i + 0.5, y + j + 0.5, z + k + 0.5), false, true, false);
                  if (mop != null && mop.hitVec != null) {
                     list.add(mop);
                  }
               }
            }
         }
      }

      return list;
   }

   public void setDead() {
      super.setDead();
      if (this.hookedEntity != null && this.getCaster() != null && this.hookedEntity.getEntityId() == Vars.GRAB_ID.get(this.getCaster())) {
         Vars.GRAB_ID.set(this.getCaster(), -1);
      }
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      this.index = nbt.getByte("Index") & 255;
      this.idleOffset = Vec3.createVectorHelper(0.0, 0.0, 0.0);
      this.zones = new int[]{0, 0, 0};
      this.setJabbing(nbt.getByte("Jabbing") & 255);
      if (nbt.hasKey("ModifierEntry", 10) && (this.modifierEntry = ModifierEntry.readFromNBT(nbt.getCompoundTag("ModifierEntry"))) != null) {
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

      if (nbt.hasKey("AnchorPoint", 10)) {
         CompoundTag compound = nbt.getCompoundTag("AnchorPoint");
         this.anchorPoint = Vec3.createVectorHelper(compound.getDouble("x"), compound.getDouble("y"), compound.getDouble("z"));
         this.anchorSide = compound.getByte("side");
         this.anchorX = compound.getInteger("blockX");
         this.anchorY = compound.getInteger("blockY");
         this.anchorZ = compound.getInteger("blockZ");
      }

      this.isLifting = nbt.getBoolean("IsLifting");
      this.casterName = nbt.getString("CasterName");
      if (this.casterName != null && this.casterName.length() == 0) {
         this.casterName = null;
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      nbt.setByte("Index", (byte)this.index);
      nbt.setByte("Jabbing", (byte)this.getJabbing());
      if (this.modifierEntry != null) {
         nbt.setTag("ModifierEntry", this.modifierEntry.writeToNBT(new CompoundTag()));
      }

      if (this.anchorPoint != null) {
         CompoundTag compound = new CompoundTag();
         compound.setDouble("x", this.anchorPoint.xCoord);
         compound.setDouble("y", this.anchorPoint.yCoord);
         compound.setDouble("z", this.anchorPoint.zCoord);
         compound.setByte("side", (byte)this.anchorSide);
         compound.setInteger("blockX", this.anchorX);
         compound.setInteger("blockY", this.anchorY);
         compound.setInteger("blockZ", this.anchorZ);
         nbt.setTag("AnchorPoint", compound);
      }

      if (this.casterEntity != null && this.casterEntity instanceof Player) {
         if (this.casterName == null || this.casterName.length() == 0) {
            this.casterName = this.casterEntity.getCommandSenderName();
         }

         nbt.setBoolean("IsLifting", Vars.TENTACLE_LIFT.get(this.casterEntity));
      }

      nbt.setString("CasterName", this.casterName == null ? "" : this.casterName);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.getEntityId() : -1);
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

      buf.writeFloat((float)this.idleOffset.xCoord);
      buf.writeFloat((float)this.idleOffset.yCoord);
      buf.writeFloat((float)this.idleOffset.zCoord);
      buf.writeByte(this.index & 0xFF);
      buf.writeFloat(this.reachRange);
      buf.writeFloat(this.climbRange);
      buf.writeShort(this.maxStrikeCharge & 65535);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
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

      this.idleOffset = Vec3.createVectorHelper(buf.readFloat(), buf.readFloat(), buf.readFloat());
      this.index = buf.readByte() & 255;
      this.reachRange = buf.readFloat();
      this.climbRange = buf.readFloat();
      this.maxStrikeCharge = buf.readShort() & '\uffff';
   }

   public void writeSyncData(ByteBuf buf) {
      buf.writeInt(this.hookedEntity != null ? this.hookedEntity.getEntityId() : -1);
      if (this.anchorPoint != null) {
         buf.writeBoolean(true);
         buf.writeFloat((float)this.anchorPoint.xCoord);
         buf.writeFloat((float)this.anchorPoint.yCoord);
         buf.writeFloat((float)this.anchorPoint.zCoord);
         buf.writeByte(this.anchorSide);
      } else {
         buf.writeBoolean(false);
      }
   }

   public void readSyncData(ByteBuf buf) {
      this.hook(this.worldObj.getEntityByID(buf.readInt()));
      if (buf.readBoolean()) {
         this.anchorPoint = Vec3.createVectorHelper(buf.readFloat(), buf.readFloat(), buf.readFloat());
         this.anchorSide = buf.readByte();
         this.anchorSet = this.anchorPoint != null;
      }
   }
}
