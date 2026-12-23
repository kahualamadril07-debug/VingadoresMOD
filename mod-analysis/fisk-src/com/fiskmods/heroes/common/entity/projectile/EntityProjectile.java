package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityProjectile extends EntityTrickArrow {
   public EntityProjectile(World world) {
      super(world);
   }

   public EntityProjectile(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityProjectile(World world, EntityLivingBase shooter) {
      super(world, shooter, 1.0F);
   }

   @Override
   public ItemStack getArrowItem() {
      return null;
   }

   @Override
   public EntityTrickArrow setArrowItem(ItemStack stack) {
      return this;
   }

   @Override
   public String getHero() {
      return "";
   }

   @Override
   public EntityTrickArrow setHero(String s) {
      return this;
   }

   @Override
   protected void func_70088_a() {
   }

   public void func_70243_d(boolean flag) {
   }

   public boolean func_70241_g() {
      return false;
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70252_j >= this.getLifespan() && this.func_70242_d() > 0.0) {
         this.func_70106_y();
      }
   }

   @Override
   protected void handlePostDamageEffects(EntityLivingBase entityHit) {
      int k = this.getKnockbackStrength();
      if (k > 0) {
         float f3 = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
         if (f3 > 0.0F) {
            double knockback = k * 0.6F / f3;
            entityHit.func_70024_g(this.field_70159_w * knockback, 0.1, this.field_70179_y * knockback);
         }
      }

      if (this.field_70250_c instanceof EntityLivingBase) {
         EnchantmentHelper.func_151384_a(entityHit, this.field_70250_c);
         EnchantmentHelper.func_151385_b((EntityLivingBase)this.field_70250_c, entityHit);
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.field_72308_g != null && !(mop.field_72308_g instanceof EntityHanging)) {
         this.field_70250_c = this.getShooter();
         float dmg = this.calculateDamage(mop.field_72308_g);
         if (dmg > 0.0F) {
            if (this.isBurningInternal() && this.canTargetEntity(mop.field_72308_g)) {
               SHHelper.ignite(mop.field_72308_g, 5);
            }

            if (mop.field_72308_g.func_70097_a(this.getDamageSource(mop.field_72308_g), dmg)) {
               if (mop.field_72308_g instanceof EntityLivingBase) {
                  this.handlePostDamageEffects((EntityLivingBase)mop.field_72308_g);
                  if (this.field_70250_c instanceof EntityPlayerMP && mop.field_72308_g != this.field_70250_c && mop.field_72308_g instanceof EntityPlayer) {
                     ((EntityPlayerMP)this.field_70250_c).field_71135_a.func_147359_a(new S2BPacketChangeGameState(6, 0.0F));
                  }
               }

               if (this.canTargetEntity(mop.field_72308_g)) {
                  this.func_70106_y();
               }
            } else {
               this.field_70159_w *= -0.1F;
               this.field_70181_x *= -0.1F;
               this.field_70179_y *= -0.1F;
               this.field_70177_z += 180.0F;
               this.field_70126_B += 180.0F;
               this.field_70257_an = 0;
            }
         }
      }
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      this.xTile = mop.field_72311_b;
      this.yTile = mop.field_72312_c;
      this.zTile = mop.field_72309_d;
      this.inTile = this.field_70170_p.func_147439_a(this.xTile, this.yTile, this.zTile);
      this.field_70253_h = this.field_70170_p.func_72805_g(this.xTile, this.yTile, this.zTile);
      this.field_70159_w = (float)(mop.field_72307_f.field_72450_a - this.field_70165_t);
      this.field_70181_x = (float)(mop.field_72307_f.field_72448_b - this.field_70163_u);
      this.field_70179_y = (float)(mop.field_72307_f.field_72449_c - this.field_70161_v);
      float f2 = MathHelper.func_76133_a(
         this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
      );
      this.field_70165_t = this.field_70165_t - this.field_70159_w / f2 * 0.05F;
      this.field_70163_u = this.field_70163_u - this.field_70181_x / f2 * 0.05F;
      this.field_70161_v = this.field_70161_v - this.field_70179_y / f2 * 0.05F;
      this.field_70254_i = true;
      this.field_70249_b = 7;
      this.func_70243_d(false);
      if (this.inTile.func_149688_o() != Material.field_151579_a) {
         this.inTile.func_149670_a(this.field_70170_p, this.xTile, this.yTile, this.zTile, this);
      }
   }

   @Override
   public void func_70100_b_(EntityPlayer player) {
   }

   @Override
   public void func_70014_b(NBTTagCompound compound) {
      compound.func_74777_a("xTile", (short)this.xTile);
      compound.func_74777_a("yTile", (short)this.yTile);
      compound.func_74777_a("zTile", (short)this.zTile);
      compound.func_74777_a("life", (short)this.field_70252_j);
      compound.func_74768_a("inTile", Block.func_149682_b(this.inTile));
      compound.func_74774_a("inData", (byte)this.field_70253_h);
      compound.func_74774_a("shake", (byte)this.field_70249_b);
      compound.func_74774_a("inGround", (byte)(this.field_70254_i ? 1 : 0));
      compound.func_74780_a("damage", this.func_70242_d());
      if ((this.shooterName == null || this.shooterName.length() == 0) && this.field_70250_c instanceof EntityPlayer) {
         this.shooterName = this.field_70250_c.func_70005_c_();
      }

      compound.func_74778_a("shooter", this.shooterName == null ? "" : this.shooterName);
   }

   @Override
   public void func_70037_a(NBTTagCompound compound) {
      this.xTile = compound.func_74765_d("xTile");
      this.yTile = compound.func_74765_d("yTile");
      this.zTile = compound.func_74765_d("zTile");
      this.field_70252_j = compound.func_74765_d("life");
      this.inTile = Block.func_149729_e(compound.func_74762_e("inTile"));
      this.field_70253_h = compound.func_74771_c("inData") & 255;
      this.field_70249_b = compound.func_74771_c("shake") & 255;
      this.field_70254_i = compound.func_74771_c("inGround") == 1;
      this.shooterName = compound.func_74779_i("shooter");
      this.func_70239_b(compound.func_74769_h("damage"));
      if (this.shooterName != null && this.shooterName.length() == 0) {
         this.shooterName = null;
      }
   }
}
