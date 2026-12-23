package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityBatarang extends EntityProjectile {
   public DamageProfile damageProfile = DamageProfiles.BATARANG;
   public float spinTime;
   public float prevSpinTime;

   public EntityBatarang(World world) {
      super(world);
   }

   public EntityBatarang(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityBatarang(World world, EntityLivingBase shooter, DamageProfile profile) {
      super(world, shooter);
      this.damageProfile = profile;
   }

   @Override
   public float getVelocityFactor() {
      return 3.5F;
   }

   @Override
   protected float getGravityVelocity() {
      return 0.03F;
   }

   @Override
   protected int getLifespan() {
      return 100;
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.spinTime + this.field_70146_Z.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.field_70254_i) {
         this.spinTime = this.spinTime
            + MathHelper.func_76133_a(
               this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
            );
      }
   }

   @Override
   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }
   }

   @Override
   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeBatarangDamage(this, this.getShooter());
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      float velocity = MathHelper.func_76133_a(
         this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
      );
      return Math.min(velocity / this.getVelocityFactor() / 0.96F, 1.0F);
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.field_72308_g != null) {
         float dmg = this.calculateDamage(mop.field_72308_g);
         if (dmg > 0.0F) {
            if (this.damageProfile
               .apply(mop.field_72308_g, this.getShooter(), (DamageSource & IExtendedDamage)this.getDamageSource(mop.field_72308_g), dmg, false)) {
               if (mop.field_72308_g instanceof EntityLivingBase
                  && this.getShooter() instanceof EntityPlayerMP
                  && mop.field_72308_g != this.getShooter()
                  && mop.field_72308_g instanceof EntityPlayer) {
                  ((EntityPlayerMP)this.getShooter()).field_71135_a.func_147359_a(new S2BPacketChangeGameState(6, 0.0F));
               }

               this.func_85030_a("random.bowhit", 1.0F, 1.2F / (this.field_70146_Z.nextFloat() * 0.2F + 0.9F));
               if (!(mop.field_72308_g instanceof EntityEnderman)) {
                  this.func_70106_y();
               }
            } else {
               this.field_70159_w *= -0.1;
               this.field_70181_x *= -0.1;
               this.field_70179_y *= -0.1;
               this.field_70177_z += 180.0F;
               this.field_70126_B += 180.0F;
               this.field_70257_an = 0;
            }
         }
      }
   }
}
