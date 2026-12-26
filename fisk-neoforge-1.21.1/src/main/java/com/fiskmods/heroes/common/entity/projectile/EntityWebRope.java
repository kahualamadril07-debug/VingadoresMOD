// Port fiel de EntityWebRope (1.7.10) — corda de teia integral (swing/pull/rappel).
// NOTA (1.21.1): DW18 (flags disconnected/cut) + DW19 (length) -> SynchedEntityData;
// spawn data -> dados sincronizados; func_70060_a (moveRelative) + moveStrafing/moveForward
// inexistentes — matematica fiel com yaw em applyMotion; Raytrace.src/dir -> clip inline;
// bloco de teia via entidade/destroyBlock modernos; MessageHookEntity (rede) fase 7.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.SaveHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;

public class EntityWebRope extends AbstractEntityGrapplingHook implements IButtonActivator {
   private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(EntityWebRope.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(EntityWebRope.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> ANIMATION_ID = SynchedEntityData.defineId(EntityWebRope.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Byte> PULL_WEB = SynchedEntityData.defineId(EntityWebRope.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Float> SHOOT_YAW = SynchedEntityData.defineId(EntityWebRope.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> SHOOT_PITCH = SynchedEntityData.defineId(EntityWebRope.class, EntityDataSerializers.FLOAT);

   public Animation animation;
   public boolean isPullWeb;
   public float pullRange;
   public float targetLength = -1.0F;
   private Vec3 prevShooterPos;
   private boolean velocityInitialized;
   private float shootYaw;
   private float shootPitch;
   public int pullTicks;
   public int blockSide;
   public int ticksDetached;
   public float tension = 1.0F;
   public float prevTension;
   public int rappelDirection;
   private EntityWebRope.MotionProxy motionProxy;
   public double endMotX;
   public double endMotY;
   public double endMotZ;
   public double endX;
   public double prevEndX;
   public double endY;
   public double prevEndY;
   public double endZ;
   public double prevEndZ;

   public EntityWebRope(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   public EntityWebRope(Level level, LivingEntity shooter, Animation anim, boolean pull, float range) {
      this(SHEntities.WEB_ROPE.get(), level);
      this.animation = anim;
      this.isPullWeb = pull;
      this.pullRange = range;
      this.entityData.set(ANIMATION_ID, anim != null ? anim.ordinal() : -1);
      this.entityData.set(PULL_WEB, (byte)(pull ? 1 : 0));
      this.setOwner(shooter);
      this.shootFrom(shooter, 1.0F);
   }

   public EntityWebRope(Level level, LivingEntity shooter, Animation anim) {
      this(level, shooter, anim, false, 0.0F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FLAGS, (byte)0);
      builder.define(LENGTH, -1.0F);
      builder.define(ANIMATION_ID, -1);
      builder.define(PULL_WEB, (byte)0);
      builder.define(SHOOT_YAW, 0.0F);
      builder.define(SHOOT_PITCH, 0.0F);
   }

   @Override
   public void tick() {
      if (this.level().isClientSide()) {
         // NOTA (1.21.1): spawn data 1.7 (animation/pull/shoot yaw-pitch) ≈ dados sincronizados no cliente
         this.isPullWeb = this.entityData.get(PULL_WEB) > 0;
         int animId = this.entityData.get(ANIMATION_ID);
         this.animation = animId >= 0 && animId < Animation.values().length ? Animation.values()[animId] : null;
         this.shootYaw = this.entityData.get(SHOOT_YAW);
         this.shootPitch = this.entityData.get(SHOOT_PITCH);
      }

      super.tick();
   }

   public boolean rappel(int direction) {
      if (this.getLength() != -1.0F) {
         if (direction > 0 && this.targetLength != -1.0F && this.targetLength <= 0.5F) {
            return false;
         }

         direction = Mth.clamp(this.rappelDirection + direction, -1, 1);
         if (this.rappelDirection != direction) {
            this.rappelDirection = direction;
            return true;
         }
      }

      return false;
   }

   // fiel: velocidade do atirador no tick anterior (original: getShooterVelocity)
   public double getShooterVelocity() {
      return this.prevShooterPos != null ? this.prevShooterPos.distanceTo(Vectors.centerOf(this.getShooter())) : 0.0;
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double distance) {
      return !this.isPullWeb && this.inGround && !this.isDisconnected() && this.getShooter() != null && super.shouldRenderAtSqrDistance(distance);
   }

   // fiel: disparo inicial (original: shootFrom — posiciona no servidor; velocidade via yaw/pitch guardados)
   protected void shootFrom(Entity shooter, float velocity) {
      if (this.velocityInitialized) {
         this.setYRot(this.shootYaw);
         this.setXRot(this.shootPitch);
         float yawRad = this.getYRot() / 180.0F * (float)Math.PI;
         float pitchRad = this.getXRot() / 180.0F * (float)Math.PI;
         double mx = -Mth.sin(yawRad) * Mth.cos(pitchRad);
         double mz = Mth.cos(yawRad) * Mth.cos(pitchRad);
         double my = -Mth.sin(pitchRad);
         // NOTA (1.21.1): getStrayFactor()=1.0 e campo horizontal do TrickArrow 1.7 — fator 1.0 fiel p/ a corda
         this.shoot(mx, my, mz, velocity * this.getVelocityFactor(), 1.0F);
      } else if (!this.level().isClientSide()) {
         this.setYRot(this.shootYaw = shooter.getYRot());
         this.setXRot(this.shootPitch = shooter.getXRot());
         this.entityData.set(SHOOT_YAW, this.shootYaw);
         this.entityData.set(SHOOT_PITCH, this.shootPitch);
         float yawRad = this.getYRot() / 180.0F * (float)Math.PI;
         this.setPos(
            shooter.getX() - Mth.cos(yawRad) * 0.16F,
            shooter.getY() + shooter.getEyeHeight() - 0.1,
            shooter.getZ() - Mth.sin(yawRad) * 0.16F
         );
      }
   }

   @Override
   public float getVelocityFactor() {
      return 12.0F;
   }

   @Override
   protected float getGravityVelocity() {
      return 0.01F;
   }

   @Override
   public boolean canBeCollidedWith() {
      return this.hookedEntity != null;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() != null && this.getShooter() != null && source.getEntity() != this.getShooter() && this.canBeCollidedWith()) {
         this.hookWithNotify(null);
         this.setCut(true);
         if (!this.level().isClientSide()) {
            this.level().playSound(null, this.blockPosition(), SHSounds.ENTITY_WEBROPE_CUT.getEvent(), SoundSource.NEUTRAL, 1.0F, 1.0F);
         }
      }

      return false;
   }

   public void updateHookedEntity(Entity e) {
      Entity shooter = this.getShooter();
      if (shooter != null) {
         if (this.tickCount > 10 && shooter instanceof LivingEntity livingShooter && SHReflection.getSwingProgressInt(livingShooter) > 0) {
            double d0 = shooter.getX() - this.getX();
            double d1 = shooter.getY() - this.getY();
            double d2 = shooter.getZ() - this.getZ();
            double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
            this.hookedEntity.setDeltaMovement(
               this.hookedEntity.getDeltaMovement().add(d0 / d3 * 2.0, d1 / d3 * 1.5, d2 / d3 * 2.0)
            );
            this.setDisconnected(true);
         } else {
            double posX = shooter.getX();
            double posY = shooter.getBoundingBox().minY + shooter.getBbHeight() / 2.0F;
            double posZ = shooter.getZ();
            double x = e.getX();
            double y = e.getY() + e.getBbHeight() / 2.0F;
            double z = e.getZ();
            if (this.getLength() < 0.0F) {
               // NOTA (1.21.1): Entity.distanceTo(x,y,z) 1.7 ≈ sqrt(distanceToSqr) moderno
               this.setLength((float)Math.sqrt(this.distanceToSqr(posX, posY, posZ)));
            }

            double stiffness = 0.2;
            float speed = 1.0F;
            Vec3 v = this.restrictMotion(posX, posY, posZ, x, y, z, stiffness);
            if (v != null) {
               e.move(MoverType.SELF, v);
               e.setDeltaMovement(e.getDeltaMovement().add(v));
               e.fallDistance = 0.0F;
            }
         }
      }
   }

   @Override
   public void updateAll(Player player, HeroIteration iter, ItemStack heldItem) {
      if (!this.isDisconnected()) {
         if (!this.level().isClientSide() && !this.isPullWeb && player == this.getShooter() && !Modifier.WEB_SWINGING.test(player, iter)) {
            this.setDisconnected(true);
            return;
         }

         if (!this.isPullWeb && this.hookedEntity != null) {
            if (player == this.hookedEntity) {
               this.updateHookedEntity(player);
            }
         } else if (player == this.getShooter()) {
            if (this.isPullWeb) {
               if (this.hookedEntity != null && ++this.pullTicks <= 10) {
                  Vec3 src = Vectors.centerOf(player);
                  // fiel: func_72444_a (subtractReverse) — direcao do jogador p/ o alvo
                  Vec3 v = Vectors.centerOf(this.hookedEntity).subtract(src).normalize();
                  double d = 1.0;
                  double d1 = 0.5;
                  v = Vectors.multiply(v, d1);
                  player.setDeltaMovement(player.getDeltaMovement().x * d + v.x, player.getDeltaMovement().y * d + v.y, player.getDeltaMovement().z * d + v.z);
                  player.fallDistance = 0.0F;
                  if (!this.level().isClientSide()) {
                     double w = 0.0;
                     AABB expandBox = player.getBoundingBox().inflate(w, w, w);
                     Entity target = null;

                     for (Entity t : player.level().getEntities(player, expandBox)) {
                        if (t.canBeCollidedWith() && t.getBoundingBox() != null && t.getBoundingBox().intersects(player.getBoundingBox())) {
                           target = t;
                           break;
                        }
                     }

                     if (target == null) {
                        // NOTA (1.21.1): Raytrace.rayTrace(src, dir) do util 1.7 ≈ clip + varredura inline
                        Vec3 dst = src.add(player.getDeltaMovement());
                        BlockHitResult blockHit = player
                           .level()
                           .clip(new ClipContext(src, dst, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
                        Vec3 dstEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : dst;
                        Entity rayTarget = null;
                        double rayBest = 0.0;
                        for (Entity t : player.level().getEntities(player, player.getBoundingBox().move(player.getDeltaMovement()).inflate(1.0, 1.0, 1.0))) {
                           if (t.canBeCollidedWith()) {
                              Optional<Vec3> hitPos = t.getBoundingBox().inflate(0.3).clip(src, dstEnd);
                              if (hitPos.isPresent()) {
                                 double dist = src.distanceTo(hitPos.get());
                                 if (dist < rayBest || rayBest == 0.0) {
                                    rayTarget = t;
                                    rayBest = dist;
                                 }
                              }
                           }
                        }

                        if (rayTarget instanceof Player p) {
                           // NOTA (1.21.1): canAttackPlayer (1.7) ≈ canHarmPlayer moderno (creative/PVP/times)
                           if (!player.canHarmPlayer(p)) {
                              rayTarget = null;
                           }
                        }

                        if (rayTarget != null) {
                           target = rayTarget;
                        }
                     }

                     if (target != null) {
                        Vec3 pm = player.getDeltaMovement();
                        double vel = Math.sqrt(pm.x * pm.x + pm.y * pm.y + pm.z * pm.z);
                        float damage = (float)vel * 3.0F - 1.0F;
                        if (damage > 0.0F) {
                           damage += 3.0F;
                           if (iter != null) {
                              damage = ArmorAttribute.IMPACT_DAMAGE.get(player, iter.hero, damage);
                           }

                           double knockback = 0.75;
                           if (target != player && target.hurt(ModDamageSources.COLLISION.apply(player), damage)) {
                              Vec3 tm = target.getDeltaMovement();
                              target.setDeltaMovement(tm.x + pm.x * knockback, tm.y + (pm.y * knockback + 0.1), tm.z + pm.z * knockback);
                              player.setDeltaMovement(pm.x - pm.x * knockback / 2.0, pm.y - pm.y * knockback / 2.0, pm.z - pm.z * knockback / 2.0);
                              target.invulnerableTime = 20;
                              player.fallDistance = 0.0F;
                              if (iter != null) {
                                 iter.hero
                                    .getEnabledModifiers(player, Modifier.WEB_SWINGING)
                                    .forEach(t -> t.dispatchSoundAtEntity(player, SoundTrigger.IMPACT));
                              }
                           }
                        }

                        this.setDisconnected(true);
                     }
                  }
               } else if (this.inGround && ++this.pullTicks <= 5) {
                  Entity e = player;
                  Vec3 v = new Vec3(this.getX() - e.getX(), this.getY() - e.getY(), this.getZ() - e.getZ()).normalize();
                  double d = 1.0;
                  double d1 = 0.4;
                  if (this.hookedEntity != null) {
                     e = this.hookedEntity;
                     d1 *= -0.7;
                  }

                  v = Vectors.multiply(v, d1);
                  Vec3 dm = e.getDeltaMovement();
                  e.setDeltaMovement(dm.x * d + v.x, dm.y * d + v.y + 0.15, dm.z * d + v.z);
                  e.fallDistance = 0.0F;
               }
            } else if (SHReflection.getSwingProgressInt(player) > 0 && this.tickCount > 10) {
               if (this.inGround) {
                  Vec3 pm = player.getDeltaMovement();
                  Vec3 v = new Vec3(pm.x, pm.y + Mth.clamp((this.getY() - player.getY()) * 0.1, -1.0, 1.0), pm.z);
                  double d = 0.9;
                  player.setDeltaMovement(pm.x * d + v.x, pm.y * d + v.y, pm.z * d + v.z);
                  if (!player.onGround() && this.prevShooterPos != null && this.prevShooterPos.distanceToSqr(Vectors.centerOf(player)) > 2.0) {
                     Animation anim = Animation.SWING_TRICK;
                     if (this.animation != Animation.SWING_DEFAULT && this.random.nextDouble() > 0.3) {
                        anim = this.animation == Animation.SWING_RIGHT ? Animation.SWING_TRICK_RIGHT : Animation.SWING_TRICK_LEFT;
                     }

                     float f = (float)this.prevShooterPos.distanceTo(new Vec3(player.getX(), this.prevShooterPos.y, player.getZ()));
                     Vars.PLAYER_ANIMATION.get(player).add(anim, (int)(30.0F - Math.min(f + 0.5F, 3.0F) * 4.0F), new AnimationEntry(Animation.SWING_DIVE, 5));
                     SHHelper.dispatchSound(player, SoundTrigger.RELEASE, Modifier.WEB_SWINGING);
                  }

                  if (!this.level().isClientSide()) {
                     int x = Mth.floor(this.getX());
                     int y = Mth.floor(this.getY());
                     int z = Mth.floor(this.getZ());
                     BlockPos pos = new BlockPos(x, y, z);
                     var state = this.level().getBlockState(pos);
                     if (state.is(Blocks.COBWEB)) {
                        // fiel: onEntityCollidedWithBlock + harvest da teia (mapeado p/ API moderna; entityInside 1.21 e protected — omitido)
                        AABB aabb = state.getShape(this.level(), pos).bounds().move(x, y, z);
                        if (aabb.intersects(this.getBoundingBox())) {
                           this.level().destroyBlock(pos, true, player);
                        }
                     }
                  }
               }

               this.setDisconnected(true);
            } else if (this.inGround) {
               if (this.motionProxy == null) {
                  this.motionProxy = new EntityWebRope.EntityMotionProxy(player);
               }

               if (this.tension >= 1.0F) {
                  player.fallDistance = 0.0F;
               }

               // NOTA (1.21.1): moveStrafing/moveForward (campos 1.7) inexistentes — 0.0F como no salto F6x
               this.applyMotion(
                  player,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  player.getX(),
                  player.getBoundingBox().maxY,
                  player.getZ(),
                  0.0F,
                  0.0F,
                  this.motionProxy
               );
            }
         }
      }
   }

   public void applyMotion(
      Entity e, double posX, double posY, double posZ, double x, double y, double z, float strafe, float forward, EntityWebRope.MotionProxy proxy
   ) {
      double stiffness = 0.2;
      float speed = 1.0F;
      Vec3 v = this.restrictMotion(posX, posY, posZ, x, y, z, stiffness);
      if (v != null) {
         if (e == this) {
            this.endX = this.endX + v.x;
            this.endY = this.endY + v.y;
            this.endZ = this.endZ + v.z;
         } else {
            float vel = (float)Math.sqrt(e.getDeltaMovement().lengthSqr());
            // NOTA (1.21.1): func_70060_a (moveRelative) fiel — matematica 1.7 com yaw (campos de input removidos do vanilla)
            float friction = Math.min(vel, 2.0F * speed) / 12.0F * speed;
            float f3 = (float)Math.sqrt(strafe * strafe + forward * forward);
            if (f3 >= 1.0E-4F) {
               if (f3 < 1.0F) {
                  f3 = 1.0F;
               }

               f3 = friction / f3;
               float s = strafe * f3;
               float fw = forward * f3;
               float f4 = Mth.sin(e.getYRot() * (float)Math.PI / 180.0F);
               float f5 = Mth.cos(e.getYRot() * (float)Math.PI / 180.0F);
               e.setDeltaMovement(e.getDeltaMovement().x + (double)(s * f5 - fw * f4) * 0.1, e.getDeltaMovement().y, e.getDeltaMovement().z + (double)(fw * f5 + s * f4) * 0.1);
            }

            e.move(MoverType.SELF, v);
            e.setDeltaMovement(e.getDeltaMovement().add(v));
            proxy.add(v);
         }

         Vec3 v1 = this.restrictMotion(posX, posY, posZ, x + proxy.x(), y + proxy.y(), z + proxy.z(), stiffness);
         if (v1 != null) {
            proxy.add(v1.subtract(v));
         }

         if (proxy.y() >= 0.0 || v.y >= 0.0 || v1 != null && v.y - v1.y >= 0.0) {
            e.fallDistance = 0.0F;
         }
      }
   }

   public Vec3 restrictMotion(double posX, double posY, double posZ, double x, double y, double z, double stiffness) {
      double dx = posX - x;
      double dy = posY - y;
      double dz = posZ - z;
      double d = dx * dx + dy * dy + dz * dz;
      Entity shooter = this.getShooter();
      double dist = Math.max(
         this.getLength() - Vars.WEB_RAPPEL_TIMER.get(shooter) * shooter.getBbHeight(), this.targetLength != -1.0F ? 0.0F : 1.0F
      );
      if (d > dist * dist) {
         Vec3 v = new Vec3(dx, dy, dz).normalize();
         return Vectors.multiply(v, (Math.sqrt(d) - dist) * stiffness);
      } else {
         return null;
      }
   }

   public void setDisconnected(boolean disconnected) {
      byte b = this.entityData.get(FLAGS);
      this.entityData.set(FLAGS, (byte)(disconnected ? b | 1 : b & -2));
   }

   public boolean isDisconnected() {
      return (this.entityData.get(FLAGS) & 1) == 1;
   }

   public void setCut(boolean cut) {
      byte b = this.entityData.get(FLAGS);
      this.entityData.set(FLAGS, (byte)(cut ? b | 2 : b & -3));
   }

   public boolean isCut() {
      return (this.entityData.get(FLAGS) & 2) == 2;
   }

   public void setLength(float length) {
      this.entityData.set(LENGTH, length);
   }

   public float getLength() {
      return this.entityData.get(LENGTH);
   }

   public boolean isDetached() {
      return this.isPullWeb && (this.inGround || this.hookedEntity != null) || this.isDisconnected();
   }

   @Override
   public void onUpdateInternal() {
      if (!this.velocityInitialized) {
         this.velocityInitialized = true;
         this.shootFrom(this.getShooter(), 1.0F);
         if (this.animation != null) {
            AnimationState state = Vars.PLAYER_ANIMATION.get(this.getShooter());
            state.removeIf(Animation.SWINGS);
            state.add(this.animation == Animation.SWING_LEFT ? Animation.SWING_SHOOT_LEFT : Animation.SWING_SHOOT_RIGHT, 15);
            state.add(this.animation, -1);
         }
      }

      if (!this.isDisconnected()) {
         if (!this.isPullWeb && !Modifier.WEB_SWINGING.test((LivingEntity)this.getShooter())) {
            this.setDisconnected(true);
         } else {
            // NOTA (1.21.1): loadedEntityList (1.7) ≈ ServerLevel.getEntities().getAll()
            if (this.level() instanceof ServerLevel serverLevel) {
               for (Entity e : serverLevel.getEntities().getAll()) {
                  if (e instanceof EntityWebRope rope) {
                     if (rope != this && rope.tickCount > this.tickCount && !rope.isDisconnected() && rope.getShooter() == this.getShooter()) {
                        rope.setDisconnected(true);
                     }
                  }
               }
            }

            this.prevShooterPos = Vectors.centerOf(this.getShooter());
         }
      }

      this.prevTension = this.tension;
      if ((this.inGround || this.hookedEntity != null) && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.5F, 1.0F);
      }

      if (this.hookedEntity != null) {
         if ((this.level().isClientSide() || this.hookedEntity.isAlive()) && SHHelper.canBeHeld(this.hookedEntity, true)) {
            Vec3 v = Vectors.centerOf(this.hookedEntity);
            SHReflection.setSize(this, 0.4F, 0.4F);
            if (this.hookedEntity != null && this.getShooter() != null) {
               double dx = this.getShooter().getX() - this.hookedEntity.getX();
               double dz = this.getShooter().getZ() - this.hookedEntity.getZ();
               v = new Vec3(0.0, 0.0, -(this.hookedEntity.getBbWidth() + this.getBbWidth()) / 4.0F);
               // NOTA (1.21.1): func_72442_b (rotateAroundY 1.7) ≈ Vec3.yRot moderno (convencao de sinal pode diferir)
               v = v.yRot(-((float)(Math.atan2(dz, dx) + (Math.PI / 2))));
               v = v.add(
                  this.hookedEntity.getX(),
                  this.hookedEntity.getBoundingBox().minY + (this.hookedEntity.getBbHeight() - this.getBbHeight()) / 2.0F,
                  this.hookedEntity.getZ()
               );
            }

            this.setPos(v.x, v.y, v.z);
            this.setDeltaMovement(0.0, 0.0, 0.0);
            if (!this.isPullWeb && !this.isDisconnected()) {
               this.updateHookedEntity(this.hookedEntity);
            }
         } else if (!this.level().isClientSide()) {
            this.hookWithNotify(null);
            this.setCut(true);
         }
      }

      if (this.getLength() < 0.0F && (this.isPullWeb || this.hookedEntity == null) && (this.inGround || this.hookedEntity != null)) {
         Entity shooter = this.getShooter();
         float length = (float)Math.sqrt(this.distanceToSqr(
            shooter.getX(), shooter.getBoundingBox().minY + shooter.getBbHeight(), shooter.getZ()
         ));
         this.setLength(length);
      }

      if (this.rappelDirection != 0) {
         if (Vars.WEB_RAPPEL_TIMER.get(this.getShooter()) < 1.0F) {
            this.rappelDirection = 0;
         }

         if (this.targetLength == -1.0F) {
            this.targetLength = this.getLength();
         }

         float f = Math.max(this.targetLength - 0.1F * this.rappelDirection, 0.5F);
         if (this.targetLength != f) {
            this.targetLength = f;
         } else {
            this.rappelDirection = 0;
         }
      }

      if (this.targetLength != -1.0F && !this.level().isClientSide()) {
         this.setLength(this.targetLength + (this.targetLength - this.getLength()) / 10.0F);
         if (this.getShooter().onGround()) {
            this.setDisconnected(true);
         }
      }

      if (this.isDetached()) {
         if (this.ticksDetached == 0) {
            Entity shooter = this.getShooter();
            this.endX = shooter.getX();
            this.endY = shooter.getY();
            this.endZ = shooter.getZ();
            if (!this.isPullWeb || !this.inGround && this.hookedEntity == null) {
               Vec3 sm = shooter.getDeltaMovement();
               this.endMotX = sm.x;
               this.endMotY = sm.y;
               this.endMotZ = sm.z;
            }
         }

         this.prevEndX = this.endX;
         this.prevEndY = this.endY;
         this.prevEndZ = this.endZ;
         if (!this.inGround && this.isDisconnected()) {
            if (this.motionProxy == null || this.motionProxy instanceof EntityWebRope.EntityMotionProxy) {
               this.motionProxy = new EntityWebRope.RopeMotionProxy();
            }

            this.applyMotion(this, this.getX(), this.getY(), this.getZ(), this.endX, this.endY, this.endZ, 0.0F, 0.0F, this.motionProxy);
         }

         Vec3 vec3 = new Vec3(this.endX, this.endY, this.endZ);
         Vec3 vec31 = new Vec3(this.endX + this.endMotX, this.endY + this.endMotY, this.endZ + this.endMotZ);
         BlockHitResult mop = this
            .level()
            .clip(new ClipContext(vec3, vec31, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
         if (mop.getType() == HitResult.Type.BLOCK && !this.level().getBlockState(mop.getBlockPos()).getCollisionShape(this.level(), mop.getBlockPos()).isEmpty()) {
            this.endMotX *= -0.3;
            this.endMotY *= -0.3;
            this.endMotZ *= -0.3;
         }

         double d = 0.7;
         if (this.inGround) {
            this.endMotX *= d;
            this.endMotY *= d;
            this.endMotZ *= d;
            this.endMotY -= 0.02;
         }

         Vec3 dm = this.getDeltaMovement();
         this.setDeltaMovement(dm.x * d, dm.y * d - 0.01, dm.z * d);
         this.endX = this.endX + this.endMotX;
         this.endY = this.endY + this.endMotY;
         this.endZ = this.endZ + this.endMotZ;
         if (++this.ticksDetached > 60) {
            this.discard();
         }
      } else if (this.isPullWeb && !this.level().isClientSide()) {
         double d = this.distanceToSqr(this.getShooter());
         if (d > this.pullRange * this.pullRange) {
            this.setDisconnected(true);
         }
      }

      Entity shooter = this.getShooter();
      float length = (float)(
         this.isDetached()
            ? Math.sqrt(this.distanceToSqr(this.endX, this.endY, this.endZ))
            : Math.sqrt(this.distanceToSqr(
               shooter.getX(),
               shooter.getBoundingBox().minY + (!this.isPullWeb && this.hookedEntity == null ? shooter.getBbHeight() : shooter.getBbHeight() / 2.0F),
               shooter.getZ()
            ))
      );
      this.tension = this.tension - (this.tension - (this.inGround ? Math.min((length + 1.0F) / this.getLength(), 1.0F) : 1.0F)) / 4.0F;
   }

   // fiel: setDead original limpava o WEB_ROPE_ID — 1.21.1: discard() e final, hook em remove(RemovalReason)
   @Override
   public void remove(Entity.RemovalReason reason) {
      super.remove(reason);
      if (this.getShooter() != null && this.getId() == Vars.WEB_ROPE_ID.get(this.getShooter())) {
         Vars.WEB_ROPE_ID.set(this.getShooter(), -1);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.animation != null) {
         compound.put("Animation", SaveHelper.writeToNBT(this.animation));
      }

      compound.putFloat("Length", this.getLength());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      Object tag = compound.get("Animation");
      this.animation = tag != null ? SaveHelper.readFromNBT((net.minecraft.nbt.Tag)tag, Animation.class) : null;
      this.setLength(compound.getFloat("Length"));
      this.velocityInitialized = true;
   }

   @Override
   protected void onHitBlock(BlockHitResult hit) {
      if (this.isPullWeb && this.isDisconnected()) {
         Vec3 dm = this.getDeltaMovement();
         this.endMotX = dm.x;
         this.endMotY = dm.y;
         this.endMotZ = dm.z;
      }

      super.onHitBlock(hit);
      net.minecraft.core.Direction dir = hit.getDirection();
      BlockPos pos = hit.getBlockPos();
      this.blockSide = dir.get3DDataValue();
      AABB shape = this.level().getBlockState(pos).getShape(this.level(), pos).bounds();
      // NOTA (1.21.1): setX/setY/setZ do 1.7 ≈ setPos moderno (mantidas as demais coordenadas)
      if (dir.getAxis() == net.minecraft.core.Direction.Axis.X) {
         this.setPos(pos.getX() + (dir.getStepX() > 0 ? shape.maxX : shape.minX) + dir.getStepX() * this.getBbWidth() / 2.0F, this.getY(), this.getZ());
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, this.getDeltaMovement().z);
      }

      if (dir.getAxis() == net.minecraft.core.Direction.Axis.Y) {
         this.setPos(this.getX(), pos.getY() + (dir.getStepY() > 0 ? shape.maxY + 0.03125 : shape.minY - this.getBbHeight()), this.getZ());
         this.setDeltaMovement(this.getDeltaMovement().x, 0.0, this.getDeltaMovement().z);
      }

      if (dir.getAxis() == net.minecraft.core.Direction.Axis.Z) {
         this.setPos(this.getX(), this.getY(), pos.getZ() + (dir.getStepZ() > 0 ? shape.maxZ : shape.minZ) + dir.getStepZ() * this.getBbWidth() / 2.0F);
         this.setDeltaMovement(this.getDeltaMovement().x, this.getDeltaMovement().y, 0.0);
      }
   }

   @Override
   protected void onHitEntity(EntityHitResult hit) {
      if (!this.level().isClientSide()
         && this.hookedEntity == null
         && hit.getEntity() != null
         && hit.getEntity() != this.getShooter()
         && !(hit.getEntity() instanceof EntityWebRope)
         && SHHelper.canBeHeld(hit.getEntity(), true)) {
         this.hookWithNotify(hit.getEntity());
      }
   }

   private static class EntityMotionProxy implements EntityWebRope.MotionProxy {
      public final Entity entity;

      public EntityMotionProxy(Entity entity) {
         this.entity = entity;
      }

      @Override
      public double x() {
         return this.entity.getDeltaMovement().x;
      }

      @Override
      public double y() {
         return this.entity.getDeltaMovement().y;
      }

      @Override
      public double z() {
         return this.entity.getDeltaMovement().z;
      }

      @Override
      public void x(double x) {
         Vec3 dm = this.entity.getDeltaMovement();
         this.entity.setDeltaMovement(x, dm.y, dm.z);
      }

      @Override
      public void y(double y) {
         Vec3 dm = this.entity.getDeltaMovement();
         this.entity.setDeltaMovement(dm.x, y, dm.z);
      }

      @Override
      public void z(double z) {
         Vec3 dm = this.entity.getDeltaMovement();
         this.entity.setDeltaMovement(dm.x, dm.y, z);
      }
   }

   private interface MotionProxy {
      double x();

      double y();

      double z();

      void x(double var1);

      void y(double var1);

      void z(double var1);

      default void add(double x, double y, double z) {
         this.x(this.x() + x);
         this.y(this.y() + y);
         this.z(this.z() + z);
      }

      default void add(Vec3 v) {
         this.add(v.x, v.y, v.z);
      }
   }

   private class RopeMotionProxy implements EntityWebRope.MotionProxy {
      private RopeMotionProxy() {
      }

      @Override
      public double x() {
         return EntityWebRope.this.endMotX;
      }

      @Override
      public double y() {
         return EntityWebRope.this.endMotY;
      }

      @Override
      public double z() {
         return EntityWebRope.this.endMotZ;
      }

      @Override
      public void x(double x) {
         EntityWebRope.this.endMotX = x;
      }

      @Override
      public void y(double y) {
         EntityWebRope.this.endMotY = y;
      }

      @Override
      public void z(double z) {
         EntityWebRope.this.endMotZ = z;
      }
   }
}
