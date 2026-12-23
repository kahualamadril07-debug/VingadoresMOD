package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class AbstractEntityWeb extends EntityProjectile implements IPiercingProjectile, IButtonActivator {
   public DamageProfile damageProfile = DamageProfiles.IMPACT_WEB;
   private int shootSide = -1;
   public int blockSide;
   private boolean velocityInitialized;
   private float shootYaw;
   private float shootPitch;
   public float grappleTimer;
   public float prevGrappleTimer;

   public AbstractEntityWeb(World world) {
      super(world);
      this.func_70105_a(0.3F, 0.3F);
   }

   public AbstractEntityWeb(World world, double x, double y, double z) {
      super(world, x, y, z);
      this.func_70105_a(0.3F, 0.3F);
   }

   public AbstractEntityWeb(World world, EntityLivingBase shooter, DamageProfile profile, int side) {
      super(world, shooter);
      this.func_70105_a(0.3F, 0.3F);
      this.damageProfile = profile;
      this.shootSide = side;
      this.shootFrom(shooter, 1.0F);
   }

   @Override
   public boolean canPierceDurability(EntityLivingBase entity) {
      return true;
   }

   @Override
   protected void shootFrom(Entity shooter, float velocity) {
      if (this.shootSide != -1) {
         if (this.velocityInitialized) {
            Random rand = new Random(this.func_145782_y());
            rand.setSeed(rand.nextLong());
            float f = this.getStrayFactor() * 8.0F;
            float dyaw = (0.5F - rand.nextFloat()) * f;
            float dpitch = (0.5F - rand.nextFloat()) * f;
            this.func_70101_b(this.shootYaw + dyaw, this.shootPitch + dpitch);
            this.field_70159_w = -MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI)
               * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
            this.field_70179_y = MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI)
               * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
            this.field_70181_x = -MathHelper.func_76126_a(this.field_70125_A / 180.0F * (float) Math.PI);
            this.func_70186_c(this.field_70159_w, this.field_70181_x, this.field_70179_y, velocity * this.getVelocityFactor(), 0.0F);
         } else if (!shooter.field_70170_p.field_72995_K) {
            float f = (this.shootSide == 0 ? 1 : -1) * 0.17F;
            this.func_70012_b(
               shooter.field_70165_t,
               shooter.field_70121_D.field_72338_b + shooter.field_70131_O * 0.8F,
               shooter.field_70161_v,
               this.shootYaw = shooter.field_70177_z,
               this.shootPitch = shooter.field_70125_A
            );
            this.field_70165_t = this.field_70165_t - MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI) * f;
            this.field_70163_u -= 0.1;
            this.field_70161_v = this.field_70161_v - MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI) * f;
            this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
            this.field_70129_M = 0.0F;
         }
      }
   }

   @Override
   public float getVelocityFactor() {
      return 7.5F;
   }

   @Override
   protected float getGravityVelocity() {
      return 0.02F;
   }

   @Override
   public float getStrayFactor() {
      return 0.25F;
   }

   @Override
   public int getLifespan() {
      return 120;
   }

   protected boolean isInGround() {
      return this.field_70254_i;
   }

   @Override
   public void func_70071_h_() {
      if (!this.velocityInitialized) {
         this.velocityInitialized = true;
         this.shootFrom(this.getShooter(), 1.0F);
         this.field_70177_z = this.field_70125_A = 0.0F;
      }

      super.func_70071_h_();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.isInGround() && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.5F, 1.0F);
      }

      if (this.field_70173_aa > this.getLifespan()) {
         this.func_70106_y();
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
      return ModDamageSources.causeWebDamage(this, this.getShooter());
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      float velocity = MathHelper.func_76133_a(
         this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
      );
      return Math.min(velocity / this.getVelocityFactor() / 0.96F, 1.0F);
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      super.onImpactBlock(mop);
      ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
      Block block = this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
      this.blockSide = mop.field_72310_e;
      if (dir.offsetX != 0) {
         this.field_70165_t = mop.field_72311_b + (dir.offsetX > 0 ? block.func_149753_y() : block.func_149704_x()) + dir.offsetX * this.field_70130_N / 2.0F;
         this.field_70159_w = 0.0;
      }

      if (dir.offsetY != 0) {
         this.field_70163_u = mop.field_72312_c + (dir.offsetY > 0 ? block.func_149669_A() : block.func_149665_z() - this.field_70131_O);
         this.field_70181_x = 0.0;
      }

      if (dir.offsetZ != 0) {
         this.field_70161_v = mop.field_72309_d + (dir.offsetZ > 0 ? block.func_149693_C() : block.func_149706_B()) + dir.offsetZ * this.field_70130_N / 2.0F;
         this.field_70179_y = 0.0;
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.field_72308_g != null) {
         float dmg = this.calculateDamage(mop.field_72308_g);
         if (dmg > 0.0F) {
            if (this.damageProfile
               .apply(mop.field_72308_g, this.getShooter(), (DamageSource & IExtendedDamage)this.getDamageSource(mop.field_72308_g), dmg, false)) {
               if (this.canTargetEntity(mop.field_72308_g)) {
                  this.func_70106_y();
               }
            } else if (mop.field_72308_g.func_70089_S()) {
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

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      if (buf.readBoolean()) {
         this.field_70254_i = true;
         this.velocityInitialized = true;
      } else {
         this.shootYaw = buf.readFloat();
         this.shootPitch = buf.readFloat();
         this.shootSide = buf.readByte();
      }
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      if (this.field_70254_i) {
         buf.writeBoolean(true);
      } else {
         buf.writeBoolean(false);
         buf.writeFloat(this.shootYaw);
         buf.writeFloat(this.shootPitch);
         buf.writeByte(this.shootSide);
      }
   }
}
