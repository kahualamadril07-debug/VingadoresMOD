// Port integral de EntityTentacle (1.7.10) — tentáculo simbiote (848 linhas originais).
// NOTA (1.21.1): movimento manual do 1.7 (func_70071_h_) dentro de tick() apos super.tick()
// (Entity.tick nao move entidades planas); spawn/sync data (IEntityAdditionalSpawnData) e
// MessageTentacle.Anchor/MessageHookEntity adiados (rede F7) — caster resolvido via
// SynchedData CASTER_ID + nome (precedentes EntityTrickArrow/EntityGrapplingHook F6ae);
// field_70145_X (noClip) -> noPhysics; field_70178_ae (fireImmune) omitido (hurt() ja nega
// dano fora do jabbing e isOnFire() e falso); dataWatcher id 2 (jabbing) -> SynchedData BYTE;
// xOld (field_70142_S) sem campo no 1.21.1 — apenas xo/yo/zo;
// func_149746_a (acerto em bloco) -> BlockState.onProjectileHit (precedente F6af);
// func_149668_a (caixa de colisao do bloco) -> getCollisionShape vazio;
// getOffset de Vectors.getYawOffset simplificado p/ eyeHeight (ramo cliente omitido).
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
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityTentacle extends Entity implements IPiercingProjectile {
   public static final int STATE = 3;
   public static final int STATE_CHARGE = 1;
   public static final int STATE_LUNGE = 2;
   public static final int TYPE = 12;
   public static final int TYPE_GRAB = 4;
   public static final int TYPE_STRIKE = 8;

   // fiel: dataWatcher id 2 (jabbing byte)
   private static final EntityDataAccessor<Byte> JABBING = SynchedEntityData.defineId(EntityTentacle.class, EntityDataSerializers.BYTE);
   // NOTA: spawn data 1.7 (id do caster) via SynchedData — rede F7
   private static final EntityDataAccessor<Integer> CASTER_ID = SynchedEntityData.defineId(EntityTentacle.class, EntityDataSerializers.INT);

   private DamageProfile damageProfileJab = DamageProfiles.TENTACLE_JAB;
   private DamageProfile damageProfileStrike = DamageProfiles.TENTACLE_STRIKE;
   public LivingEntity casterEntity;
   private String casterName;
   public ModifierEntry modifierEntry;
   private Vec3 idleOffset = Vec3.ZERO;
   private int[] zones;
   public int index;
   private float reachRange;
   private float climbRange;
   private float climbTolerance;
   private int maxStrikeCharge;
   private boolean breakGlass;
   public Vec3 anchorDir = Vec3.ZERO;
   private Vec3 anchorPoint;
   private int anchorCooldown;
   private int anchorX;
   private int anchorY;
   private int anchorZ;
   private int anchorSide;
   private boolean anchorSet;
   private boolean isLifting;
   // fiel: entidade presa pelo tentáculo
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

   // compatibilidade com o stub anterior (campos públicos) — mesmos valores dos campos fiéis
   public Climbing climbing;
   public DamageProfile jabProfile;
   public DamageProfile strikeProfile;
   public int chargeTime;
   public float range;
   public boolean grief;

   public EntityTentacle(EntityType<?> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   // fiel: ctor original (World, caster, entry, offset, i, climbing, jabProfile, strikeProfile, chargeTime, range, grief)
   public EntityTentacle(
      Level level,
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
      this(SHEntities.TENTACLE.get(), level);
      this.casterEntity = caster;
      this.entityData.set(CASTER_ID, caster != null ? caster.getId() : -1);
      this.modifierEntry = entry;
      this.idleOffset = offset;
      this.index = i;
      this.climbing = c;
      this.zones = c != null && c.zones != null && i < c.zones.length ? c.zones[i] : new int[]{0, 0, 0};
      this.climbRange = c != null ? c.getRange() : 0.0F;
      this.climbTolerance = c != null ? c.getTolerance() : 0.0F;
      this.damageProfileJab = jabProfile;
      this.damageProfileStrike = strikeProfile;
      this.jabProfile = jabProfile;
      this.strikeProfile = strikeProfile;
      this.maxStrikeCharge = chargeTime;
      this.chargeTime = chargeTime;
      this.reachRange = range;
      this.range = range;
      this.breakGlass = grief;
      this.grief = grief;
      Vec3 v = getYawOffset(caster, offset.x, offset.y, offset.z);
      this.setPos(v.x, v.y, v.z);
      this.setYRot(0.0F);
      this.setXRot(0.0F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(JABBING, (byte)0);
      builder.define(CASTER_ID, -1);
   }

   public LivingEntity getCaster() {
      if (this.casterEntity == null) {
         int cid = this.entityData.get(CASTER_ID);
         if (cid >= 0 && this.level().getEntity(cid) instanceof LivingEntity living) {
            this.casterEntity = living;
         }
      }

      if (this.casterEntity == null
         && this.casterName != null
         && !this.casterName.isEmpty()
         && (this.casterEntity = this.findPlayerByName(this.casterName)) != null
         && !this.level().isClientSide()) {
         List<Integer> list = Vars.TENTACLES.get(this.casterEntity);
         if (list != null && list.size() != 4) {
            list = new ArrayList<>(list);
         } else {
            list = new ArrayList<>();
         }

         list.add(this.getId());
         Vars.TENTACLES.set(this.casterEntity, list);
         Vars.TENTACLES.sync(this.casterEntity);
         if (this.isLifting) {
            Vars.TENTACLE_LIFT.set(this.casterEntity, true).sync();
         }
      }

      return this.casterEntity;
   }

   private LivingEntity findPlayerByName(String name) {
      for (Player player : this.level().players()) {
         if (player.getName().getString().equals(name)) {
            return player;
         }
      }

      return null;
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return (this.getJabbing() & 12) != 8;
   }

   // NOTA: func_70053_R (getEyeHeight cliente) = 0 omitido — Entity.getEyeHeight() e final no 1.21.1;
   // o offset de spawn usa eyeHeight 0 explicito (getYawOffset local)

   // fiel: func_70027_ad (isOnFire) = false
   @Override
   public boolean isOnFire() {
      return false;
   }

   // fiel: func_70067_L (canBeCollidedWith)
   @Override
   public boolean canBeCollidedWith() {
      return this.getJabbing() > 0;
   }

   // fiel: func_70097_a (attackEntityFrom) — dano redirecionado ao caster durante o jabbing
   @Override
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

   // fiel: hook (MessageHookEntity.IHookingEntity) — local no port (precedente EntitySpellWhip; rede F7)
   public void hook(Entity entity) {
      LivingEntity caster = this.getCaster();
      if (entity != null && caster != null) {
         ModifierTentacles.forEach(caster, Vars.TENTACLES.get(caster), t -> t != this && t.hookedEntity != entity, t -> t.hookedEntity = null);
         float scale = Vars.SCALE.get(caster);
         float range = this.reachRange * scale;
         Vars.GRAB_DISTANCE.set(caster, Math.max(caster.distanceTo(entity) - 2.0F, 0.0F) / range).sync();
         Vars.GRABBED_BY.set(entity, caster.getId()).sync();
         Vars.GRAB_ID.set(caster, entity.getId()).sync();
         this.setJabbing(4);
      } else {
         if (caster != null && !ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), t -> t != this && t.hookedEntity == this.hookedEntity)) {
            Vars.GRAB_ID.set(caster, -1).sync();
         }

         this.setJabbing(0);
      }

      this.hookedEntity = entity;
      if (this.modifierEntry != null && this.level().isClientSide()) {
         this.modifierEntry.dispatchSoundAtEntity(this, entity != null ? SoundTrigger.GRAB : SoundTrigger.RELEASE);
      }
   }

   public void hookWithNotify(Entity entity) {
      this.hook(entity);
   }

   @Override
   public void tick() {
      super.tick();
      this.onEntityUpdate();
      this.onUpdateLogic();
   }

   // fiel: func_70071_h_ (onEntityUpdate) — movimento manual + colisao do lunge
   private void onEntityUpdate() {
      this.xo = this.xOld = this.getX();
      this.yo = this.yOld = this.getY();
      this.zo = this.zOld = this.getZ();
      // NOTA: tratamentos do super.onEntityUpdate 1.7 (fogo/agua/empurra-blocos) cobertos pelo baseTick do super.tick()
      if ((this.getJabbing() & 3) == 2) {
         Vec3 src = this.position();
         Vec3 dst = src.add(this.getDeltaMovement());
         HitResult mop = Raytrace.rayTraceBlocks(this.level(), src, dst, 0);
         if (mop != null && mop.getType() == HitResult.Type.BLOCK && mop.getLocation() != null) {
            dst = mop.getLocation();
         }

         if (!this.level().isClientSide()) {
            Entity entity = null;
            LivingEntity caster = this.getCaster();
            List<Entity> list = this.level().getEntities(this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0, 1.0, 1.0));
            float f = this.isGrabbing() ? 0.6F : 0.3F;
            double d = 0.0;

            for (Entity entity1 : list) {
               if (entity1 != caster && this.canImpact(entity1)) {
                  AABB aabb = entity1.getBoundingBox().inflate(f, f, f);
                  Vec3 hitPos = aabb.clip(src, dst).orElse(null);
                  if (hitPos != null) {
                     double d1 = src.distanceTo(hitPos);
                     if (d1 < d || d == 0.0) {
                        entity = entity1;
                        d = d1;
                     }
                  }
               }
            }

            if (entity != null) {
               mop = new EntityHitResult(entity, dst);
            }
         }

         if (mop != null && mop.getType() != HitResult.Type.MISS) {
            this.onImpact(mop);
         }
      }

      Vec3 motion = this.getDeltaMovement();
      double nx = this.getX() + motion.x;
      double ny = this.getY() + motion.y;
      double nz = this.getZ() + motion.z;
      float f1 = Mth.sqrt((float)(motion.x * motion.x + motion.z * motion.z));
      float yaw = (float)(Math.atan2(motion.x, motion.z) * 180.0 / Math.PI);
      float pitch = (float)(Math.atan2(motion.y, f1) * 180.0 / Math.PI);

      while (pitch - this.xRotO < -180.0F) {
         this.xRotO -= 360.0F;
      }

      while (pitch - this.xRotO >= 180.0F) {
         this.xRotO += 360.0F;
      }

      while (yaw - this.yRotO < -180.0F) {
         this.yRotO -= 360.0F;
      }

      while (yaw - this.yRotO >= 180.0F) {
         this.yRotO += 360.0F;
      }

      this.setXRot(this.xRotO + (pitch - this.xRotO) * 0.2F);
      this.setYRot(this.yRotO + (yaw - this.yRotO) * 0.2F);
      float f2 = 0.99F;
      if (this.isInWater()) {
         for (int i = 0; i < 4; i++) {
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

         f2 = 0.8F;
      }

      this.setDeltaMovement(motion.x * f2, motion.y * f2, motion.z * f2);
      this.setPos(nx, ny, nz);
   }

   // fiel: func_70030_z (onUpdate) — logica principal apos super.onUpdate()
   private void onUpdateLogic() {
      this.prevGrabTimer = this.grabTimer;
      this.prevStrikeTimer = this.strikeTimer;
      this.prevAnchorTimer = this.anchorTimer;
      LivingEntity caster = this.getCaster();
      if (caster != null) {
         if (!this.level().isClientSide() && (this.level().dimension() != caster.level().dimension() || this.distanceToSqr(caster) > 4096.0)) {
            Vars.TENTACLES.set(caster, null).sync();
            this.discard();
         }

         if (this.hookedEntity != null
            && (!this.hookedEntity.isAlive()
               || !this.canImpact(this.hookedEntity)
               || this.distanceToSqr(this.hookedEntity) > (this.reachRange + 32.0F) * (this.reachRange + 32.0F))) {
            this.hook(null);
         }

         if (this.anchorCooldown > 0 && --this.anchorCooldown == 0 && this.anchorSet) {
            if (this.level().isClientSide() && this.modifierEntry != null) {
               this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.ANCHOR);
            }

            this.anchorSet = false;
         }

         Vec3 v = getYawOffset(caster, this.idleOffset.x, this.idleOffset.y, this.idleOffset.z);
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
         } else if ((jab & 3) == 1 && ++this.strikeCharge == this.maxStrikeCharge && this.level().isClientSide() && this.modifierEntry != null) {
            this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.STRIKE_CHARGED);
         }

         if (jab == 0 && lift) {
            if (!this.level().isClientSide()) {
               if (this.anchorPoint != null && this.level().getBlockState(new BlockPos(this.anchorX, this.anchorY, this.anchorZ)).isAir()) {
                  this.setAnchorPoint(null);
               }

               Vec3 c = Vectors.centerOf(caster);
               float f = this.climbTolerance * this.climbTolerance;
               float f1 = 6.0F;
               Vec3 src = new Vec3(
                  c.x + (caster.getX() - this.casterPrevX) * f1,
                  c.y + (caster.getY() - this.casterPrevY) * f1 / 2.0,
                  c.z + (caster.getZ() - this.casterPrevZ) * f1
               );
               if (this.anchorPoint == null
                  || this.isAnchored() && this.anchorPoint.distanceToSqr(src) > f && this.anchorPoint.distanceToSqr(Vectors.centerOf(caster)) > f) {
                  HitResult mop = this.findAnchorPoint(src, this.climbRange);
                  if (mop != null && mop.getLocation() != null) {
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
               Vec3 off = new Vec3(
                  0.0,
                  0.0,
                  -(Math.min(this.hookedEntity.getBbWidth(), this.hookedEntity.getBbHeight()) + this.getBbWidth()) / 2.0F
               );
               off = rotateAroundX17(off, -(float)Math.toRadians(caster.getXRot()));
               off = rotateAroundY17(off, -(float)Math.toRadians(caster.getYRot()));
               v = off.add(
                  this.hookedEntity.getX(),
                  this.hookedEntity.getBoundingBox().minY + (this.hookedEntity.getBbHeight() - this.getBbHeight()) / 2.0F,
                  this.hookedEntity.getZ()
               );
            } else {
               if (this.isStriking()) {
                  v = Vectors.getOffsetCoords(caster, 0.5F * (this.idleOffset.x > 0.0 ? 1 : -1), 0.0, 0.5);
               }

               if (!this.level().isClientSide()) {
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
            Vec3 motion = this.getDeltaMovement().scale(f1);
            motion = motion.add((v.x - this.getX()) * f, (v.y - this.getY()) * f, (v.z - this.getZ()) * f);
            this.setDeltaMovement(motion);
         }

         if (this.anchorSide != -1) {
            net.minecraft.core.Direction dir = net.minecraft.core.Direction.from3DDataValue(this.anchorSide);
            float f = 0.2F;
            this.anchorDir = this.anchorDir.add(
               (-dir.getStepX() - this.anchorDir.x) * f,
               (-dir.getStepY() - this.anchorDir.y) * f,
               (-dir.getStepZ() - this.anchorDir.z) * f
            );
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

   // fiel: onImpact (MovingObjectPosition 1.7)
   public void onImpact(HitResult mop) {
      if (!this.level().isClientSide()) {
         int type = this.getJabbing() & 12;
         if (mop instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = this.level().getBlockState(pos);
            boolean flag = true;
            if (type != 4) {
               if (this.breakGlass && isGlass(state) && GriefRules.TENTACLEJAB.get()) {
                  this.level().destroyBlock(pos, true);
               }

               // NOTA: func_149746_a (acerto em bloco 1.7) omitido — BlockState.onProjectileHit
               // exige Projectile (1.21.1); tentaculo nao e projetil (precedente EntityProjectile igual)
            } else if (this.getCaster() instanceof ServerPlayer player) {
               // fiel: right-click do caster no bloco via tentaculo (item embutido null do 1.7 -> mao principal)
               player.gameMode.useItemOn(player, this.level(), player.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND, blockHit);
               this.setJabbing(0);
               flag = false;
            }

            if (flag && state.getCollisionShape(this.level(), pos).isEmpty()) {
               return;
            }
         }

         if (this.modifierEntry != null) {
            this.modifierEntry
               .dispatchSoundAtEntity(this, type == 8 ? SoundTrigger.STRIKE_IMPACT : (type == 4 ? SoundTrigger.GRAB_IMPACT : SoundTrigger.JAB_IMPACT));
         }

         if (mop instanceof EntityHitResult entityHit && entityHit.getEntity() != null) {
            if (type == 4) {
               this.hookWithNotify(entityHit.getEntity());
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

            profile.apply(entityHit.getEntity(), caster, ModDamageSources.causeTentacleDamage(this, caster), mult, false);
         }

         this.setJabbing(0);
      }
   }

   private static boolean isGlass(BlockState state) {
      return state.getBlock() instanceof TransparentBlock
         && !(state.getBlock() instanceof LeavesBlock)
         && !(state.getBlock() instanceof net.minecraft.world.level.block.IceBlock);
   }

   public void startJab(int type) {
      if (!this.level().isClientSide() && this.getJabbing() == 0) {
         LivingEntity caster = this.getCaster();
         if (type == 8 && ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), EntityTentacle::isStriking)) {
            return;
         }

         this.setJabbing(1 | type);
      }
   }

   public void finishStrike() {
      if (!this.level().isClientSide()) {
         this.strikeFinished = true;
      }
   }

   public int setJabbing(int i) {
      if ((i & 3) == 2) {
         LivingEntity caster = this.getCaster();
         if (this.modifierEntry != null && !this.level().isClientSide()) {
            this.modifierEntry
               .dispatchSoundAtEntity(caster, (i & 12) == 8 ? SoundTrigger.STRIKE_START : ((i & 12) == 4 ? SoundTrigger.GRAB_START : SoundTrigger.JAB_START));
         }

         float f;
         Vec3 v;
         f = 2.0F;
         double range = this.reachRange * (caster != null ? Vars.SCALE.get(caster) : 1.0F);
         HitResult mop = caster != null ? Raytrace.rayTrace(caster, (float)range, 0, 1.0F) : null;
         // NOTA: guard de caster nulo (o original desreferenciava — carga de NBT sem caster)
         Vec3 hit = mop != null ? mop.getLocation() : null;
         if (hit != null) {
            v = hit;
         } else if (caster != null) {
            v = Vectors.getOffsetCoords(caster, 0.0, 0.0, range);
         } else {
            v = this.position();
         }

         if ((i & 12) == 8) {
            f = Math.min((float)this.strikeCharge / this.maxStrikeCharge, 1.0F);
            f *= f;
            if (!(f > 0.3F)) {
               return this.setJabbing(0);
            }

            f = 1.5F + f * 2.0F;
         }

         v = v.subtract(this.position()).normalize();
         this.setDeltaMovement(v.x * f, v.y * f, v.z * f);
      }

      i = i & 3 | i & 12;
      this.entityData.set(JABBING, (byte)i);
      return i;
   }

   public int getJabbing() {
      return this.entityData.get(JABBING);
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
         if (!this.level().isClientSide()) {
            com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(
               new com.fiskmods.heroes.common.network.MessageTentacle.Anchor(this, vec3, side), this.level().dimension());
         } else if (this.modifierEntry != null && (vec3 == null || this.anchorCooldown == 0)) {
            this.modifierEntry.dispatchSoundAtEntity(this, vec3 == null ? SoundTrigger.UNANCHOR : SoundTrigger.ANCHOR);
         }
      }
   }

   public void setAnchorPoint(HitResult mop) {
      Vec3 vec3 = null;
      int side = -1;
      if (mop != null) {
         vec3 = mop.getLocation();
         if (mop instanceof BlockHitResult blockHit) {
            side = blockHit.getDirection().get3DDataValue();
            this.anchorX = blockHit.getBlockPos().getX();
            this.anchorY = blockHit.getBlockPos().getY();
            this.anchorZ = blockHit.getBlockPos().getZ();
         }
      } else {
         this.anchorX = this.anchorY = this.anchorZ = 0;
      }

      this.setAnchorPoint(vec3, side);
   }

   public HitResult findAnchorPoint(Vec3 src, float radius) {
      List<HitResult> list = this.collect(src, radius);
      if (!list.isEmpty()) {
         int[] z = this.zones != null ? this.zones : new int[]{0, 0, 0};
         Vec3 p = new Vec3(z[0] * radius, z[1] * radius, z[2] * radius);
         LivingEntity caster = this.getCaster();
         p = rotateAroundY17(p, -caster.getYRot() * (float)Math.PI / 180.0F);
         p = p.add(src);
         final Vec3 target = p;
         list.sort(Comparator.comparingDouble(t -> t.getLocation().distanceToSqr(target)));
         return list.get(
            Mth.floor(this.getRandom().nextInt(list.size()) * this.getRandom().nextFloat() * this.getRandom().nextFloat() * this.getRandom().nextFloat())
         );
      } else {
         return null;
      }
   }

   public List<HitResult> collect(Vec3 src, float radius) {
      List<HitResult> list = new ArrayList<>();
      int x = Mth.floor(src.x);
      int y = Mth.floor(src.y);
      int z = Mth.floor(src.z);
      int r = Mth.floor(radius);

      for (int i = -r; i <= r; i++) {
         for (int j = -r; j <= r; j++) {
            for (int k = -r; k <= r; k++) {
               BlockPos pos = new BlockPos(x + i, y + j, z + k);
               if (!this.level().getBlockState(pos).isAir()) {
                  HitResult mop = Raytrace.rayTraceBlocks(this.level(), src, new Vec3(x + i + 0.5, y + j + 0.5, z + k + 0.5));
                  if (mop != null && mop.getType() == HitResult.Type.BLOCK) {
                     list.add(mop);
                  }
               }
            }
         }
      }

      return list;
   }

   // fiel: func_70106_y (setDead)
   @Override
   public void remove(net.minecraft.world.entity.Entity.RemovalReason reason) {
      if (this.hookedEntity != null && this.getCaster() != null && this.hookedEntity.getId() == Vars.GRAB_ID.get(this.getCaster())) {
         Vars.GRAB_ID.set(this.getCaster(), -1).sync();
      }

      super.remove(reason);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag compound) {
      this.index = compound.getByte("Index") & 255;
      this.idleOffset = Vec3.ZERO;
      this.zones = new int[]{0, 0, 0};
      this.setJabbing(compound.getByte("Jabbing") & 255);
      if (compound.contains("ModifierEntry", net.minecraft.nbt.Tag.TAG_COMPOUND)
         && (this.modifierEntry = ModifierEntry.readFromNBT(compound.getCompound("ModifierEntry"))) != null) {
         Tentacles t = this.modifierEntry.get(PowerProperty.TENTACLES);
         Climbing c = this.modifierEntry.get(PowerProperty.CLIMBING);
         TentacleStrike strike = this.modifierEntry.get(PowerProperty.TENTACLE_STRIKE);
         if (t != null && this.index < t.positions.length) {
            this.idleOffset = t.positions[this.index];
         }

         if (c != null && c.zones != null && this.index < c.zones.length) {
            this.zones = c.zones[this.index];
         }

         if (c != null) {
            this.climbRange = c.getRange();
            this.climbTolerance = c.getTolerance();
         }

         this.damageProfileJab = this.modifierEntry.get(PowerProperty.DAMAGE_PROFILE);
         if (strike != null) {
            this.damageProfileStrike = strike.getProfile();
            this.maxStrikeCharge = strike.getChargeTime();
         }

         Float rangeVal = this.modifierEntry.get(PowerProperty.RANGE);
         if (rangeVal != null) {
            this.reachRange = rangeVal;
         }

         Boolean glassVal = this.modifierEntry.get(PowerProperty.CAN_BREAK_GLASS);
         if (glassVal != null) {
            this.breakGlass = glassVal;
         }
      }

      if (compound.contains("AnchorPoint", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
         CompoundTag anchor = compound.getCompound("AnchorPoint");
         this.anchorPoint = new Vec3(anchor.getDouble("x"), anchor.getDouble("y"), anchor.getDouble("z"));
         this.anchorSide = anchor.getByte("side");
         this.anchorX = anchor.getInt("blockX");
         this.anchorY = anchor.getInt("blockY");
         this.anchorZ = anchor.getInt("blockZ");
      }

      this.isLifting = compound.getBoolean("IsLifting");
      this.casterName = compound.getString("CasterName");
      if (this.casterName != null && this.casterName.isEmpty()) {
         this.casterName = null;
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putByte("Index", (byte)this.index);
      compound.putByte("Jabbing", (byte)this.getJabbing());
      if (this.modifierEntry != null) {
         compound.put("ModifierEntry", this.modifierEntry.writeToNBT(new CompoundTag()));
      }

      if (this.anchorPoint != null) {
         CompoundTag anchor = new CompoundTag();
         anchor.putDouble("x", this.anchorPoint.x);
         anchor.putDouble("y", this.anchorPoint.y);
         anchor.putDouble("z", this.anchorPoint.z);
         anchor.putByte("side", (byte)this.anchorSide);
         anchor.putInt("blockX", this.anchorX);
         anchor.putInt("blockY", this.anchorY);
         anchor.putInt("blockZ", this.anchorZ);
         compound.put("AnchorPoint", anchor);
      }

      if (this.casterEntity != null && this.casterEntity instanceof Player) {
         if (this.casterName == null || this.casterName.isEmpty()) {
            this.casterName = this.casterEntity.getName().getString();
         }

         compound.putBoolean("IsLifting", Vars.TENTACLE_LIFT.get(this.casterEntity));
      }

      compound.putString("CasterName", this.casterName == null ? "" : this.casterName);
   }

   // fiel: writeSyncData do original (MessageTentacle.Sync) — spawn data (writeSpawnData) nao portado:
   // no 1.21.1 o cliente resolve o caster pelo CASTER_ID sincronizado e entry/offset/ranges vem do NBT
   public void writeSyncData(io.netty.buffer.ByteBuf buf) {
      buf.writeInt(this.hookedEntity != null ? this.hookedEntity.getId() : -1);
      if (this.anchorPoint != null) {
         buf.writeBoolean(true);
         buf.writeFloat((float) this.anchorPoint.x);
         buf.writeFloat((float) this.anchorPoint.y);
         buf.writeFloat((float) this.anchorPoint.z);
         buf.writeByte(this.anchorSide);
      } else {
         buf.writeBoolean(false);
      }
   }

   public void readSyncData(io.netty.buffer.ByteBuf buf) {
      this.hook(this.level().getEntity(buf.readInt()));
      if (buf.readBoolean()) {
         this.anchorPoint = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
         this.anchorSide = buf.readByte();
         this.anchorSet = this.anchorPoint != null;
      }
   }

   // fiel: Vectors.getYawOffset (partialTicks=1) — rotacao Y por -yaw + posicao + eye offset
   private static Vec3 getYawOffset(LivingEntity entity, double x, double y, double z) {
      Vec3 offset = rotateAroundY17(new Vec3(x, y, z), -(float)Math.toRadians(entity.getYRot()));
      return new Vec3(entity.getX() + offset.x, entity.getY() + 0.0 + offset.y, entity.getZ() + offset.z); // fiel: eyeHeight tentaculo = 0
   }

   // fiel: Vec3.rotateAroundX do 1.7 (o Vectors do port usa a convencao espelhada nesta formula)
   private static Vec3 rotateAroundX17(Vec3 v, double angle) {
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      return new Vec3(v.x, v.y * cos + v.z * sin, v.z * cos - v.y * sin);
   }

   // fiel: Vec3.rotateAroundY do 1.7
   private static Vec3 rotateAroundY17(Vec3 v, double angle) {
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      return new Vec3(v.x * cos + v.z * sin, v.y, v.z * cos - v.x * sin);
   }
}
