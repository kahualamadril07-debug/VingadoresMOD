package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyBolt;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityEnergyBolt extends EntityThrowable implements IEntityAdditionalSpawnData, INonSolid {
   private EntityLivingBase thrower;
   private DamageProfile damageProfile = DamageProfiles.LASER_BOLT;
   public boolean scoped;
   @SideOnly(Side.CLIENT)
   public Vec3 boltColor;
   public HeroIteration shooterSuit;

   public EntityEnergyBolt(World world) {
      super(world);
   }

   public EntityEnergyBolt(World world, EntityLivingBase entity, DamageProfile profile, HeroIteration iter, boolean scopeDamage) {
      super(world, entity);
      this.field_70158_ak = true;
      this.damageProfile = profile;
      this.shooterSuit = iter;
      this.thrower = entity;
      float f1 = Vars.SCOPE_TIMER.get(entity);
      if (scopeDamage && f1 > 0.0F) {
         this.scoped = true;
      }

      f1 = 1.0F - f1;
      if (f1 < 1.0F) {
         this.func_70012_b(entity.field_70165_t, entity.field_70163_u + entity.func_70047_e(), entity.field_70161_v, entity.field_70177_z, entity.field_70125_A);
         this.field_70165_t = this.field_70165_t - MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F * f1;
         this.field_70163_u -= 0.1;
         this.field_70161_v = this.field_70161_v - MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F * f1;
         this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         float f = 0.4F;
         this.field_70159_w = -MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI)
            * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI)
            * f;
         this.field_70179_y = MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI)
            * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI)
            * f;
         this.field_70181_x = -MathHelper.func_76126_a((this.field_70125_A + this.func_70183_g()) / 180.0F * (float) Math.PI) * f;
         this.func_70186_c(this.field_70159_w, this.field_70181_x, this.field_70179_y, this.func_70182_d(), f1);
      }
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70173_aa > 120) {
         this.func_70106_y();
      }
   }

   protected float func_70185_h() {
      return 0.001F;
   }

   protected float func_70182_d() {
      return 4.0F;
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
         if (!this.field_70170_p.field_72995_K && mop.field_72308_g != null && this.func_85052_h() != null) {
            mop.field_72308_g.field_70172_ad = 0;
            this.damageProfile
               .apply(
                  mop.field_72308_g,
                  this.func_85052_h(),
                  ModDamageSources.causeLaserDamage(this, this.func_85052_h()),
                  Rule.DMGMULT_LASERBOLT.get(this.func_85052_h(), this.shooterSuit) * (this.scoped ? 1.6F : 1.0F),
                  false
               );
         }

         if (!this.isExplosive()) {
            Vec3 v = mop.field_72307_f;
            float f = 0.05F;

            for (int i = 0; i < 8; i++) {
               this.field_70170_p
                  .func_72869_a(
                     "smoke",
                     v.field_72450_a,
                     v.field_72448_b,
                     v.field_72449_c,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f
                  );
            }
         } else if (!this.field_70170_p.field_72995_K) {
            this.field_70170_p.func_72876_a(this.func_85052_h(), this.field_70165_t, this.field_70163_u, this.field_70161_v, 1.25F, false);
         }

         this.func_70106_y();
      }
   }

   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(2, (byte)0);
   }

   public boolean isExplosive() {
      return this.field_70180_af.func_75683_a(2) > 0;
   }

   public void setExplosive(boolean explosive) {
      this.field_70180_af.func_75692_b(2, (byte)(explosive ? 1 : 0));
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getColor() {
      if (this.boltColor == null) {
         this.boltColor = AbstractRenderPropColor.get(this.shooterSuit, this.func_85052_h(), RenderPropEnergyBolt.class, (Vec3)null);
      }

      return this.boltColor == null ? SHRenderHelper.RED : this.boltColor;
   }

   public EntityLivingBase func_85052_h() {
      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.thrower = (EntityLivingBase)entity;
      }

      String s = ByteBufUtils.readUTF8String(buf);
      this.shooterSuit = s.isEmpty() ? null : HeroIteration.get(s);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.func_145782_y() : -1);
      ByteBufUtils.writeUTF8String(buf, this.shooterSuit != null ? this.shooterSuit.getName() : "");
   }
}
