package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIMoveTowardsTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityCactus extends EntityGolem implements IEntitySelector, INonBreathing {
   public int idlingTick;

   public EntityCactus(World world) {
      super(world);
      this.func_70661_as().func_75495_e(true);
      this.field_70714_bg.func_75776_a(1, new EntityAIAttackOnCollide(this, 1.0, true));
      this.field_70714_bg.func_75776_a(2, new EntityAIMoveTowardsTarget(this, 0.9, 32.0F));
      this.field_70714_bg.func_75776_a(4, new EntityAIMoveTowardsRestriction(this, 1.0));
      this.field_70714_bg.func_75776_a(6, new EntityAIWander(this, 0.6));
      this.field_70714_bg.func_75776_a(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
      this.field_70714_bg.func_75776_a(8, new EntityAILookIdle(this));
      this.field_70715_bh.func_75776_a(2, new EntityAIHurtByTarget(this, false));
      this.field_70715_bh.func_75776_a(3, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 0, false, true, this));
      this.setCactusSize(1 + this.field_70146_Z.nextInt(3));
   }

   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(16, 0);
      this.field_70180_af.func_75682_a(17, (byte)0);
   }

   protected void func_110147_ax() {
      super.func_110147_ax();
      this.func_110148_a(SharedMonsterAttributes.field_111263_d).func_111128_a(0.35);
      this.func_110148_a(SharedMonsterAttributes.field_111266_c).func_111128_a(1.0);
   }

   public boolean func_82704_a(Entity entity) {
      if (!(entity instanceof EntityLivingBase)) {
         return false;
      } else if (entity instanceof EntityCactus || entity.func_85032_ar()) {
         return false;
      } else if (entity instanceof EntityPlayer && ((EntityPlayer)entity).field_71075_bZ.field_75098_d) {
         return false;
      } else {
         return Modifier.CACTUS_RECRUITMENT.test((EntityLivingBase)entity)
            ? false
            : entity instanceof IMob || !(entity instanceof EntityAnimal) && !(entity instanceof EntityGolem);
      }
   }

   public boolean func_70650_aV() {
      return true;
   }

   protected int func_70682_h(int air) {
      return air;
   }

   protected void func_82167_n(Entity entity) {
      if (entity instanceof EntityLivingBase && this.func_82704_a(entity) && this.field_70146_Z.nextInt(20) == 0) {
         this.func_70624_b((EntityLivingBase)entity);
      }

      super.func_82167_n(entity);
   }

   public AxisAlignedBB func_70114_g(Entity entity) {
      return entity.field_70121_D;
   }

   public AxisAlignedBB func_70046_E() {
      return this.field_70121_D;
   }

   public boolean func_70104_M() {
      return true;
   }

   public boolean func_70067_L() {
      return !this.field_70128_L;
   }

   protected float getAttackStrength() {
      return Math.min(this.getCactusSize(), 3) * 2;
   }

   public void func_70636_d() {
      super.func_70636_d();
      this.func_70105_a(1.0F, this.getCactusSize());
      if (!this.field_70170_p.field_72995_K) {
         if (this.func_70026_G() && this.func_110143_aJ() < this.func_110138_aP() && this.field_70173_aa % Rule.TICKS_CACTUSHEALRATE.get() == 0) {
            this.func_70691_i(1.0F);
         }

         for (EntityLivingBase entity : this.field_70170_p.func_82733_a(EntityLivingBase.class, this.func_70046_E().func_72314_b(0.3, 0.3, 0.3), this)) {
            entity.func_70097_a(ModDamageSources.SPIKE.apply(this), this.getAttackStrength());
         }

         if (this.func_70777_m() == null) {
            if (++this.idlingTick > Rule.TICKS_CACTUSLIFESPAN.get() && !this.field_70170_p.field_72995_K) {
               int x = MathHelper.func_76128_c(this.field_70165_t);
               int y = MathHelper.func_76128_c(this.field_70163_u);
               int z = MathHelper.func_76128_c(this.field_70161_v);
               if (Blocks.field_150434_aF.func_149718_j(this.field_70170_p, x, y, z)) {
                  for (int i = 0; i < this.getCactusSize(); i++) {
                     this.field_70170_p.func_147449_b(x, y + i, z, Blocks.field_150434_aF);
                  }

                  this.func_70106_y();
               } else {
                  this.func_70606_j(0.0F);
               }
            }
         } else {
            this.idlingTick = 0;
         }
      }

      if (this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y > 2.5E-7 && this.field_70146_Z.nextInt(5) == 0) {
         int i = MathHelper.func_76128_c(this.field_70165_t);
         int j = MathHelper.func_76128_c(this.field_70163_u - 0.2 - this.field_70129_M);
         int k = MathHelper.func_76128_c(this.field_70161_v);
         Block block = this.field_70170_p.func_147439_a(i, j, k);
         if (block.func_149688_o() != Material.field_151579_a) {
            this.field_70170_p
               .func_72869_a(
                  "blockcrack_" + Block.func_149682_b(block) + "_" + this.field_70170_p.func_72805_g(i, j, k),
                  this.field_70165_t + (this.field_70146_Z.nextFloat() - 0.5) * this.field_70130_N,
                  this.field_70121_D.field_72338_b + 0.1,
                  this.field_70161_v + (this.field_70146_Z.nextFloat() - 0.5) * this.field_70130_N,
                  4.0 * (this.field_70146_Z.nextFloat() - 0.5),
                  0.5,
                  (this.field_70146_Z.nextFloat() - 0.5) * 4.0
               );
         }
      }
   }

   public void func_70014_b(NBTTagCompound nbttagcompound) {
      super.func_70014_b(nbttagcompound);
      nbttagcompound.func_74768_a("Size", this.getCactusSize());
      nbttagcompound.func_74757_a("Donator", this.isDonatorSummoned());
      nbttagcompound.func_74768_a("Idle", this.idlingTick);
   }

   public void func_70037_a(NBTTagCompound nbttagcompound) {
      super.func_70037_a(nbttagcompound);
      this.setCactusSize(nbttagcompound.func_74762_e("Size"));
      this.setDonatorSummoned(nbttagcompound.func_74767_n("Donator"));
      this.idlingTick = nbttagcompound.func_74762_e("Idle");
   }

   protected String func_70639_aQ() {
      return null;
   }

   protected String func_70621_aR() {
      return null;
   }

   protected String func_70673_aS() {
      return null;
   }

   protected void func_145780_a(int x, int y, int z, Block block) {
      this.func_85030_a(SHSounds.MOB_CACTUS_STEP.toString(), 1.0F, 1.0F);
   }

   protected void func_70628_a(boolean recentlyHit, int looting) {
      if (this.getCactusSize() == 1) {
         this.func_145779_a(Item.func_150898_a(Blocks.field_150434_aF), this.getCactusSize());
      } else if (this.getCactusSize() > 3) {
         this.func_145779_a(Item.func_150898_a(Blocks.field_150434_aF), this.getCactusSize() - 3);
      }
   }

   public void func_70106_y() {
      int i = this.getCactusSize();
      if (!this.field_70170_p.field_72995_K && i > 1 && this.func_110143_aJ() <= 0.0F) {
         for (int j = 0; j < Math.min(i, 3); j++) {
            float f = j % 2 - 0.5F;
            float f1 = j / 2 - 0.5F;
            EntityCactus entity = new EntityCactus(this.field_70170_p);
            entity.setCactusSize(1);
            entity.setDonatorSummoned(this.isDonatorSummoned());
            entity.func_70012_b(this.field_70165_t + f, this.field_70163_u + 0.5, this.field_70161_v + f1, this.field_70146_Z.nextFloat() * 360.0F, 0.0F);
            this.field_70170_p.func_72838_d(entity);
         }
      }

      super.func_70106_y();
   }

   public boolean func_70601_bi() {
      return false;
   }

   public int getCactusSize() {
      return this.field_70180_af.func_75679_c(16);
   }

   public void setCactusSize(int size) {
      this.field_70180_af.func_75692_b(16, size);
      this.func_70105_a(1.0F, size);
      this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      this.func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(Math.min(size, 3) * 5);
      this.func_70606_j(this.func_110138_aP());
      this.field_70728_aV = Math.min(size, 3);
   }

   public boolean isDonatorSummoned() {
      return this.field_70180_af.func_75683_a(17) != 0;
   }

   public void setDonatorSummoned(boolean flag) {
      this.field_70180_af.func_75692_b(17, (byte)(flag ? 1 : 0));
   }
}
