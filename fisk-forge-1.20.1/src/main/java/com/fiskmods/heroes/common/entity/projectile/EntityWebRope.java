package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SaveHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityWebRope extends AbstractEntityGrapplingHook implements IButtonActivator {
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

   public EntityWebRope(Level world) {
      super(world);
   }

   public EntityWebRope(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityWebRope(Level world, LivingEntity shooter, Animation anim, boolean pull, float range) {
      super(world, shooter);
      this.animation = anim;
      this.isPullWeb = pull;
      this.pullRange = range;
   }

   public EntityWebRope(Level world, LivingEntity shooter, Animation anim) {
      this(world, shooter, anim, false, 0.0F);
   }

   public boolean rappel(int direction) {
      if (this.getLength() != -1.0F) {
         if (direction > 0 && this.targetLength != -1.0F && this.targetLength <= 0.5F) {
            return false;
         }

         direction = Mth.clamp_int(this.rappelDirection + direction, -1, 1);
         if (this.rappelDirection != direction) {
            this.rappelDirection = direction;
            return true;
         }
      }

      return false;
   }

   public double getShooterVelocity() {
      return this.prevShooterPos != null ? this.prevShooterPos.distanceTo(Vectors.centerOf(this.getShooter())) : 0.0;
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRender3d(double x, double y, double z) {
      return this.getShooter() == null || this.getShooter().isInRangeToRender3d(x, y, z);
   }

   @Override
   protected void shootFrom(Entity shooter, float velocity) {
      if (this.velocityInitialized) {
         this.setRotation(this.shootYaw, this.shootPitch);
         this.motionX = -Mth.sin(this.rotationYaw / 180.0F * (float) Math.PI)
            * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI);
         this.motionZ = Mth.cos(this.rotationYaw / 180.0F * (float) Math.PI)
            * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI);
         this.motionY = -Mth.sin(this.rotationPitch / 180.0F * (float) Math.PI);
         this.setThrowableHeading(
            this.motionX,
            this.motionY,
            this.motionZ,
            velocity * this.getVelocityFactor(),
            this.getStrayFactor() * (this.horizontal ? 0.5F : 1.0F)
         );
      } else if (!shooter.worldObj.isRemote) {
         this.setLocationAndAngles(
            shooter.posX,
            shooter.posY + shooter.getEyeHeight(),
            shooter.posZ,
            this.shootYaw = shooter.rotationYaw,
            this.shootPitch = shooter.rotationPitch
         );
         this.posX = this.posX - Mth.cos(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
         this.posY -= 0.1;
         this.posZ = this.posZ - Mth.sin(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
         this.setPosition(this.posX, this.posY, this.posZ);
         this.yOffset = 0.0F;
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

   public boolean canAttackWithItem() {
      return true;
   }

   public boolean canBeCollidedWith() {
      return this.hookedEntity != null;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (source.getEntity() != null && this.getShooter() != null && source.getEntity() != this.getShooter() && this.canBeCollidedWith()) {
         this.hookWithNotify(null);
         this.setCut(true);
         if (!this.worldObj.isRemote) {
            this.playSound(SHSounds.ENTITY_WEBROPE_CUT.toString(), 1.0F, 1.0F);
         }
      }

      return false;
   }

   public void updateHookedEntity(Entity e) {
      Entity shooter = this.getShooter();
      if (shooter != null) {
         if (this.ticksExisted > 10 && shooter instanceof LivingEntity && ((LivingEntity)shooter).swingProgress > 0.0F) {
            double d0 = shooter.posX - this.posX;
            double d1 = shooter.posY - this.posY;
            double d2 = shooter.posZ - this.posZ;
            double d3 = Mth.sqrt_double(d0 * d0 + d1 * d1 + d2 * d2);
            this.hookedEntity.motionX += d0 / d3 * 2.0;
            this.hookedEntity.motionY += d1 / d3 * 1.5;
            this.hookedEntity.motionZ += d2 / d3 * 2.0;
            this.setDisconnected(true);
         } else {
            double posX = shooter.posX;
            double posY = shooter.boundingBox.minY + shooter.height / 2.0F;
            double posZ = shooter.posZ;
            double x = e.posX;
            double y = e.posY + e.height / 2.0F;
            double z = e.posZ;
            if (this.getLength() < 0.0F) {
               this.setLength((float)this.getDistance(posX, posY, posZ));
            }

            double stiffness = 0.2;
            float speed = 1.0F;
            Vec3 v = this.restrictMotion(posX, posY, posZ, x, y, z, stiffness);
            if (v != null) {
               e.moveEntity(v.xCoord, v.yCoord, v.zCoord);
               e.motionX = e.motionX + v.xCoord;
               e.motionY = e.motionY + v.yCoord;
               e.motionZ = e.motionZ + v.zCoord;
               e.fallDistance = 0.0F;
            }
         }
      }
   }

   @Override
   public void updateAll(Player player, HeroIteration iter, ItemStack heldItem) {
      if (!this.isDisconnected()) {
         if (!this.worldObj.isRemote && !this.isPullWeb && player == this.getShooter() && !Modifier.WEB_SWINGING.test(player, iter)) {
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
                  Vec3 v = src.subtract(Vectors.centerOf(this.hookedEntity)).normalize();
                  double d = 1.0;
                  double d1 = 0.5;
                  v = Vectors.multiply(v, d1);
                  player.motionX = player.motionX * d + v.xCoord;
                  player.motionY = player.motionY * d + v.yCoord;
                  player.motionZ = player.motionZ * d + v.zCoord;
                  player.fallDistance = 0.0F;
                  if (!this.worldObj.isRemote) {
                     double w = 0.0;
                     List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(player, player.boundingBox.expand(w, w, w));
                     Entity target = null;

                     for (Entity t : list) {
                        if (t.canBeCollidedWith() && t.boundingBox != null && t.boundingBox.intersectsWith(player.boundingBox)) {
                           target = t;
                           break;
                        }
                     }

                     if (target == null) {
                        MovingObjectPosition mop = Raytrace.rayTrace(
                           player, src, Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ), 0.3F, 0
                        );
                        if (mop != null && mop.entityHit != null && mop.entityHit instanceof Player) {
                           Player p = (Player)mop.entityHit;
                           if (p.capabilities.disableDamage || !player.canAttackPlayer(p)) {
                              mop = null;
                           }
                        }

                        if (mop != null) {
                           target = mop.entityHit;
                        }
                     }

                     if (target != null) {
                        double vel = Math.sqrt(
                           player.motionX * player.motionX
                              + player.motionY * player.motionY
                              + player.motionZ * player.motionZ
                        );
                        float damage = (float)vel * 3.0F - 1.0F;
                        if (damage > 0.0F) {
                           damage += 3.0F;
                           if (iter != null) {
                              damage = ArmorAttribute.IMPACT_DAMAGE.get(player, iter.hero, damage);
                           }

                           double knockback = 0.75;
                           if (target != player && target.attackEntityFrom(ModDamageSources.COLLISION.apply(player), damage)) {
                              target.motionX = target.motionX + player.motionX * knockback;
                              target.motionY = target.motionY + (player.motionY * knockback + 0.1);
                              target.motionZ = target.motionZ + player.motionZ * knockback;
                              target.isAirBorne = true;
                              player.motionX = player.motionX - player.motionX * knockback / 2.0;
                              player.motionY = player.motionY - player.motionY * knockback / 2.0;
                              player.motionZ = player.motionZ - player.motionZ * knockback / 2.0;
                              player.hurtResistantTime = player.maxHurtResistantTime;
                              player.fallDistance = 0.0F;
                              player.isAirBorne = true;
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
                  Vec3 v = Vec3.createVectorHelper(this.posX - e.posX, this.posY - e.posY, this.posZ - e.posZ)
                     .normalize();
                  double d = 1.0;
                  double d1 = 0.4;
                  if (this.hookedEntity != null) {
                     e = this.hookedEntity;
                     d1 *= -0.7;
                  }

                  v = Vectors.multiply(v, d1);
                  e.motionX = e.motionX * d + v.xCoord;
                  e.motionY = e.motionY * d + v.yCoord + 0.15;
                  e.motionZ = e.motionZ * d + v.zCoord;
                  e.fallDistance = 0.0F;
               }
            } else if (player.swingProgress > 0.0F && this.ticksExisted > 10) {
               if (this.inGround) {
                  Vec3 v = Vec3.createVectorHelper(
                     player.motionX,
                     player.motionY + Mth.clamp_double((this.posY - player.posY) * 0.1, -1.0, 1.0),
                     player.motionZ
                  );
                  double d = 0.9;
                  player.motionX = player.motionX * d + v.xCoord;
                  player.motionY = player.motionY * d + v.yCoord;
                  player.motionZ = player.motionZ * d + v.zCoord;
                  if (!player.onGround && this.prevShooterPos.squareDistanceTo(Vectors.centerOf(player)) > 2.0) {
                     Animation anim = Animation.SWING_TRICK;
                     if (this.animation != Animation.SWING_DEFAULT && this.rand.nextDouble() > 0.3) {
                        anim = this.animation == Animation.SWING_RIGHT ? Animation.SWING_TRICK_RIGHT : Animation.SWING_TRICK_LEFT;
                     }

                     float f = Mth.sqrt_double(
                        this.prevShooterPos.squareDistanceTo(player.posX, this.prevShooterPos.yCoord, player.posZ)
                     );
                     Vars.PLAYER_ANIMATION.get(player).add(anim, (int)(30.0F - Math.min(f + 0.5F, 3.0F) * 4.0F), new AnimationEntry(Animation.SWING_DIVE, 5));
                     SHHelper.dispatchSound(player, SoundTrigger.RELEASE, Modifier.WEB_SWINGING);
                  }

                  if (!this.worldObj.isRemote) {
                     int x = Mth.floor_double(this.posX);
                     int y = Mth.floor_double(this.posY);
                     int z = Mth.floor_double(this.posZ);
                     Block block = this.worldObj.getBlock(x, y, z);
                     if (block == Blocks.lever) {
                        block.setBlockBoundsBasedOnState(this.worldObj, x, y, z);
                        AABB aabb = AABB.getBoundingBox(
                           x + block.getBlockBoundsMinX(),
                           y + block.getBlockBoundsMinY(),
                           z + block.getBlockBoundsMinZ(),
                           x + block.getBlockBoundsMaxX(),
                           y + block.getBlockBoundsMaxY(),
                           z + block.getBlockBoundsMaxZ()
                        );
                        if (aabb.intersectsWith(this.boundingBox)) {
                           block.onBlockActivated(this.worldObj, x, y, z, player, 0, 0.0F, 0.0F, 0.0F);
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

               this.applyMotion(
                  player,
                  this.posX,
                  this.posY,
                  this.posZ,
                  player.posX,
                  player.boundingBox.maxY,
                  player.posZ,
                  player.moveStrafing,
                  player.moveForward,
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
            this.endX = this.endX + v.xCoord;
            this.endY = this.endY + v.yCoord;
            this.endZ = this.endZ + v.zCoord;
         } else {
            float vel = Mth.sqrt_double(e.motionX * e.motionX + e.motionY * e.motionY + e.motionZ * e.motionZ);
            e.moveFlying(strafe, forward, Math.min(vel, 2.0F * speed) / 12.0F * speed);
            e.moveEntity(v.xCoord, v.yCoord, v.zCoord);
            proxy.add(v);
         }

         Vec3 v1 = this.restrictMotion(posX, posY, posZ, x + proxy.x(), y + proxy.y(), z + proxy.z(), stiffness);
         if (v1 != null) {
            proxy.add(v1.subtract(v));
         }

         if (proxy.y() >= 0.0 || v.yCoord >= 0.0 || v1 != null && v.yCoord - v1.yCoord >= 0.0) {
            e.fallDistance = 0.0F;
         }
      }
   }

   public Vec3 restrictMotion(double posX, double posY, double posZ, double x, double y, double z, double stiffness) {
      double dx = posX - x;
      double dy = posY - y;
      double dz = posZ - z;
      double d = dx * dx + dy * dy + dz * dz;
      double dist = Math.max(
         this.getLength() - Vars.WEB_RAPPEL_TIMER.get(this.getShooter()) * this.getShooter().height, this.targetLength != -1.0F ? 0.0F : 1.0F
      );
      if (d > dist * dist) {
         Vec3 v = Vec3.createVectorHelper(dx, dy, dz).normalize();
         return Vectors.multiply(v, (Math.sqrt(d) - dist) * stiffness);
      } else {
         return null;
      }
   }

   @Override
   protected void entityInit() {
      this.dataWatcher.addObject(18, (byte)0);
      this.dataWatcher.addObject(19, -1.0F);
   }

   public void setDisconnected(boolean disconnected) {
      byte b = this.dataWatcher.getWatchableObjectByte(18);
      this.dataWatcher.updateObject(18, (byte)(disconnected ? b | 1 : b & -2));
   }

   public boolean isDisconnected() {
      return (this.dataWatcher.getWatchableObjectByte(18) & 1) == 1;
   }

   public void setCut(boolean cut) {
      byte b = this.dataWatcher.getWatchableObjectByte(18);
      this.dataWatcher.updateObject(18, (byte)(cut ? b | 2 : b & -3));
   }

   public boolean isCut() {
      return (this.dataWatcher.getWatchableObjectByte(18) & 2) == 2;
   }

   public void setLength(float length) {
      this.dataWatcher.updateObject(19, length);
   }

   public float getLength() {
      return this.dataWatcher.getWatchableObjectFloat(19);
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
         if (!this.isPullWeb && !Modifier.WEB_SWINGING.test(this.getShooter())) {
            this.setDisconnected(true);
         } else {
            for (Entity e : this.worldObj.loadedEntityList) {
               if (e instanceof EntityWebRope) {
                  EntityWebRope rope = (EntityWebRope)e;
                  if (rope != this && rope.ticksExisted > this.ticksExisted && !rope.isDisconnected() && rope.getShooter() == this.getShooter()) {
                     rope.setDisconnected(true);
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
         if ((this.worldObj.isRemote || this.worldObj.loadedEntityList.contains(this.hookedEntity)) && SHHelper.canBeHeld(this.hookedEntity, true)) {
            Vec3 v = Vectors.centerOf(this.hookedEntity);
            this.setSize(0.4F, 0.4F);
            if (this.hookedEntity != null && this.getShooter() != null) {
               double dx = this.getShooter().posX - this.hookedEntity.posX;
               double dz = this.getShooter().posZ - this.hookedEntity.posZ;
               v = Vec3.createVectorHelper(0.0, 0.0, -(this.hookedEntity.width + this.width) / 4.0F);
               v.rotateAroundY(-((float)(Math.atan2(dz, dx) + (Math.PI / 2))));
               v = v.addVector(
                  this.hookedEntity.posX,
                  this.hookedEntity.boundingBox.minY + (this.hookedEntity.height - this.height) / 2.0F,
                  this.hookedEntity.posZ
               );
            }

            this.posX = v.xCoord;
            this.posY = v.yCoord;
            this.posZ = v.zCoord;
            this.motionX = this.motionY = this.motionZ = 0.0;
            if (!this.isPullWeb && !this.isDisconnected()) {
               this.updateHookedEntity(this.hookedEntity);
            }
         } else if (!this.worldObj.isRemote) {
            this.hookWithNotify(null);
            this.setCut(true);
         }
      }

      if (this.getLength() < 0.0F && (this.isPullWeb || this.hookedEntity == null) && (this.inGround || this.hookedEntity != null)) {
         float length = (float)this.getDistance(
            this.getShooter().posX, this.getShooter().boundingBox.minY + this.getShooter().height, this.getShooter().posZ
         );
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

      if (this.targetLength != -1.0F && !this.worldObj.isRemote) {
         this.setLength(this.targetLength + (this.targetLength - this.getLength()) / 10.0F);
         if (this.getShooter().onGround) {
            this.setDisconnected(true);
         }
      }

      if (this.isDetached()) {
         if (this.ticksDetached == 0) {
            if (this.isPullWeb) {
            }

            this.endX = this.getShooter().posX;
            this.endY = this.getShooter().posY;
            this.endZ = this.getShooter().posZ;
            if (!this.isPullWeb || !this.inGround && this.hookedEntity == null) {
               this.endMotX = this.getShooter().motionX;
               this.endMotY = this.getShooter().motionY;
               this.endMotZ = this.getShooter().motionZ;
            }
         }

         this.prevEndX = this.endX;
         this.prevEndY = this.endY;
         this.prevEndZ = this.endZ;
         if (!this.inGround && this.isDisconnected()) {
            if (this.motionProxy == null || this.motionProxy instanceof EntityWebRope.EntityMotionProxy) {
               this.motionProxy = new EntityWebRope.RopeMotionProxy();
            }

            this.applyMotion(this, this.posX, this.posY, this.posZ, this.endX, this.endY, this.endZ, 0.0F, 0.0F, this.motionProxy);
         }

         Vec3 vec3 = Vec3.createVectorHelper(this.endX, this.endY, this.endZ);
         Vec3 vec31 = Vec3.createVectorHelper(this.endX + this.endMotX, this.endY + this.endMotY, this.endZ + this.endMotZ);
         MovingObjectPosition mop = this.worldObj.rayTraceBlocks(Vectors.copy(vec3), Vectors.copy(vec31));
         if (mop != null
            && this.worldObj
                  .getBlock(mop.blockX, mop.blockY, mop.blockZ)
                  .getCollisionBoundingBoxFromPool(this.worldObj, mop.blockX, mop.blockY, mop.blockZ)
               != null) {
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

         this.motionX *= d;
         this.motionY *= d;
         this.motionZ *= d;
         this.motionY -= 0.01;
         this.endX = this.endX + this.endMotX;
         this.endY = this.endY + this.endMotY;
         this.endZ = this.endZ + this.endMotZ;
         if (++this.ticksDetached > 60) {
            this.setDead();
         }
      } else if (this.isPullWeb && !this.worldObj.isRemote) {
         double d = this.getDistanceSqToEntity(this.getShooter());
         if (d > this.pullRange * this.pullRange) {
            this.setDisconnected(true);
         }
      }

      float length = (float)(
         this.isDetached()
            ? this.getDistance(this.endX, this.endY, this.endZ)
            : this.getDistance(
               this.getShooter().posX,
               this.getShooter().boundingBox.minY
                  + (!this.isPullWeb && this.hookedEntity == null ? this.getShooter().height : this.getShooter().height / 2.0F),
               this.getShooter().posZ
            )
      );
      this.tension = this.tension - (this.tension - (this.inGround ? Math.min((length + 1.0F) / this.getLength(), 1.0F) : 1.0F)) / 4.0F;
   }

   public void setDead() {
      super.setDead();
      if (this.getShooter() != null && this.getEntityId() == Vars.WEB_ROPE_ID.get(this.getShooter())) {
         Vars.WEB_ROPE_ID.set(this.getShooter(), -1);
      }
   }

   public boolean writeToNBTOptional(CompoundTag compound) {
      return !this.isPullWeb && this.inGround && !this.isDisconnected() && this.getShooter() != null && super.writeToNBTOptional(compound);
   }

   @Override
   public void writeEntityToNBT(CompoundTag compound) {
      super.writeEntityToNBT(compound);
      compound.setTag("Animation", SaveHelper.writeToNBT(this.animation));
      compound.setFloat("Length", this.getLength());
   }

   @Override
   public void readEntityFromNBT(CompoundTag compound) {
      super.readEntityFromNBT(compound);
      this.animation = SaveHelper.readFromNBT(compound.getTag("Animation"), Animation.class);
      this.setLength(compound.getFloat("Length"));
      this.velocityInitialized = true;
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      if (this.isPullWeb && this.isDisconnected()) {
         this.endMotX = this.motionX;
         this.endMotY = this.motionY;
         this.endMotZ = this.motionZ;
      }

      super.onImpactBlock(mop);
      ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
      Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
      this.blockSide = mop.sideHit;
      if (dir.offsetX != 0) {
         this.posX = mop.blockX + (dir.offsetX > 0 ? block.getBlockBoundsMaxX() : block.getBlockBoundsMinX()) + dir.offsetX * this.width / 2.0F;
         this.motionX = 0.0;
      }

      if (dir.offsetY != 0) {
         this.posY = mop.blockY + (dir.offsetY > 0 ? block.getBlockBoundsMaxY() + 0.03125 : block.getBlockBoundsMinY() - this.height);
         this.motionY = 0.0;
      }

      if (dir.offsetZ != 0) {
         this.posZ = mop.blockZ + (dir.offsetZ > 0 ? block.getBlockBoundsMaxZ() : block.getBlockBoundsMinZ()) + dir.offsetZ * this.width / 2.0F;
         this.motionZ = 0.0;
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (!this.worldObj.isRemote
         && this.hookedEntity == null
         && mop.entityHit != null
         && mop.entityHit != this.getShooter()
         && !(mop.entityHit instanceof EntityWebRope)
         && SHHelper.canBeHeld(mop.entityHit, true)) {
         this.hookWithNotify(mop.entityHit);
      }
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.animation = SaveHelper.fromBytes(buf, Animation.class);
      this.isPullWeb = buf.readBoolean();
      if (buf.readBoolean()) {
         this.inGround = true;
         this.velocityInitialized = true;
      } else {
         this.shootYaw = buf.readFloat();
         this.shootPitch = buf.readFloat();
      }
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      SaveHelper.toBytes(buf, this.animation);
      buf.writeBoolean(this.isPullWeb);
      if (this.inGround) {
         buf.writeBoolean(true);
      } else {
         buf.writeBoolean(false);
         buf.writeFloat(this.shootYaw);
         buf.writeFloat(this.shootPitch);
      }
   }

   private static class EntityMotionProxy implements EntityWebRope.MotionProxy {
      public final Entity entity;

      public EntityMotionProxy(Entity entity) {
         this.entity = entity;
      }

      @Override
      public double x() {
         return this.entity.motionX;
      }

      @Override
      public double y() {
         return this.entity.motionY;
      }

      @Override
      public double z() {
         return this.entity.motionZ;
      }

      @Override
      public void x(double x) {
         this.entity.motionX = x;
      }

      @Override
      public void y(double y) {
         this.entity.motionY = y;
      }

      @Override
      public void z(double z) {
         this.entity.motionZ = z;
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
         this.add(v.xCoord, v.yCoord, v.zCoord);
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
