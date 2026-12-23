package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityFreezeGrenade extends EntityThrowable {
   private DamageProfile damageProfile = DamageProfiles.FREEZE_GRENADE;

   public EntityFreezeGrenade(World world) {
      super(world);
   }

   public EntityFreezeGrenade(World world, EntityLivingBase entity, DamageProfile profile) {
      super(world, entity);
      this.damageProfile = profile;
   }

   protected float func_70185_h() {
      return 0.05F;
   }

   protected float func_70182_d() {
      return 1.25F;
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

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70173_aa > 1200) {
         this.func_70106_y();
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
            this.field_70170_p, this.func_85052_h(), this.damageProfile, this.field_70165_t, this.field_70163_u, this.field_70161_v, 3.0F, true, true
         );
         this.func_70106_y();
      }
   }
}
