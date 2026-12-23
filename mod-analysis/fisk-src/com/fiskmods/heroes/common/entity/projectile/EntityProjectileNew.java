package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.asm.ASMHooks;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityProjectileNew extends Entity implements IProjectile, IEntityAdditionalSpawnData {
   public Entity shootingEntity;
   protected String shooterName = null;
   private Block inTile;
   protected int inData;
   protected int xTile = -1;
   protected int yTile = -1;
   protected int zTile = -1;
   protected int ticksInGround;
   protected int ticksInAir;
   public boolean inGround;
   public int arrowShake;

   public EntityProjectileNew(World world) {
      super(world);
      this.func_70105_a(0.2F, 0.2F);
      this.field_70155_l = 10.0;
      this.field_70129_M = 0.0F;
   }

   public EntityProjectileNew(World world, double x, double y, double z) {
      this(world);
      this.func_70107_b(x, y, z);
   }

   public EntityProjectileNew(World world, EntityLivingBase entity) {
      this(world);
      this.shootingEntity = entity;
      this.shootFrom(entity);
   }

   protected void shootFrom(Entity shooter) {
      this.func_70012_b(
         shooter.field_70165_t, shooter.field_70163_u + shooter.func_70047_e(), shooter.field_70161_v, shooter.field_70177_z, shooter.field_70125_A
      );
      this.field_70165_t = this.field_70165_t - MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F;
      this.field_70163_u -= 0.1;
      this.field_70161_v = this.field_70161_v - MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F;
      this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      this.field_70129_M = 0.0F;
      this.field_70159_w = -MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI)
         * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
      this.field_70179_y = MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI)
         * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
      this.field_70181_x = -MathHelper.func_76126_a(this.field_70125_A / 180.0F * (float) Math.PI);
      this.func_70186_c(this.field_70159_w, this.field_70181_x, this.field_70179_y, this.getVelocityFactor(), this.getStrayFactor());
   }

   public void func_70186_c(double x, double y, double z, float speed, float stray) {
      float f = MathHelper.func_76133_a(x * x + y * y + z * z);
      x /= f;
      y /= f;
      z /= f;
      x += this.field_70146_Z.nextGaussian() * (this.field_70146_Z.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      y += this.field_70146_Z.nextGaussian() * (this.field_70146_Z.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      z += this.field_70146_Z.nextGaussian() * (this.field_70146_Z.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      x *= speed;
      y *= speed;
      z *= speed;
      this.field_70159_w = x;
      this.field_70181_x = y;
      this.field_70179_y = z;
      float f1 = MathHelper.func_76133_a(x * x + z * z);
      this.field_70126_B = this.field_70177_z = (float)(Math.atan2(x, z) * 180.0 / Math.PI);
      this.field_70127_C = this.field_70125_A = (float)(Math.atan2(y, f1) * 180.0 / Math.PI);
      this.ticksInGround = 0;
   }

   @SideOnly(Side.CLIENT)
   public void func_70056_a(double x, double y, double z, float yaw, float pitch, int p_70056_9_) {
      this.func_70107_b(x, y, z);
      this.func_70101_b(yaw, pitch);
   }

   @SideOnly(Side.CLIENT)
   public void func_70016_h(double x, double y, double z) {
      this.field_70159_w = x;
      this.field_70181_x = y;
      this.field_70179_y = z;
      if (this.field_70127_C == 0.0F && this.field_70126_B == 0.0F) {
         float f = MathHelper.func_76133_a(x * x + z * z);
         this.field_70126_B = this.field_70177_z = (float)(Math.atan2(x, z) * 180.0 / Math.PI);
         this.field_70127_C = this.field_70125_A = (float)(Math.atan2(y, f) * 180.0 / Math.PI);
         this.field_70127_C = this.field_70125_A;
         this.field_70126_B = this.field_70177_z;
         this.func_70012_b(this.field_70165_t, this.field_70163_u, this.field_70161_v, this.field_70177_z, this.field_70125_A);
         this.ticksInGround = 0;
      }
   }

   public Entity getShooter() {
      if (this.shootingEntity == null && this.shooterName != null) {
         this.shootingEntity = this.field_70170_p.func_72924_a(this.shooterName);
      }

      return this.shootingEntity;
   }

   protected void func_70088_a() {
   }

   protected int getLifespan() {
      return 1200;
   }

   protected float getStrayFactor() {
      return 1.0F;
   }

   public float getVelocityFactor() {
      return 1.5F;
   }

   protected float getGravityVelocity() {
      return 0.05F;
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof EntityEnderman);
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (mop.field_72313_a != MovingObjectType.BLOCK) {
         this.onImpactEntity(mop);
      } else {
         this.onImpactBlock(mop);
      }
   }

   protected void onImpactBlock(MovingObjectPosition mop) {
      this.xTile = mop.field_72311_b;
      this.yTile = mop.field_72312_c;
      this.zTile = mop.field_72309_d;
      this.inTile = this.field_70170_p.func_147439_a(this.xTile, this.yTile, this.zTile);
      this.inData = this.field_70170_p.func_72805_g(this.xTile, this.yTile, this.zTile);
      this.field_70159_w = (float)(mop.field_72307_f.field_72450_a - this.field_70165_t);
      this.field_70181_x = (float)(mop.field_72307_f.field_72448_b - this.field_70163_u);
      this.field_70179_y = (float)(mop.field_72307_f.field_72449_c - this.field_70161_v);
      float velocity = MathHelper.func_76133_a(
         this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
      );
      this.field_70165_t = this.field_70165_t - this.field_70159_w / velocity * 0.05;
      this.field_70163_u = this.field_70163_u - this.field_70181_x / velocity * 0.05;
      this.field_70161_v = this.field_70161_v - this.field_70179_y / velocity * 0.05;
      this.func_85030_a("random.bowhit", 1.0F, 1.2F / (this.field_70146_Z.nextFloat() * 0.2F + 0.9F));
      this.inGround = true;
      this.arrowShake = 7;
      if (this.inTile.func_149688_o() != Material.field_151579_a) {
         this.inTile.func_149670_a(this.field_70170_p, this.xTile, this.yTile, this.zTile, this);
      }
   }

   protected void onImpactEntity(MovingObjectPosition mop) {
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70127_C == 0.0F && this.field_70126_B == 0.0F) {
         float f = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
         this.field_70126_B = this.field_70177_z = (float)(Math.atan2(this.field_70159_w, this.field_70179_y) * 180.0 / Math.PI);
         this.field_70127_C = this.field_70125_A = (float)(Math.atan2(this.field_70181_x, f) * 180.0 / Math.PI);
      }

      Block block = this.field_70170_p.func_147439_a(this.xTile, this.yTile, this.zTile);
      if (block.func_149688_o() != Material.field_151579_a) {
         block.func_149719_a(this.field_70170_p, this.xTile, this.yTile, this.zTile);
         AxisAlignedBB aabb = block.func_149668_a(this.field_70170_p, this.xTile, this.yTile, this.zTile);
         if (aabb != null && aabb.func_72318_a(Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v))) {
            this.inGround = true;
         }
      }

      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         int metadata = this.field_70170_p.func_72805_g(this.xTile, this.yTile, this.zTile);
         if (block == this.inTile && metadata == this.inData) {
            this.ticksInGround++;
            if (this.ticksInGround == this.getLifespan()) {
               this.func_70106_y();
            }
         } else {
            this.inGround = false;
            this.field_70159_w = this.field_70159_w * (this.field_70146_Z.nextFloat() * 0.2F);
            this.field_70181_x = this.field_70181_x * (this.field_70146_Z.nextFloat() * 0.2F);
            this.field_70179_y = this.field_70179_y * (this.field_70146_Z.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         }
      } else {
         this.ticksInAir++;
         Vec3 vec31 = Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         Vec3 vec3 = Vec3.func_72443_a(
            this.field_70165_t + this.field_70159_w, this.field_70163_u + this.field_70181_x, this.field_70161_v + this.field_70179_y
         );
         MovingObjectPosition mop = this.field_70170_p.func_147447_a(vec31, vec3, false, true, false);
         vec31 = Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         vec3 = Vec3.func_72443_a(this.field_70165_t + this.field_70159_w, this.field_70163_u + this.field_70181_x, this.field_70161_v + this.field_70179_y);
         if (mop != null) {
            vec3 = Vec3.func_72443_a(mop.field_72307_f.field_72450_a, mop.field_72307_f.field_72448_b, mop.field_72307_f.field_72449_c);
         }

         List<Entity> list = this.field_70170_p
            .func_72839_b(this, this.field_70121_D.func_72321_a(this.field_70159_w, this.field_70181_x, this.field_70179_y).func_72314_b(1.0, 1.0, 1.0));
         Entity entity = null;
         double d0 = 0.0;

         for (Entity entity1 : list) {
            if (entity1.func_70067_L() && (entity1 != this.shootingEntity || this.ticksInAir >= 5)) {
               float f1 = 0.3F;
               AxisAlignedBB aabb = entity1.field_70121_D.func_72314_b(f1, f1, f1);
               MovingObjectPosition mop1 = aabb.func_72327_a(vec31, vec3);
               if (mop1 != null) {
                  double d1 = vec31.func_72438_d(mop1.field_72307_f);
                  if (d1 < d0 || d0 == 0.0) {
                     entity = entity1;
                     d0 = d1;
                  }
               }
            }
         }

         if (entity != null) {
            mop = new MovingObjectPosition(entity);
         }

         if (mop != null && mop.field_72308_g != null && mop.field_72308_g instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)mop.field_72308_g;
            if (player.field_71075_bZ.field_75102_a || this.shootingEntity instanceof EntityPlayer && !((EntityPlayer)this.shootingEntity).func_96122_a(player)
               )
             {
               mop = null;
            }
         }

         if (mop != null) {
            this.onImpact(mop);
            this.field_70159_w = this.field_70181_x = this.field_70179_y = 0.0;
         }

         if (!this.inGround) {
            this.field_70165_t = this.field_70165_t + this.field_70159_w;
            this.field_70163_u = this.field_70163_u + this.field_70181_x;
            this.field_70161_v = this.field_70161_v + this.field_70179_y;
         } else {
            this.field_70159_w = this.field_70181_x = this.field_70179_y = 0.0;
         }

         float f2 = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
         this.field_70177_z = (float)(Math.atan2(this.field_70159_w, this.field_70179_y) * 180.0 / Math.PI);
         this.field_70125_A = (float)(Math.atan2(this.field_70181_x, f2) * 180.0 / Math.PI);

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
         float f3 = 0.99F;
         float f1 = 0.05F;
         if (this.func_70090_H()) {
            for (int l = 0; l < 4; l++) {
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

            f3 = 0.8F;
         }

         if (this.func_70026_G()) {
            this.func_70066_B();
         }

         this.field_70159_w *= f3;
         this.field_70181_x *= f3;
         this.field_70179_y *= f3;
         this.field_70181_x = this.field_70181_x - ASMHooks.getEntityGravity(f1, this);
         this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         this.func_145775_I();
      }
   }

   public void func_70014_b(NBTTagCompound compound) {
      compound.func_74777_a("xTile", (short)this.xTile);
      compound.func_74777_a("yTile", (short)this.yTile);
      compound.func_74777_a("zTile", (short)this.zTile);
      compound.func_74777_a("life", (short)this.ticksInGround);
      compound.func_74768_a("inTile", Block.func_149682_b(this.inTile));
      compound.func_74774_a("inData", (byte)this.inData);
      compound.func_74774_a("shake", (byte)this.arrowShake);
      compound.func_74774_a("inGround", (byte)(this.inGround ? 1 : 0));
      if ((this.shooterName == null || this.shooterName.length() == 0) && this.shootingEntity instanceof EntityPlayer) {
         this.shooterName = this.shootingEntity.func_70005_c_();
      }

      compound.func_74778_a("shooter", this.shooterName == null ? "" : this.shooterName);
   }

   public void func_70037_a(NBTTagCompound compound) {
      this.xTile = compound.func_74765_d("xTile");
      this.yTile = compound.func_74765_d("yTile");
      this.zTile = compound.func_74765_d("zTile");
      this.ticksInGround = compound.func_74765_d("life");
      this.inTile = Block.func_149729_e(compound.func_74762_e("inTile"));
      this.inData = compound.func_74771_c("inData") & 255;
      this.arrowShake = compound.func_74771_c("shake") & 255;
      this.inGround = compound.func_74771_c("inGround") == 1;
      this.shooterName = compound.func_74779_i("shooter");
      if (this.shooterName != null && this.shooterName.length() == 0) {
         this.shooterName = null;
      }
   }

   protected boolean func_70041_e_() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public float func_70053_R() {
      return 0.0F;
   }

   public boolean func_70075_an() {
      return false;
   }

   public void writeSpawnData(ByteBuf buffer) {
      buffer.writeInt(this.shootingEntity != null ? this.shootingEntity.func_145782_y() : -1);
   }

   public void readSpawnData(ByteBuf buffer) {
      Entity shooter = this.field_70170_p.func_73045_a(buffer.readInt());
      if (shooter instanceof EntityLivingBase) {
         this.shootingEntity = shooter;
      }
   }
}
