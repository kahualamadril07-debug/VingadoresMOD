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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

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

   public EntityWebRope(World world) {
      super(world);
   }

   public EntityWebRope(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityWebRope(World world, EntityLivingBase shooter, Animation anim, boolean pull, float range) {
      super(world, shooter);
      this.animation = anim;
      this.isPullWeb = pull;
      this.pullRange = range;
   }

   public EntityWebRope(World world, EntityLivingBase shooter, Animation anim) {
      this(world, shooter, anim, false, 0.0F);
   }

   public boolean rappel(int direction) {
      if (this.getLength() != -1.0F) {
         if (direction > 0 && this.targetLength != -1.0F && this.targetLength <= 0.5F) {
            return false;
         }

         direction = MathHelper.func_76125_a(this.rappelDirection + direction, -1, 1);
         if (this.rappelDirection != direction) {
            this.rappelDirection = direction;
            return true;
         }
      }

      return false;
   }

   public double getShooterVelocity() {
      return this.prevShooterPos != null ? this.prevShooterPos.func_72438_d(Vectors.centerOf(this.getShooter())) : 0.0;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_145770_h(double x, double y, double z) {
      return this.getShooter() == null || this.getShooter().func_145770_h(x, y, z);
   }

   @Override
   protected void shootFrom(Entity shooter, float velocity) {
      if (this.velocityInitialized) {
         this.func_70101_b(this.shootYaw, this.shootPitch);
         this.field_70159_w = -MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI)
            * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
         this.field_70179_y = MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI)
            * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
         this.field_70181_x = -MathHelper.func_76126_a(this.field_70125_A / 180.0F * (float) Math.PI);
         this.func_70186_c(
            this.field_70159_w,
            this.field_70181_x,
            this.field_70179_y,
            velocity * this.getVelocityFactor(),
            this.getStrayFactor() * (this.horizontal ? 0.5F : 1.0F)
         );
      } else if (!shooter.field_70170_p.field_72995_K) {
         this.func_70012_b(
            shooter.field_70165_t,
            shooter.field_70163_u + shooter.func_70047_e(),
            shooter.field_70161_v,
            this.shootYaw = shooter.field_70177_z,
            this.shootPitch = shooter.field_70125_A
         );
         this.field_70165_t = this.field_70165_t - MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F;
         this.field_70163_u -= 0.1;
         this.field_70161_v = this.field_70161_v - MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F;
         this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         this.field_70129_M = 0.0F;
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

   public boolean func_70075_an() {
      return true;
   }

   public boolean func_70067_L() {
      return this.hookedEntity != null;
   }

   public boolean func_70097_a(DamageSource source, float amount) {
      if (source.func_76346_g() != null && this.getShooter() != null && source.func_76346_g() != this.getShooter() && this.func_70067_L()) {
         this.hookWithNotify(null);
         this.setCut(true);
         if (!this.field_70170_p.field_72995_K) {
            this.func_85030_a(SHSounds.ENTITY_WEBROPE_CUT.toString(), 1.0F, 1.0F);
         }
      }

      return false;
   }

   public void updateHookedEntity(Entity e) {
      Entity shooter = this.getShooter();
      if (shooter != null) {
         if (this.field_70173_aa > 10 && shooter instanceof EntityLivingBase && ((EntityLivingBase)shooter).field_70733_aJ > 0.0F) {
            double d0 = shooter.field_70165_t - this.field_70165_t;
            double d1 = shooter.field_70163_u - this.field_70163_u;
            double d2 = shooter.field_70161_v - this.field_70161_v;
            double d3 = MathHelper.func_76133_a(d0 * d0 + d1 * d1 + d2 * d2);
            this.hookedEntity.field_70159_w += d0 / d3 * 2.0;
            this.hookedEntity.field_70181_x += d1 / d3 * 1.5;
            this.hookedEntity.field_70179_y += d2 / d3 * 2.0;
            this.setDisconnected(true);
         } else {
            double posX = shooter.field_70165_t;
            double posY = shooter.field_70121_D.field_72338_b + shooter.field_70131_O / 2.0F;
            double posZ = shooter.field_70161_v;
            double x = e.field_70165_t;
            double y = e.field_70163_u + e.field_70131_O / 2.0F;
            double z = e.field_70161_v;
            if (this.getLength() < 0.0F) {
               this.setLength((float)this.func_70011_f(posX, posY, posZ));
            }

            double stiffness = 0.2;
            float speed = 1.0F;
            Vec3 v = this.restrictMotion(posX, posY, posZ, x, y, z, stiffness);
            if (v != null) {
               e.func_70091_d(v.field_72450_a, v.field_72448_b, v.field_72449_c);
               e.field_70159_w = e.field_70159_w + v.field_72450_a;
               e.field_70181_x = e.field_70181_x + v.field_72448_b;
               e.field_70179_y = e.field_70179_y + v.field_72449_c;
               e.field_70143_R = 0.0F;
            }
         }
      }
   }

   @Override
   public void updateAll(EntityPlayer player, HeroIteration iter, ItemStack heldItem) {
      if (!this.isDisconnected()) {
         if (!this.field_70170_p.field_72995_K && !this.isPullWeb && player == this.getShooter() && !Modifier.WEB_SWINGING.test(player, iter)) {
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
                  Vec3 v = src.func_72444_a(Vectors.centerOf(this.hookedEntity)).func_72432_b();
                  double d = 1.0;
                  double d1 = 0.5;
                  v = Vectors.multiply(v, d1);
                  player.field_70159_w = player.field_70159_w * d + v.field_72450_a;
                  player.field_70181_x = player.field_70181_x * d + v.field_72448_b;
                  player.field_70179_y = player.field_70179_y * d + v.field_72449_c;
                  player.field_70143_R = 0.0F;
                  if (!this.field_70170_p.field_72995_K) {
                     double w = 0.0;
                     List<Entity> list = this.field_70170_p.func_72839_b(player, player.field_70121_D.func_72314_b(w, w, w));
                     Entity target = null;

                     for (Entity t : list) {
                        if (t.func_70067_L() && t.field_70121_D != null && t.field_70121_D.func_72326_a(player.field_70121_D)) {
                           target = t;
                           break;
                        }
                     }

                     if (target == null) {
                        MovingObjectPosition mop = Raytrace.rayTrace(
                           player, src, Vec3.func_72443_a(this.field_70159_w, this.field_70181_x, this.field_70179_y), 0.3F, 0
                        );
                        if (mop != null && mop.field_72308_g != null && mop.field_72308_g instanceof EntityPlayer) {
                           EntityPlayer p = (EntityPlayer)mop.field_72308_g;
                           if (p.field_71075_bZ.field_75102_a || !player.func_96122_a(p)) {
                              mop = null;
                           }
                        }

                        if (mop != null) {
                           target = mop.field_72308_g;
                        }
                     }

                     if (target != null) {
                        double vel = Math.sqrt(
                           player.field_70159_w * player.field_70159_w
                              + player.field_70181_x * player.field_70181_x
                              + player.field_70179_y * player.field_70179_y
                        );
                        float damage = (float)vel * 3.0F - 1.0F;
                        if (damage > 0.0F) {
                           damage += 3.0F;
                           if (iter != null) {
                              damage = ArmorAttribute.IMPACT_DAMAGE.get(player, iter.hero, damage);
                           }

                           double knockback = 0.75;
                           if (target != player && target.func_70097_a(ModDamageSources.COLLISION.apply(player), damage)) {
                              target.field_70159_w = target.field_70159_w + player.field_70159_w * knockback;
                              target.field_70181_x = target.field_70181_x + (player.field_70181_x * knockback + 0.1);
                              target.field_70179_y = target.field_70179_y + player.field_70179_y * knockback;
                              target.field_70160_al = true;
                              player.field_70159_w = player.field_70159_w - player.field_70159_w * knockback / 2.0;
                              player.field_70181_x = player.field_70181_x - player.field_70181_x * knockback / 2.0;
                              player.field_70179_y = player.field_70179_y - player.field_70179_y * knockback / 2.0;
                              player.field_70172_ad = player.field_70771_an;
                              player.field_70143_R = 0.0F;
                              player.field_70160_al = true;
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
               } else if (this.field_70254_i && ++this.pullTicks <= 5) {
                  Entity e = player;
                  Vec3 v = Vec3.func_72443_a(this.field_70165_t - e.field_70165_t, this.field_70163_u - e.field_70163_u, this.field_70161_v - e.field_70161_v)
                     .func_72432_b();
                  double d = 1.0;
                  double d1 = 0.4;
                  if (this.hookedEntity != null) {
                     e = this.hookedEntity;
                     d1 *= -0.7;
                  }

                  v = Vectors.multiply(v, d1);
                  e.field_70159_w = e.field_70159_w * d + v.field_72450_a;
                  e.field_70181_x = e.field_70181_x * d + v.field_72448_b + 0.15;
                  e.field_70179_y = e.field_70179_y * d + v.field_72449_c;
                  e.field_70143_R = 0.0F;
               }
            } else if (player.field_70733_aJ > 0.0F && this.field_70173_aa > 10) {
               if (this.field_70254_i) {
                  Vec3 v = Vec3.func_72443_a(
                     player.field_70159_w,
                     player.field_70181_x + MathHelper.func_151237_a((this.field_70163_u - player.field_70163_u) * 0.1, -1.0, 1.0),
                     player.field_70179_y
                  );
                  double d = 0.9;
                  player.field_70159_w = player.field_70159_w * d + v.field_72450_a;
                  player.field_70181_x = player.field_70181_x * d + v.field_72448_b;
                  player.field_70179_y = player.field_70179_y * d + v.field_72449_c;
                  if (!player.field_70122_E && this.prevShooterPos.func_72436_e(Vectors.centerOf(player)) > 2.0) {
                     Animation anim = Animation.SWING_TRICK;
                     if (this.animation != Animation.SWING_DEFAULT && this.field_70146_Z.nextDouble() > 0.3) {
                        anim = this.animation == Animation.SWING_RIGHT ? Animation.SWING_TRICK_RIGHT : Animation.SWING_TRICK_LEFT;
                     }

                     float f = MathHelper.func_76133_a(
                        this.prevShooterPos.func_72445_d(player.field_70165_t, this.prevShooterPos.field_72448_b, player.field_70161_v)
                     );
                     Vars.PLAYER_ANIMATION.get(player).add(anim, (int)(30.0F - Math.min(f + 0.5F, 3.0F) * 4.0F), new AnimationEntry(Animation.SWING_DIVE, 5));
                     SHHelper.dispatchSound(player, SoundTrigger.RELEASE, Modifier.WEB_SWINGING);
                  }

                  if (!this.field_70170_p.field_72995_K) {
                     int x = MathHelper.func_76128_c(this.field_70165_t);
                     int y = MathHelper.func_76128_c(this.field_70163_u);
                     int z = MathHelper.func_76128_c(this.field_70161_v);
                     Block block = this.field_70170_p.func_147439_a(x, y, z);
                     if (block == Blocks.field_150442_at) {
                        block.func_149719_a(this.field_70170_p, x, y, z);
                        AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(
                           x + block.func_149704_x(),
                           y + block.func_149665_z(),
                           z + block.func_149706_B(),
                           x + block.func_149753_y(),
                           y + block.func_149669_A(),
                           z + block.func_149693_C()
                        );
                        if (aabb.func_72326_a(this.field_70121_D)) {
                           block.func_149727_a(this.field_70170_p, x, y, z, player, 0, 0.0F, 0.0F, 0.0F);
                        }
                     }
                  }
               }

               this.setDisconnected(true);
            } else if (this.field_70254_i) {
               if (this.motionProxy == null) {
                  this.motionProxy = new EntityWebRope.EntityMotionProxy(player);
               }

               if (this.tension >= 1.0F) {
                  player.field_70143_R = 0.0F;
               }

               this.applyMotion(
                  player,
                  this.field_70165_t,
                  this.field_70163_u,
                  this.field_70161_v,
                  player.field_70165_t,
                  player.field_70121_D.field_72337_e,
                  player.field_70161_v,
                  player.field_70702_br,
                  player.field_70701_bs,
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
            this.endX = this.endX + v.field_72450_a;
            this.endY = this.endY + v.field_72448_b;
            this.endZ = this.endZ + v.field_72449_c;
         } else {
            float vel = MathHelper.func_76133_a(e.field_70159_w * e.field_70159_w + e.field_70181_x * e.field_70181_x + e.field_70179_y * e.field_70179_y);
            e.func_70060_a(strafe, forward, Math.min(vel, 2.0F * speed) / 12.0F * speed);
            e.func_70091_d(v.field_72450_a, v.field_72448_b, v.field_72449_c);
            proxy.add(v);
         }

         Vec3 v1 = this.restrictMotion(posX, posY, posZ, x + proxy.x(), y + proxy.y(), z + proxy.z(), stiffness);
         if (v1 != null) {
            proxy.add(v1.func_72444_a(v));
         }

         if (proxy.y() >= 0.0 || v.field_72448_b >= 0.0 || v1 != null && v.field_72448_b - v1.field_72448_b >= 0.0) {
            e.field_70143_R = 0.0F;
         }
      }
   }

   public Vec3 restrictMotion(double posX, double posY, double posZ, double x, double y, double z, double stiffness) {
      double dx = posX - x;
      double dy = posY - y;
      double dz = posZ - z;
      double d = dx * dx + dy * dy + dz * dz;
      double dist = Math.max(
         this.getLength() - Vars.WEB_RAPPEL_TIMER.get(this.getShooter()) * this.getShooter().field_70131_O, this.targetLength != -1.0F ? 0.0F : 1.0F
      );
      if (d > dist * dist) {
         Vec3 v = Vec3.func_72443_a(dx, dy, dz).func_72432_b();
         return Vectors.multiply(v, (Math.sqrt(d) - dist) * stiffness);
      } else {
         return null;
      }
   }

   @Override
   protected void func_70088_a() {
      this.field_70180_af.func_75682_a(18, (byte)0);
      this.field_70180_af.func_75682_a(19, -1.0F);
   }

   public void setDisconnected(boolean disconnected) {
      byte b = this.field_70180_af.func_75683_a(18);
      this.field_70180_af.func_75692_b(18, (byte)(disconnected ? b | 1 : b & -2));
   }

   public boolean isDisconnected() {
      return (this.field_70180_af.func_75683_a(18) & 1) == 1;
   }

   public void setCut(boolean cut) {
      byte b = this.field_70180_af.func_75683_a(18);
      this.field_70180_af.func_75692_b(18, (byte)(cut ? b | 2 : b & -3));
   }

   public boolean isCut() {
      return (this.field_70180_af.func_75683_a(18) & 2) == 2;
   }

   public void setLength(float length) {
      this.field_70180_af.func_75692_b(19, length);
   }

   public float getLength() {
      return this.field_70180_af.func_111145_d(19);
   }

   public boolean isDetached() {
      return this.isPullWeb && (this.field_70254_i || this.hookedEntity != null) || this.isDisconnected();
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
            for (Entity e : this.field_70170_p.field_72996_f) {
               if (e instanceof EntityWebRope) {
                  EntityWebRope rope = (EntityWebRope)e;
                  if (rope != this && rope.field_70173_aa > this.field_70173_aa && !rope.isDisconnected() && rope.getShooter() == this.getShooter()) {
                     rope.setDisconnected(true);
                  }
               }
            }

            this.prevShooterPos = Vectors.centerOf(this.getShooter());
         }
      }

      this.prevTension = this.tension;
      if ((this.field_70254_i || this.hookedEntity != null) && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.5F, 1.0F);
      }

      if (this.hookedEntity != null) {
         if ((this.field_70170_p.field_72995_K || this.field_70170_p.field_72996_f.contains(this.hookedEntity)) && SHHelper.canBeHeld(this.hookedEntity, true)) {
            Vec3 v = Vectors.centerOf(this.hookedEntity);
            this.func_70105_a(0.4F, 0.4F);
            if (this.hookedEntity != null && this.getShooter() != null) {
               double dx = this.getShooter().field_70165_t - this.hookedEntity.field_70165_t;
               double dz = this.getShooter().field_70161_v - this.hookedEntity.field_70161_v;
               v = Vec3.func_72443_a(0.0, 0.0, -(this.hookedEntity.field_70130_N + this.field_70130_N) / 4.0F);
               v.func_72442_b(-((float)(Math.atan2(dz, dx) + (Math.PI / 2))));
               v = v.func_72441_c(
                  this.hookedEntity.field_70165_t,
                  this.hookedEntity.field_70121_D.field_72338_b + (this.hookedEntity.field_70131_O - this.field_70131_O) / 2.0F,
                  this.hookedEntity.field_70161_v
               );
            }

            this.field_70165_t = v.field_72450_a;
            this.field_70163_u = v.field_72448_b;
            this.field_70161_v = v.field_72449_c;
            this.field_70159_w = this.field_70181_x = this.field_70179_y = 0.0;
            if (!this.isPullWeb && !this.isDisconnected()) {
               this.updateHookedEntity(this.hookedEntity);
            }
         } else if (!this.field_70170_p.field_72995_K) {
            this.hookWithNotify(null);
            this.setCut(true);
         }
      }

      if (this.getLength() < 0.0F && (this.isPullWeb || this.hookedEntity == null) && (this.field_70254_i || this.hookedEntity != null)) {
         float length = (float)this.func_70011_f(
            this.getShooter().field_70165_t, this.getShooter().field_70121_D.field_72338_b + this.getShooter().field_70131_O, this.getShooter().field_70161_v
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

      if (this.targetLength != -1.0F && !this.field_70170_p.field_72995_K) {
         this.setLength(this.targetLength + (this.targetLength - this.getLength()) / 10.0F);
         if (this.getShooter().field_70122_E) {
            this.setDisconnected(true);
         }
      }

      if (this.isDetached()) {
         if (this.ticksDetached == 0) {
            if (this.isPullWeb) {
            }

            this.endX = this.getShooter().field_70165_t;
            this.endY = this.getShooter().field_70163_u;
            this.endZ = this.getShooter().field_70161_v;
            if (!this.isPullWeb || !this.field_70254_i && this.hookedEntity == null) {
               this.endMotX = this.getShooter().field_70159_w;
               this.endMotY = this.getShooter().field_70181_x;
               this.endMotZ = this.getShooter().field_70179_y;
            }
         }

         this.prevEndX = this.endX;
         this.prevEndY = this.endY;
         this.prevEndZ = this.endZ;
         if (!this.field_70254_i && this.isDisconnected()) {
            if (this.motionProxy == null || this.motionProxy instanceof EntityWebRope.EntityMotionProxy) {
               this.motionProxy = new EntityWebRope.RopeMotionProxy();
            }

            this.applyMotion(this, this.field_70165_t, this.field_70163_u, this.field_70161_v, this.endX, this.endY, this.endZ, 0.0F, 0.0F, this.motionProxy);
         }

         Vec3 vec3 = Vec3.func_72443_a(this.endX, this.endY, this.endZ);
         Vec3 vec31 = Vec3.func_72443_a(this.endX + this.endMotX, this.endY + this.endMotY, this.endZ + this.endMotZ);
         MovingObjectPosition mop = this.field_70170_p.func_72933_a(Vectors.copy(vec3), Vectors.copy(vec31));
         if (mop != null
            && this.field_70170_p
                  .func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d)
                  .func_149668_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d)
               != null) {
            this.endMotX *= -0.3;
            this.endMotY *= -0.3;
            this.endMotZ *= -0.3;
         }

         double d = 0.7;
         if (this.field_70254_i) {
            this.endMotX *= d;
            this.endMotY *= d;
            this.endMotZ *= d;
            this.endMotY -= 0.02;
         }

         this.field_70159_w *= d;
         this.field_70181_x *= d;
         this.field_70179_y *= d;
         this.field_70181_x -= 0.01;
         this.endX = this.endX + this.endMotX;
         this.endY = this.endY + this.endMotY;
         this.endZ = this.endZ + this.endMotZ;
         if (++this.ticksDetached > 60) {
            this.func_70106_y();
         }
      } else if (this.isPullWeb && !this.field_70170_p.field_72995_K) {
         double d = this.func_70068_e(this.getShooter());
         if (d > this.pullRange * this.pullRange) {
            this.setDisconnected(true);
         }
      }

      float length = (float)(
         this.isDetached()
            ? this.func_70011_f(this.endX, this.endY, this.endZ)
            : this.func_70011_f(
               this.getShooter().field_70165_t,
               this.getShooter().field_70121_D.field_72338_b
                  + (!this.isPullWeb && this.hookedEntity == null ? this.getShooter().field_70131_O : this.getShooter().field_70131_O / 2.0F),
               this.getShooter().field_70161_v
            )
      );
      this.tension = this.tension - (this.tension - (this.field_70254_i ? Math.min((length + 1.0F) / this.getLength(), 1.0F) : 1.0F)) / 4.0F;
   }

   public void func_70106_y() {
      super.func_70106_y();
      if (this.getShooter() != null && this.func_145782_y() == Vars.WEB_ROPE_ID.get(this.getShooter())) {
         Vars.WEB_ROPE_ID.set(this.getShooter(), -1);
      }
   }

   public boolean func_70039_c(NBTTagCompound compound) {
      return !this.isPullWeb && this.field_70254_i && !this.isDisconnected() && this.getShooter() != null && super.func_70039_c(compound);
   }

   @Override
   public void func_70014_b(NBTTagCompound compound) {
      super.func_70014_b(compound);
      compound.func_74782_a("Animation", SaveHelper.writeToNBT(this.animation));
      compound.func_74776_a("Length", this.getLength());
   }

   @Override
   public void func_70037_a(NBTTagCompound compound) {
      super.func_70037_a(compound);
      this.animation = SaveHelper.readFromNBT(compound.func_74781_a("Animation"), Animation.class);
      this.setLength(compound.func_74760_g("Length"));
      this.velocityInitialized = true;
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      if (this.isPullWeb && this.isDisconnected()) {
         this.endMotX = this.field_70159_w;
         this.endMotY = this.field_70181_x;
         this.endMotZ = this.field_70179_y;
      }

      super.onImpactBlock(mop);
      ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
      Block block = this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
      this.blockSide = mop.field_72310_e;
      if (dir.offsetX != 0) {
         this.field_70165_t = mop.field_72311_b + (dir.offsetX > 0 ? block.func_149753_y() : block.func_149704_x()) + dir.offsetX * this.field_70130_N / 2.0F;
         this.field_70159_w = 0.0;
      }

      if (dir.offsetY != 0) {
         this.field_70163_u = mop.field_72312_c + (dir.offsetY > 0 ? block.func_149669_A() + 0.03125 : block.func_149665_z() - this.field_70131_O);
         this.field_70181_x = 0.0;
      }

      if (dir.offsetZ != 0) {
         this.field_70161_v = mop.field_72309_d + (dir.offsetZ > 0 ? block.func_149693_C() : block.func_149706_B()) + dir.offsetZ * this.field_70130_N / 2.0F;
         this.field_70179_y = 0.0;
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (!this.field_70170_p.field_72995_K
         && this.hookedEntity == null
         && mop.field_72308_g != null
         && mop.field_72308_g != this.getShooter()
         && !(mop.field_72308_g instanceof EntityWebRope)
         && SHHelper.canBeHeld(mop.field_72308_g, true)) {
         this.hookWithNotify(mop.field_72308_g);
      }
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.animation = SaveHelper.fromBytes(buf, Animation.class);
      this.isPullWeb = buf.readBoolean();
      if (buf.readBoolean()) {
         this.field_70254_i = true;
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
      if (this.field_70254_i) {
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
         return this.entity.field_70159_w;
      }

      @Override
      public double y() {
         return this.entity.field_70181_x;
      }

      @Override
      public double z() {
         return this.entity.field_70179_y;
      }

      @Override
      public void x(double x) {
         this.entity.field_70159_w = x;
      }

      @Override
      public void y(double y) {
         this.entity.field_70181_x = y;
      }

      @Override
      public void z(double z) {
         this.entity.field_70179_y = z;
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
         this.add(v.field_72450_a, v.field_72448_b, v.field_72449_c);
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
