package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehaviorBullet;
import com.fiskmods.heroes.common.world.sfx.SFXGunShoot;
import cpw.mods.fml.common.eventhandler.Event.Result;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityCreetle extends EntityMob {
   public float flightTimer;
   public float prevFlightTimer;
   private boolean prevFlying;

   public EntityCreetle(World world) {
      super(world);
      this.field_70155_l = 2.0;
      this.setSize(1);
      this.func_70661_as().func_75491_a(true);
      this.func_70661_as().func_75504_d(true);
   }

   protected void func_110147_ax() {
      super.func_110147_ax();
      this.func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(16.0);
      this.func_110148_a(SharedMonsterAttributes.field_111263_d).func_111128_a(2.0);
      this.func_110148_a(SharedMonsterAttributes.field_111264_e).func_111128_a(2.0);
   }

   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(12, (byte)0);
      this.field_70180_af.func_75682_a(13, (byte)1);
   }

   public void setSize(int size) {
      this.field_70180_af.func_75692_b(13, (byte)size);
      this.func_70105_a(0.7F * size, 0.3F * size);
      this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      this.func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(16 + Math.max((size - 1) * 34, 0));
      this.func_110148_a(SharedMonsterAttributes.field_111264_e).func_111128_a(2 * size);
      this.func_70606_j(this.func_110138_aP());
      this.field_70728_aV = 10 * size;
   }

   public float func_70603_bj() {
      return this.getSize();
   }

   public int getSize() {
      return this.field_70180_af.func_75683_a(13);
   }

   public boolean isFlying() {
      return (this.field_70180_af.func_75683_a(12) & 1) == 1;
   }

   public void setFlying(boolean flying) {
      byte b = this.field_70180_af.func_75683_a(12);
      this.field_70180_af.func_75692_b(12, (byte)(flying ? b | 1 : b & -2));
   }

   public boolean isAngry() {
      return (this.field_70180_af.func_75683_a(12) & 2) == 2;
   }

   public void setAngry(boolean angry) {
      byte b = this.field_70180_af.func_75683_a(12);
      this.field_70180_af.func_75692_b(12, (byte)(angry ? b | 2 : b & -3));
   }

   public int isBosnian() {
      return (this.field_70180_af.func_75683_a(12) & 4) >> 2;
   }

   public void setBosnian(boolean bosnian) {
      byte b = this.field_70180_af.func_75683_a(12);
      this.field_70180_af.func_75692_b(12, (byte)(bosnian ? b | 4 : b & -5));
   }

   protected boolean func_70041_e_() {
      return true;
   }

   protected Entity func_70782_k() {
      return this.field_70170_p.func_72856_b(this, Math.min(8 * this.getSize(), 64));
   }

   protected boolean func_70692_ba() {
      return this.field_70170_p.func_72935_r() && !this.isFlying() && !this.isAngry();
   }

   protected void func_70623_bb() {
      Result result = null;
      if (this.func_104002_bU()) {
         this.field_70708_bq = 0;
      } else if ((this.field_70708_bq & 31) != 31 || (result = ForgeEventFactory.canEntityDespawn(this)) == Result.DEFAULT) {
         EntityPlayer player = this.field_70170_p.func_72890_a(this, -1.0);
         if (player != null) {
            double dx = player.field_70165_t - this.field_70165_t;
            double dy = player.field_70163_u - this.field_70163_u;
            double dz = player.field_70161_v - this.field_70161_v;
            double distSq = dx * dx + dy * dy + dz * dz;
            double d = 128.0;
            if (distSq > d * d) {
               this.func_70106_y();
               return;
            }

            d = 32.0;
            if (this.field_70708_bq > 600 && this.field_70146_Z.nextInt(80) == 0 && distSq > d * d && this.func_70692_ba()) {
               this.field_70170_p
                  .func_72926_e(2001, (int)this.field_70165_t, (int)this.field_70163_u, (int)this.field_70161_v, Block.func_149682_b(Blocks.field_150351_n));
               this.field_70170_p.func_72926_e(2006, (int)this.field_70165_t, (int)this.field_70163_u - 1, (int)this.field_70161_v, 10);
               this.func_70106_y();
            } else if (distSq < d * d) {
               this.field_70708_bq = 0;
            }
         }
      } else if (result == Result.DENY) {
         this.field_70708_bq = 0;
      } else {
         this.func_70106_y();
      }
   }

   public int func_70627_aG() {
      return 160;
   }

   protected String func_70639_aQ() {
      return SHSounds.MOB_CREETLE_SAY.toString();
   }

   protected String func_70621_aR() {
      return SHSounds.MOB_CREETLE_HURT.toString();
   }

   protected String func_70673_aS() {
      return SHSounds.MOB_CREETLE_DEATH.toString();
   }

   public float func_70647_i() {
      return 1.0F - 0.3F * (this.getSize() - 1);
   }

   public void func_70645_a(DamageSource source) {
      super.func_70645_a(source);
      this.func_85030_a(this.func_70621_aR(), this.func_70599_aP(), this.func_70647_i());
   }

   public boolean func_70097_a(DamageSource source, float amount) {
      if (this.func_85032_ar()) {
         return false;
      }

      if (source == DamageSource.field_76368_d) {
         return false;
      }

      if (super.func_70097_a(source, amount)) {
         Entity entity = source.func_76346_g();
         if (this.field_70153_n != entity && this.field_70154_o != entity) {
            if (entity != this) {
               this.field_70789_a = entity;
            }

            return true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   protected void func_70785_a(Entity entity, float dist) {
      if (this.hasGun()) {
         if (this.field_70724_aR <= 0) {
            this.attackEntityWithGun();
            this.field_70724_aR = Rule.COOLDOWN_DESERTEAGLE.get()
               + Math.round((this.field_70146_Z.nextFloat() - this.field_70170_p.field_73013_u.func_151525_a() * 0.2F) * 10.0F);
         }
      } else if (this.field_70724_aR <= 0
         && dist < (this.isFlying() ? 2.0F : 1.2F)
         && entity.field_70121_D.field_72337_e > this.field_70121_D.field_72338_b
         && entity.field_70121_D.field_72338_b < this.field_70121_D.field_72337_e) {
         this.field_70724_aR = 10;
         this.func_70652_k(entity);
      }
   }

   public void attackEntityWithGun() {
      if (!this.field_70170_p.field_72995_K) {
         Bullet type = new Bullet();
         ProjectileBehavior behavior = new ProjectileBehaviorBullet(Rule.DMGMULT_DESERTEAGLE, type);
         float range = Rule.RANGE_DESERTEAGLE.get() * type.getRange();
         float spread = Rule.SPREAD_DESERTEAGLE.get() / type.getAccuracy();
         float speed = 25.0F * type.getSpeed();
         ProjectileRay ray = ProjectileRay.castFrom(this, range, speed, 0.0, spread).setTrailLength(2);
         ProjectileSimulator.get(this.field_70170_p).add(ray, behavior, ProjectileRenderType.BULLET_GUN, new byte[]{1});
         float r = Rule.RECOIL_DESERTEAGLE.get();
         float f = type.getPropellant().getRecoil();
         SFXGunShoot.execute(this.field_70170_p, this, SplitShort.RIGHT, r * (1.0F + 0.5F * (f - 1.0F)));
      }

      this.func_85030_a(SHSounds.ITEM_GUN_DEAGLE_SHOOT.toString(), 4.0F, 1.0F / (this.func_70681_au().nextFloat() * 0.3F + 0.7F));
   }

   public void func_145780_a(int x, int y, int z, Block block) {
      this.func_85030_a(SHSounds.MOB_CREETLE_STEP.toString(), 0.15F, 1.0F);
   }

   protected Item func_146068_u() {
      return ModItems.creetleShell;
   }

   protected void func_70628_a(boolean hitByPlayer, int looting) {
      Item item = this.func_146068_u();
      if (item != null) {
         this.func_145779_a(item, 1);
         if (this.field_70146_Z.nextFloat() < 0.35F + looting * 0.3F) {
            this.func_145779_a(item, 1);
         }
      }
   }

   protected void func_82164_bB() {
      if (this.getSize() == 1 && this.field_70146_Z.nextFloat() < (this.field_70170_p.field_73013_u == EnumDifficulty.HARD ? 0.01F : 0.002F)) {
         this.func_70062_b(0, new ItemStack(ModItems.desertEagle));
      }
   }

   public IEntityLivingData func_110161_a(IEntityLivingData entity) {
      if (this.field_70146_Z.nextFloat() < 0.005F) {
         this.setBosnian(true);
      }

      this.func_82164_bB();
      return super.func_110161_a(entity);
   }

   public boolean hasGun() {
      return this.func_70694_bm() != null && this.func_70694_bm().func_77973_b() == ModItems.desertEagle;
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      if (this.isFlying()) {
         nbt.func_74757_a("Flying", true);
      }

      if (this.isBosnian() > 0) {
         nbt.func_74757_a("Bosnian", true);
      }

      nbt.func_74774_a("Size", (byte)this.getSize());
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      if (nbt.func_74767_n("Flying")) {
         this.setFlying(true);
      }

      if (nbt.func_74767_n("Bosnian")) {
         this.setBosnian(true);
      }

      if (nbt.func_150297_b("Size", 99)) {
         this.setSize(nbt.func_74771_c("Size"));
      }
   }

   public void func_70071_h_() {
      this.field_70761_aq = this.field_70177_z;
      super.func_70071_h_();
      this.field_70760_ar = this.field_70761_aq;
      this.prevFlightTimer = this.flightTimer;
      if (!this.field_70170_p.field_72995_K) {
         if (!this.field_70729_aU && this.func_70694_bm() == null && this.getSize() == 1) {
            for (EntityItem entity : this.field_70170_p.func_72872_a(EntityItem.class, this.field_70121_D.func_72314_b(1.0, 0.0, 1.0))) {
               if (!entity.field_70128_L) {
                  ItemStack stack = entity.func_92059_d();
                  if (stack != null && stack.func_77973_b() == ModItems.desertEagle) {
                     this.func_70062_b(0, stack);
                     this.field_82174_bp[0] = 2.0F;
                     this.func_110163_bv();
                     this.func_71001_a(entity, 1);
                     entity.func_70106_y();
                  }
               }
            }
         }

         if (this.field_70789_a != null != this.isAngry()) {
            this.setAngry(this.field_70789_a != null);
            if (this.field_70789_a != null) {
               float f = Math.max(24 * this.getSize(), 96);
               AxisAlignedBB aabb = this.field_70121_D.func_72314_b(f, f, f);

               for (EntityCreetle e : this.field_70170_p.func_72872_a(EntityCreetle.class, aabb)) {
                  if (e != this && !e.isAngry()) {
                     e.setAngry(true);
                     e.field_70789_a = this.field_70789_a;
                  }
               }
            }
         }

         if (this.field_70789_a != null && this.field_70789_a.field_70128_L) {
            this.field_70789_a = null;
         }

         boolean shouldFly = false;
         if (this.func_70089_S()) {
            if (this.field_70143_R > 1.0F) {
               shouldFly = true;
            } else if (this.field_70789_a == null
               || !(this.field_70789_a.field_70163_u > this.field_70163_u + 2.0)
                  && this.func_70781_l()
                  && this.func_70685_l(this.field_70789_a)
                  && !this.hasGun()) {
               if (this.isFlying() && !this.field_70122_E) {
                  shouldFly = true;
               }
            } else {
               shouldFly = true;
            }
         }

         if (this.isFlying()) {
            if (!shouldFly) {
               this.setFlying(false);
            } else if (this.field_70789_a != null) {
               double d = 4.0;
               double d0 = this.field_70789_a.field_70165_t - this.field_70789_a.field_70159_w * d - this.field_70165_t;
               double d1 = this.field_70789_a.field_70121_D.field_72338_b
                  - this.field_70789_a.field_70181_x * d
                  + this.field_70789_a.field_70131_O / 2.0F
                  - this.field_70163_u
                  - this.func_70047_e();
               double d2 = this.field_70789_a.field_70161_v - this.field_70789_a.field_70179_y * d - this.field_70161_v;
               double d3 = MathHelper.func_76133_a(d0 * d0 + d2 * d2);
               float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
               float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
               this.field_70125_A = MathHelper.func_76142_g(f1);
               this.field_70761_aq = this.field_70177_z = MathHelper.func_76142_g(f);
               if (this.field_70123_F) {
                  this.field_70181_x += 0.1;
               }

               this.func_70612_e(0.0F, 2.0F);
            }
         } else if (shouldFly) {
            this.setFlying(true);
         }
      } else if (!this.prevFlying && this.isFlying()) {
         FiskHeroes.proxy.playSound(this, "creetle_fly", 1.5F, 1.0F, this.isBosnian());
         this.prevFlying = true;
      }

      if (this.prevFlying = this.isFlying()) {
         if (this.flightTimer < 1.0F) {
            this.flightTimer += 0.125F;
         }
      } else if (this.flightTimer > 0.0F) {
         this.flightTimer -= 0.125F;
      }

      this.flightTimer = MathHelper.func_76131_a(this.flightTimer, 0.0F, 1.0F);
      if (this.field_70170_p.field_72995_K) {
         int size = this.getSize();
         this.func_70105_a(0.7F * size, 0.3F * size);
         this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      }
   }

   protected void func_70626_be() {
      super.func_70626_be();
      if (this.isFlying()) {
         this.field_70143_R = 0.0F;
         if (!this.field_70170_p.field_72995_K) {
            if (this.field_70789_a != null) {
               double d = this.field_70789_a.field_70121_D.field_72338_b + this.field_70789_a.field_70131_O * 0.75 + this.field_70146_Z.nextDouble() - 0.5;
               d += this.field_70146_Z.nextGaussian() * Math.min(this.func_70032_d(this.field_70789_a), 10.0F);
               double d1 = Math.min(Math.abs(this.field_70163_u - d), 2.0) / 2.0 * 0.04;
               if (this.field_70163_u < d) {
                  this.field_70181_x += d1;
               } else {
                  this.field_70181_x -= d1;
               }
            } else if (!this.field_70122_E) {
               this.field_70181_x -= 0.006;
            }
         }
      }
   }

   public boolean func_70601_bi() {
      return MathHelper.func_76128_c(this.field_70121_D.field_72338_b) >= 63 && super.func_70601_bi();
   }

   public EnumCreatureAttribute func_70668_bt() {
      return EnumCreatureAttribute.ARTHROPOD;
   }

   protected void func_70069_a(float distance) {
      if (!this.isFlying()) {
         super.func_70069_a(distance);
      }
   }

   protected void func_70064_a(double distance, boolean onGround) {
      if (!this.isFlying()) {
         super.func_70064_a(distance, onGround);
      }
   }

   public void func_70612_e(float strafe, float forward) {
      if (!this.isFlying()) {
         super.func_70612_e(strafe, forward);
      } else {
         if (this.func_70090_H()) {
            this.func_70060_a(strafe, forward, 0.02F);
            this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
            this.field_70159_w *= 0.8;
            this.field_70181_x *= 0.8;
            this.field_70179_y *= 0.8;
         } else if (this.func_70058_J()) {
            this.func_70060_a(strafe, forward, 0.02F);
            this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
            this.field_70159_w *= 0.5;
            this.field_70181_x *= 0.5;
            this.field_70179_y *= 0.5;
         } else {
            float f = 0.91F;
            if (this.field_70122_E) {
               f = this.field_70170_p
                     .func_147439_a(
                        MathHelper.func_76128_c(this.field_70165_t),
                        MathHelper.func_76128_c(this.field_70121_D.field_72338_b) - 1,
                        MathHelper.func_76128_c(this.field_70161_v)
                     )
                     .field_149765_K
                  * 0.91F;
            }

            float f1 = 0.16277136F / (f * f * f);
            this.func_70060_a(strafe, forward, this.field_70122_E ? 0.1F * f1 : 0.04F);
            f = 0.91F;
            if (this.field_70122_E) {
               f = this.field_70170_p
                     .func_147439_a(
                        MathHelper.func_76128_c(this.field_70165_t),
                        MathHelper.func_76128_c(this.field_70121_D.field_72338_b) - 1,
                        MathHelper.func_76128_c(this.field_70161_v)
                     )
                     .field_149765_K
                  * 0.91F;
            }

            this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
            this.field_70159_w *= f;
            this.field_70181_x *= f;
            this.field_70179_y *= f;
         }

         this.field_70722_aY = this.field_70721_aZ;
         double dx = this.field_70165_t - this.field_70169_q;
         double dz = this.field_70161_v - this.field_70166_s;
         float f = MathHelper.func_76133_a(dx * dx + dz * dz) * 4.0F;
         if (f > 1.0F) {
            f = 1.0F;
         }

         this.field_70721_aZ = this.field_70721_aZ + (f - this.field_70721_aZ) * 0.4F;
         this.field_70754_ba = this.field_70754_ba + this.field_70721_aZ;
      }
   }

   public boolean func_70617_f_() {
      return !this.isFlying() && super.func_70617_f_();
   }
}
