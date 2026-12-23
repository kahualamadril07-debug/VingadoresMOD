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
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityTentacle extends Entity implements IEntityAdditionalSpawnData, MessageHookEntity.IHookingEntity, IPiercingProjectile {
   public static final int STATE = 3;
   public static final int STATE_CHARGE = 1;
   public static final int STATE_LUNGE = 2;
   public static final int TYPE = 12;
   public static final int TYPE_GRAB = 4;
   public static final int TYPE_STRIKE = 8;
   private DamageProfile damageProfileJab = DamageProfiles.TENTACLE_JAB;
   private DamageProfile damageProfileStrike = DamageProfiles.TENTACLE_STRIKE;
   private EntityLivingBase casterEntity;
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
   public Vec3 anchorDir = Vec3.func_72443_a(0.0, 0.0, 0.0);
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

   public EntityTentacle(World world) {
      super(world);
      this.field_70145_X = true;
      this.field_70178_ae = true;
      this.field_70156_m = false;
      this.func_70105_a(0.4F, 0.4F);
   }

   public EntityTentacle(
      World world,
      EntityLivingBase caster,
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
      Vec3 v = Vectors.getYawOffset(caster, offset.field_72450_a, offset.field_72448_b, offset.field_72449_c);
      this.func_70012_b(v.field_72450_a, v.field_72448_b, v.field_72449_c, 0.0F, 0.0F);
   }

   public EntityLivingBase getCaster() {
      if (this.casterEntity == null
         && this.casterName != null
         && this.casterName.length() > 0
         && (this.casterEntity = this.field_70170_p.func_72924_a(this.casterName)) != null
         && !this.field_70170_p.field_72995_K) {
         List<Integer> list = Vars.TENTACLES.get(this.casterEntity);
         if (list != null && list.size() != 4) {
            list = new ArrayList<>(list);
         } else {
            list = new ArrayList<>();
         }

         list.add(this.func_145782_y());
         Vars.TENTACLES.set(this.casterEntity, list);
         Vars.TENTACLES.sync((EntityPlayer)this.casterEntity);
         if (this.isLifting) {
            Vars.TENTACLE_LIFT.set(this.casterEntity, true).sync();
         }
      }

      return this.casterEntity;
   }

   @Override
   public boolean canPierceDurability(EntityLivingBase entity) {
      return (this.getJabbing() & 12) != 8;
   }

   @SideOnly(Side.CLIENT)
   public float func_70053_R() {
      return 0.0F;
   }

   public boolean func_70027_ad() {
      return false;
   }

   public boolean func_70067_L() {
      return this.getJabbing() > 0;
   }

   public boolean func_70097_a(DamageSource source, float amount) {
      if (source.func_76346_g() != null && this.getCaster() != null && source.func_76346_g() != this.getCaster() && this.func_70067_L()) {
         if (this.hookedEntity != null) {
            this.hookWithNotify(null);
         }

         this.setJabbing(0);
         return this.getCaster().func_70097_a(source, amount / 2.0F);
      } else {
         return false;
      }
   }

   @Override
   public void hook(Entity entity) {
      EntityLivingBase caster = this.getCaster();
      if (entity != null && caster != null) {
         ModifierTentacles.forEach(caster, Vars.TENTACLES.get(caster), t -> t != this && t.hookedEntity != entity, t -> t.hookedEntity = null);
         float scale = Vars.SCALE.get(caster);
         float range = this.reachRange * scale;
         Vars.GRAB_DISTANCE.set(caster, Math.max(caster.func_70032_d(entity) - 2.0F, 0.0F) / range);
         Vars.GRABBED_BY.set(entity, caster.func_145782_y());
         Vars.GRAB_ID.set(caster, entity.func_145782_y());
         this.setJabbing(4);
      } else {
         if (caster != null && !ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), t -> t != this && t.hookedEntity == this.hookedEntity)) {
            Vars.GRAB_ID.set(caster, -1);
         }

         this.setJabbing(0);
      }

      this.hookedEntity = entity;
      if (this.modifierEntry != null && this.field_70170_p.field_72995_K) {
         this.modifierEntry.dispatchSoundAtEntity(this, entity != null ? SoundTrigger.GRAB : SoundTrigger.RELEASE);
      }
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70142_S = this.field_70165_t;
      this.field_70167_r = this.field_70137_T = this.field_70163_u;
      this.field_70166_s = this.field_70136_U = this.field_70161_v;
      super.func_70071_h_();
      if ((this.getJabbing() & 3) == 2) {
         Vec3 src = Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         Vec3 dst = Vec3.func_72443_a(this.field_70165_t + this.field_70159_w, this.field_70163_u + this.field_70181_x, this.field_70161_v + this.field_70179_y);
         MovingObjectPosition mop = this.field_70170_p.func_147447_a(Vectors.copy(src), Vectors.copy(dst), false, false, false);
         if (mop != null) {
            dst = Vec3.func_72443_a(mop.field_72307_f.field_72450_a, mop.field_72307_f.field_72448_b, mop.field_72307_f.field_72449_c);
         }

         if (!this.field_70170_p.field_72995_K) {
            Entity entity = null;
            EntityLivingBase caster = this.getCaster();
            List<Entity> list = this.field_70170_p
               .func_72839_b(this, this.field_70121_D.func_72321_a(this.field_70159_w, this.field_70181_x, this.field_70179_y).func_72314_b(1.0, 1.0, 1.0));
            float f = this.isGrabbing() ? 0.6F : 0.3F;
            double d = 0.0;

            for (Entity entity1 : list) {
               if (entity1 != caster && this.canImpact(entity1)) {
                  AxisAlignedBB aabb = entity1.field_70121_D.func_72314_b(f, f, f);
                  MovingObjectPosition mop1 = aabb.func_72327_a(src, dst);
                  if (mop1 != null) {
                     double d1 = src.func_72438_d(mop1.field_72307_f);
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

      this.field_70165_t = this.field_70165_t + this.field_70159_w;
      this.field_70163_u = this.field_70163_u + this.field_70181_x;
      this.field_70161_v = this.field_70161_v + this.field_70179_y;
      float f1 = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
      this.field_70177_z = (float)(Math.atan2(this.field_70159_w, this.field_70179_y) * 180.0 / Math.PI);
      this.field_70125_A = (float)(Math.atan2(this.field_70181_x, f1) * 180.0 / Math.PI);

      while (this.field_70125_A - this.field_70127_C < -180.0F) {
         this.field_70127_C -= 360.0F;
      }

      while (this.field_70125_A - this.field_70127_C >= 180.0F) {
         this.field_70127_C += 360.0F;
      }

      while (this.field_70177_z - this.field_70126_B < -180.0F) {
         this.field_70126_B -= 360.0F;
      }

      while (this.field_70177_z - this.field_70126_B >= 180.0F) {
         this.field_70126_B += 360.0F;
      }

      this.field_70125_A = this.field_70127_C + (this.field_70125_A - this.field_70127_C) * 0.2F;
      this.field_70177_z = this.field_70126_B + (this.field_70177_z - this.field_70126_B) * 0.2F;
      float f2 = 0.99F;
      if (this.func_70090_H()) {
         for (int i = 0; i < 4; i++) {
            float f4 = 0.25F;
            this.field_70170_p
               .func_72869_a(
                  "bubble",
                  this.field_70165_t - this.field_70159_w * f4,
                  this.field_70163_u - this.field_70181_x * f4,
                  this.field_70161_v - this.field_70179_y * f4,
                  this.field_70159_w,
                  this.field_70181_x,
                  this.field_70179_y
               );
         }

         f2 = 0.8F;
      }

      this.field_70159_w *= f2;
      this.field_70181_x *= f2;
      this.field_70179_y *= f2;
      this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
   }

   public void func_70063_aa() {
   }

   public void func_70030_z() {
      super.func_70030_z();
      this.prevGrabTimer = this.grabTimer;
      this.prevStrikeTimer = this.strikeTimer;
      this.prevAnchorTimer = this.anchorTimer;
      EntityLivingBase caster = this.getCaster();
      if (caster != null) {
         if (!this.field_70170_p.field_72995_K && (this.field_71093_bK != caster.field_71093_bK || this.func_70068_e(caster) > 4096.0)) {
            Vars.TENTACLES.set(caster, null).sync();
            this.func_70106_y();
         }

         if (this.hookedEntity != null
            && (
               !this.hookedEntity.func_70089_S()
                  || !this.canImpact(this.hookedEntity)
                  || this.func_70068_e(this.hookedEntity) > (this.reachRange + 32.0F) * (this.reachRange + 32.0F)
            )) {
            this.hook(null);
         }

         if (this.anchorCooldown > 0 && --this.anchorCooldown == 0 && this.anchorSet) {
            if (this.field_70170_p.field_72995_K && this.modifierEntry != null) {
               this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.ANCHOR);
            }

            this.anchorSet = false;
         }

         Vec3 v = Vectors.getYawOffset(caster, this.idleOffset.field_72450_a, this.idleOffset.field_72448_b, this.idleOffset.field_72449_c);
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
         } else if ((jab & 3) == 1 && ++this.strikeCharge == this.maxStrikeCharge && this.field_70170_p.field_72995_K && this.modifierEntry != null) {
            this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.STRIKE_CHARGED);
         }

         if (jab == 0 && lift) {
            if (!this.field_70170_p.field_72995_K) {
               if (this.anchorPoint != null && this.field_70170_p.func_147437_c(this.anchorX, this.anchorY, this.anchorZ)) {
                  this.setAnchorPoint(null);
               }

               Vec3 src = Vectors.centerOf(caster);
               float f = this.climbTolerance * this.climbTolerance;
               float f1 = 6.0F;
               src.field_72450_a = src.field_72450_a + (caster.field_70165_t - this.casterPrevX) * f1;
               src.field_72448_b = src.field_72448_b + (caster.field_70163_u - this.casterPrevY) * f1 / 2.0;
               src.field_72449_c = src.field_72449_c + (caster.field_70161_v - this.casterPrevZ) * f1;
               if (this.anchorPoint == null
                  || this.isAnchored() && this.anchorPoint.func_72436_e(src) > f && this.anchorPoint.func_72436_e(Vectors.centerOf(caster)) > f) {
                  MovingObjectPosition mop = this.findAnchorPoint(src, this.climbRange);
                  if (mop != null && mop.field_72307_f != null) {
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
               v = Vec3.func_72443_a(0.0, 0.0, -(Math.min(this.hookedEntity.field_70130_N, this.hookedEntity.field_70131_O) + this.field_70130_N) / 2.0F);
               v.func_72440_a(-((float)Math.toRadians(caster.field_70125_A)));
               v.func_72442_b(-((float)Math.toRadians(caster.field_70177_z)));
               v = v.func_72441_c(
                  this.hookedEntity.field_70165_t,
                  this.hookedEntity.field_70121_D.field_72338_b + (this.hookedEntity.field_70131_O - this.field_70131_O) / 2.0F,
                  this.hookedEntity.field_70161_v
               );
            } else {
               if (this.isStriking()) {
                  v = Vectors.getOffsetCoords(caster, 0.5F * (this.idleOffset.field_72450_a > 0.0 ? 1 : -1), 0.0, 0.5);
               }

               if (!this.field_70170_p.field_72995_K) {
                  this.setAnchorPoint(null);
                  if ((jab & 3) == 2) {
                     double range = this.reachRange * Vars.SCALE.get(caster);
                     if (Vectors.centerOf(caster).func_72445_d(this.field_70165_t, this.field_70163_u, this.field_70161_v) > range * range) {
                        jab = this.setJabbing(0);
                     }
                  } else if (!this.isStriking() && v.func_72445_d(this.field_70165_t, this.field_70163_u, this.field_70161_v) < 1.0) {
                     jab = this.setJabbing(2 | jab & 12);
                  }
               }
            }
         }

         if ((jab & 3) != 2) {
            boolean charging = (jab & 3) == 1;
            float f = charging ? 0.2F : 0.2F;
            float f1 = 0.4F;
            this.field_70159_w *= f1;
            this.field_70181_x *= f1;
            this.field_70179_y *= f1;
            this.field_70159_w = this.field_70159_w + (v.field_72450_a - this.field_70165_t) * f;
            this.field_70181_x = this.field_70181_x + (v.field_72448_b - this.field_70163_u) * f;
            this.field_70179_y = this.field_70179_y + (v.field_72449_c - this.field_70161_v) * f;
         }

         if (this.anchorSide != -1) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.anchorSide);
            float f = 0.2F;
            this.anchorDir.field_72450_a = this.anchorDir.field_72450_a + (-dir.offsetX - this.anchorDir.field_72450_a) * f;
            this.anchorDir.field_72448_b = this.anchorDir.field_72448_b + (-dir.offsetY - this.anchorDir.field_72448_b) * f;
            this.anchorDir.field_72449_c = this.anchorDir.field_72449_c + (-dir.offsetZ - this.anchorDir.field_72449_c) * f;
         }

         if (this.strikeFinished) {
            this.setJabbing(10);
            this.strikeFinished = false;
         }

         this.grabTimer = MathHelper.func_76131_a(this.grabTimer, 0.0F, 1.0F);
         this.strikeTimer = MathHelper.func_76131_a(this.strikeTimer, 0.0F, 1.0F);
         this.anchorTimer = MathHelper.func_76131_a(this.anchorTimer, 0.0F, 1.0F);
         this.casterPrevX = caster.field_70165_t;
         this.casterPrevY = caster.field_70163_u;
         this.casterPrevZ = caster.field_70161_v;
      }
   }

   public boolean canImpact(Entity entity) {
      if (entity instanceof EntityTentacle) {
         return false;
      } else if (this.isGrabbing()) {
         return Vars.SCALE.get(entity) < 0.25F ? false : SHHelper.canBeHeld(entity, true);
      } else {
         return entity.func_70067_L();
      }
   }

   public void onImpact(MovingObjectPosition mop) {
      if (!this.field_70170_p.field_72995_K) {
         int type = this.getJabbing() & 12;
         if (mop.field_72313_a == MovingObjectType.BLOCK) {
            int x = mop.field_72311_b;
            int y = mop.field_72312_c;
            int z = mop.field_72309_d;
            Vec3 v = mop.field_72307_f.func_72441_c(-x, -y, -z);
            Block block = this.field_70170_p.func_147439_a(x, y, z);
            boolean flag = true;
            if (type != 4) {
               if (this.breakGlass && block.func_149688_o() == Material.field_151592_s && GriefRules.TENTACLEJAB.get()) {
                  this.field_70170_p.func_147480_a(x, y, z, true);
               }

               block.func_149746_a(this.field_70170_p, x, y, z, this, 4.0F);
            } else if (this.getCaster() instanceof EntityPlayerMP) {
               ((EntityPlayerMP)this.getCaster())
                  .field_71134_c
                  .func_73078_a(
                     (EntityPlayer)this.getCaster(),
                     this.field_70170_p,
                     null,
                     x,
                     y,
                     z,
                     mop.field_72310_e,
                     (float)v.field_72450_a,
                     (float)v.field_72448_b,
                     (float)v.field_72449_c
                  );
               this.setJabbing(0);
               flag = false;
            }

            if (flag && block.func_149668_a(this.field_70170_p, x, y, z) == null) {
               return;
            }
         }

         if (this.modifierEntry != null) {
            this.modifierEntry
               .dispatchSoundAtEntity(this, type == 8 ? SoundTrigger.STRIKE_IMPACT : (type == 4 ? SoundTrigger.GRAB_IMPACT : SoundTrigger.JAB_IMPACT));
         }

         if (mop.field_72308_g != null) {
            if (type == 4) {
               this.hookWithNotify(mop.field_72308_g);
               return;
            }

            EntityLivingBase caster = this.getCaster();
            DamageProfile profile = this.damageProfileJab;
            float mult = 1.0F;
            if (type == 8) {
               mult = Math.min((float)this.strikeCharge / this.maxStrikeCharge, 1.0F);
               mult *= mult;
               profile = this.damageProfileStrike;
            }

            profile.apply(mop.field_72308_g, caster, ModDamageSources.causeTentacleDamage(this, caster), mult, false);
         }

         this.setJabbing(0);
      }
   }

   protected void func_70088_a() {
      this.field_70180_af.func_75682_a(2, (byte)0);
   }

   public void startJab(int type) {
      if (!this.field_70170_p.field_72995_K && this.getJabbing() == 0) {
         EntityLivingBase caster = this.getCaster();
         if (type == 8 && ModifierTentacles.anyMatch(caster, Vars.TENTACLES.get(caster), EntityTentacle::isStriking)) {
            return;
         }

         this.setJabbing(1 | type);
      }
   }

   public void finishStrike() {
      if (!this.field_70170_p.field_72995_K) {
         this.strikeFinished = true;
      }
   }

   public int setJabbing(int i) {
      if ((i & 3) == 2) {
         EntityLivingBase caster = this.getCaster();
         if (this.modifierEntry != null && !this.field_70170_p.field_72995_K) {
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
               v = mop.field_72307_f;
               if (mop.field_72307_f != null) {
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

         v = v.func_72441_c(-this.field_70165_t, -this.field_70163_u, -this.field_70161_v).func_72432_b();
         this.field_70159_w = v.field_72450_a * f;
         this.field_70181_x = v.field_72448_b * f;
         this.field_70179_y = v.field_72449_c * f;
      }

      i = i & 3 | i & 12;
      this.field_70180_af.func_75692_b(2, (byte)i);
      return i;
   }

   public int getJabbing() {
      return this.field_70180_af.func_75683_a(2);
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
         if (!this.field_70170_p.field_72995_K) {
            SHNetworkManager.wrapper.sendToDimension(new MessageTentacle.Anchor(this, vec3, side), this.field_71093_bK);
         } else if (this.modifierEntry != null && (vec3 == null || this.anchorCooldown == 0)) {
            this.modifierEntry.dispatchSoundAtEntity(this, vec3 == null ? SoundTrigger.UNANCHOR : SoundTrigger.ANCHOR);
         }
      }
   }

   public void setAnchorPoint(MovingObjectPosition mop) {
      Vec3 vec3 = null;
      int side = -1;
      if (mop != null) {
         vec3 = mop.field_72307_f;
         side = mop.field_72310_e;
         this.anchorX = mop.field_72311_b;
         this.anchorY = mop.field_72312_c;
         this.anchorZ = mop.field_72309_d;
      } else {
         this.anchorX = this.anchorY = this.anchorZ = 0;
      }

      this.setAnchorPoint(vec3, side);
   }

   public MovingObjectPosition findAnchorPoint(Vec3 src, float radius) {
      List<MovingObjectPosition> list = this.collect(src, radius);
      if (!list.isEmpty()) {
         Vec3 p = Vec3.func_72443_a(this.zones[0] * radius, this.zones[1] * radius, this.zones[2] * radius);
         p.func_72442_b(-this.getCaster().field_70177_z * (float) Math.PI / 180.0F);
         p.field_72450_a = p.field_72450_a + src.field_72450_a;
         p.field_72448_b = p.field_72448_b + src.field_72448_b;
         p.field_72449_c = p.field_72449_c + src.field_72449_c;
         list.sort(Comparator.comparingDouble(t -> t.field_72307_f.func_72436_e(p)));
         return list.get(
            MathHelper.func_76141_d(
               this.field_70146_Z.nextInt(list.size()) * this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat()
            )
         );
      } else {
         return null;
      }
   }

   public List<MovingObjectPosition> collect(Vec3 src, float radius) {
      List<MovingObjectPosition> list = new ArrayList<>();
      int x = MathHelper.func_76128_c(src.field_72450_a);
      int y = MathHelper.func_76128_c(src.field_72448_b);
      int z = MathHelper.func_76128_c(src.field_72449_c);
      int r = MathHelper.func_76128_c(radius);

      for (int i = -r; i <= r; i++) {
         for (int j = -r; j <= r; j++) {
            for (int k = -r; k <= r; k++) {
               if (!this.field_70170_p.func_147437_c(x + i, y + j, z + k)) {
                  MovingObjectPosition mop = this.field_70170_p
                     .func_147447_a(Vectors.copy(src), Vec3.func_72443_a(x + i + 0.5, y + j + 0.5, z + k + 0.5), false, true, false);
                  if (mop != null && mop.field_72307_f != null) {
                     list.add(mop);
                  }
               }
            }
         }
      }

      return list;
   }

   public void func_70106_y() {
      super.func_70106_y();
      if (this.hookedEntity != null && this.getCaster() != null && this.hookedEntity.func_145782_y() == Vars.GRAB_ID.get(this.getCaster())) {
         Vars.GRAB_ID.set(this.getCaster(), -1);
      }
   }

   public void func_70037_a(NBTTagCompound nbt) {
      this.index = nbt.func_74771_c("Index") & 255;
      this.idleOffset = Vec3.func_72443_a(0.0, 0.0, 0.0);
      this.zones = new int[]{0, 0, 0};
      this.setJabbing(nbt.func_74771_c("Jabbing") & 255);
      if (nbt.func_150297_b("ModifierEntry", 10) && (this.modifierEntry = ModifierEntry.readFromNBT(nbt.func_74775_l("ModifierEntry"))) != null) {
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

      if (nbt.func_150297_b("AnchorPoint", 10)) {
         NBTTagCompound compound = nbt.func_74775_l("AnchorPoint");
         this.anchorPoint = Vec3.func_72443_a(compound.func_74769_h("x"), compound.func_74769_h("y"), compound.func_74769_h("z"));
         this.anchorSide = compound.func_74771_c("side");
         this.anchorX = compound.func_74762_e("blockX");
         this.anchorY = compound.func_74762_e("blockY");
         this.anchorZ = compound.func_74762_e("blockZ");
      }

      this.isLifting = nbt.func_74767_n("IsLifting");
      this.casterName = nbt.func_74779_i("CasterName");
      if (this.casterName != null && this.casterName.length() == 0) {
         this.casterName = null;
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      nbt.func_74774_a("Index", (byte)this.index);
      nbt.func_74774_a("Jabbing", (byte)this.getJabbing());
      if (this.modifierEntry != null) {
         nbt.func_74782_a("ModifierEntry", this.modifierEntry.writeToNBT(new NBTTagCompound()));
      }

      if (this.anchorPoint != null) {
         NBTTagCompound compound = new NBTTagCompound();
         compound.func_74780_a("x", this.anchorPoint.field_72450_a);
         compound.func_74780_a("y", this.anchorPoint.field_72448_b);
         compound.func_74780_a("z", this.anchorPoint.field_72449_c);
         compound.func_74774_a("side", (byte)this.anchorSide);
         compound.func_74768_a("blockX", this.anchorX);
         compound.func_74768_a("blockY", this.anchorY);
         compound.func_74768_a("blockZ", this.anchorZ);
         nbt.func_74782_a("AnchorPoint", compound);
      }

      if (this.casterEntity != null && this.casterEntity instanceof EntityPlayer) {
         if (this.casterName == null || this.casterName.length() == 0) {
            this.casterName = this.casterEntity.func_70005_c_();
         }

         nbt.func_74757_a("IsLifting", Vars.TENTACLE_LIFT.get(this.casterEntity));
      }

      nbt.func_74778_a("CasterName", this.casterName == null ? "" : this.casterName);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.func_145782_y() : -1);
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

      buf.writeFloat((float)this.idleOffset.field_72450_a);
      buf.writeFloat((float)this.idleOffset.field_72448_b);
      buf.writeFloat((float)this.idleOffset.field_72449_c);
      buf.writeByte(this.index & 0xFF);
      buf.writeFloat(this.reachRange);
      buf.writeFloat(this.climbRange);
      buf.writeShort(this.maxStrikeCharge & 65535);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.casterEntity = (EntityLivingBase)entity;
      }

      if (buf.readBoolean()) {
         this.casterName = ByteBufUtils.readUTF8String(buf);
         this.readSyncData(buf);
      }

      if (buf.readBoolean()) {
         this.modifierEntry = ModifierEntry.fromBytes(buf);
      }

      this.idleOffset = Vec3.func_72443_a(buf.readFloat(), buf.readFloat(), buf.readFloat());
      this.index = buf.readByte() & 255;
      this.reachRange = buf.readFloat();
      this.climbRange = buf.readFloat();
      this.maxStrikeCharge = buf.readShort() & '\uffff';
   }

   public void writeSyncData(ByteBuf buf) {
      buf.writeInt(this.hookedEntity != null ? this.hookedEntity.func_145782_y() : -1);
      if (this.anchorPoint != null) {
         buf.writeBoolean(true);
         buf.writeFloat((float)this.anchorPoint.field_72450_a);
         buf.writeFloat((float)this.anchorPoint.field_72448_b);
         buf.writeFloat((float)this.anchorPoint.field_72449_c);
         buf.writeByte(this.anchorSide);
      } else {
         buf.writeBoolean(false);
      }
   }

   public void readSyncData(ByteBuf buf) {
      this.hook(this.field_70170_p.func_73045_a(buf.readInt()));
      if (buf.readBoolean()) {
         this.anchorPoint = Vec3.func_72443_a(buf.readFloat(), buf.readFloat(), buf.readFloat());
         this.anchorSide = buf.readByte();
         this.anchorSet = this.anchorPoint != null;
      }
   }
}
