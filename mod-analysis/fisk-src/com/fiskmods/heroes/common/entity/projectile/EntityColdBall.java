package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityColdBall extends EntityThrowable implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.COLD_BALL;
   private float radius = 1.0F;

   public EntityColdBall(World world) {
      super(world);
   }

   public EntityColdBall(World world, EntityLivingBase entity, DamageProfile profile, float r) {
      super(world, entity);
      this.damageProfile = profile;
      this.radius = r;
   }

   protected float func_70185_h() {
      return 0.03F;
   }

   protected float func_70182_d() {
      return 1.5F;
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.radius = nbt.func_74760_g("Radius");
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74776_a("Radius", this.radius);
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70173_aa > 1200) {
         this.func_70106_y();
      }

      if (this.field_70170_p.field_72995_K) {
         float spread = 0.15F;

         for (int i = 0; i < 5; i++) {
            SHParticleType.CRYO_SMOKE
               .spawn(
                  this.field_70165_t,
                  this.field_70163_u,
                  this.field_70161_v,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread
               );
         }
      }
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (!this.field_70170_p.field_72995_K) {
         if (SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
            return;
         }

         if (mop.field_72308_g != null && mop.field_72307_f != null) {
            this.field_70165_t = mop.field_72307_f.field_72450_a;
            this.field_70163_u = mop.field_72307_f.field_72448_b;
            this.field_70161_v = mop.field_72307_f.field_72449_c;
         }

         FreezeExplosion.create(
            this.field_70170_p, this.func_85052_h(), this.damageProfile, this.field_70165_t, this.field_70163_u, this.field_70161_v, this.radius, true, true
         );
         this.func_70106_y();
      }
   }
}
