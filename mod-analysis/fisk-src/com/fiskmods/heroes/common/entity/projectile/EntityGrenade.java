package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.GrenadeExplosion;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityGrenade extends EntityThrowable implements IEntityAdditionalSpawnData {
   private DamageProfile damageProfile = DamageProfiles.GRENADE;
   private EntityLivingBase thrower;
   private String throwerName;
   private boolean isInstant;
   private boolean affectsUser = true;
   private int fuseTime = 50;
   private float radius = 3.0F;
   private float angle;
   public float spinX;
   public float prevSpinX;
   public float spinY;
   public float prevSpinY;
   public Object tempServerData;

   public EntityGrenade(World world) {
      super(world);
      this.func_70105_a(0.2F, 0.2F);
      this.field_70155_l = 10.0;
   }

   public EntityGrenade(World world, EntityLivingBase entity, DamageProfile profile, boolean instant, boolean self, int fuse, float r) {
      super(world, entity);
      this.func_70105_a(0.2F, 0.2F);
      this.thrower = entity;
      this.field_70155_l = 10.0;
      this.damageProfile = profile;
      this.isInstant = instant;
      this.affectsUser = self;
      this.fuseTime = fuse;
      this.radius = r;
   }

   protected float func_70185_h() {
      return 0.075F;
   }

   protected float func_70182_d() {
      return 1.75F;
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.isInstant = nbt.func_74767_n("Instant");
      this.affectsUser = nbt.func_74767_n("AffectsUser");
      this.fuseTime = nbt.func_74765_d("FuseTime");
      this.radius = nbt.func_74760_g("Radius");
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }

      this.throwerName = nbt.func_74779_i("ThrowerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74757_a("Instant", this.isInstant);
      nbt.func_74757_a("AffectsUser", this.affectsUser);
      nbt.func_74777_a("FuseTime", (short)this.fuseTime);
      nbt.func_74776_a("Radius", this.radius);
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }

      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof EntityPlayer) {
         this.throwerName = this.thrower.func_70005_c_();
      }

      nbt.func_74778_a("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70170_p.field_72995_K) {
         this.prevSpinX = this.spinX;
         this.prevSpinY = this.spinY;
         float vel = MathHelper.func_76133_a(
            this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
         );
         this.spinX = this.spinX - MathHelper.func_76134_b(this.angle) * vel;
         this.spinY = this.spinY - MathHelper.func_76126_a(this.angle) * vel;
      }

      if (!this.field_70170_p.field_72995_K && this.field_70173_aa > this.fuseTime) {
         this.explode();
      }
   }

   public void explode() {
      GrenadeExplosion.execute(
         this.field_70170_p,
         this.func_85052_h(),
         this,
         this.field_70165_t,
         this.field_70163_u,
         this.field_70161_v,
         this.radius,
         this.damageProfile,
         this.affectsUser
      );
      this.func_70106_y();
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (FTHelper.isFiskTagActive(this.field_70170_p)) {
         if (mop.field_72308_g instanceof EntityPlayer
            && (
               !FTPlayerData.PlayerState.get((EntityPlayer)mop.field_72308_g).isPlaying()
                  || this.func_85052_h() != null && ((EntityPlayer)mop.field_72308_g).func_142014_c(this.func_85052_h())
            )) {
            return;
         }

         if (mop.field_72313_a == MovingObjectType.BLOCK
            && this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) == FTBlocks.barrier) {
            return;
         }
      }

      if (mop.field_72308_g != null && mop.field_72307_f != null) {
         this.field_70165_t = mop.field_72307_f.field_72450_a;
         this.field_70163_u = mop.field_72307_f.field_72448_b;
         this.field_70161_v = mop.field_72307_f.field_72449_c;
      }

      if (this.isInstant && !this.field_70170_p.field_72995_K) {
         this.explode();
      } else {
         float velocity = MathHelper.func_76133_a(
            this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
         );
         float f = 0.3F;
         if (velocity > 0.1F) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
            Block block = this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
            if (block.func_149688_o() != Material.field_151579_a) {
               block.func_149670_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, this);
            }

            if (block.func_149668_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) != null) {
               this.field_70159_w = this.field_70159_w * ((1 - Math.abs(dir.offsetX) * 2) * f);
               this.field_70181_x = this.field_70181_x * ((1 - Math.abs(dir.offsetY) * 2) * f);
               this.field_70179_y = this.field_70179_y * ((1 - Math.abs(dir.offsetZ) * 2) * f);
               this.angle = this.angle + (velocity * this.field_70146_Z.nextFloat() + 1.0F);
            }
         } else {
            this.field_70159_w = this.field_70181_x = this.field_70179_y = 0.0;
         }
      }
   }

   public EntityLivingBase func_85052_h() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.field_70170_p.func_72924_a(this.throwerName);
      }

      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.thrower = (EntityLivingBase)entity;
      }
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.func_145782_y() : -1);
   }
}
