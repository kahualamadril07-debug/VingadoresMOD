package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityCactusSpike extends EntityThrowable implements IPiercingProjectile {
   private DamageProfile damageProfile = DamageProfiles.SPIKE;

   public EntityCactusSpike(World world) {
      super(world);
      this.func_70105_a(0.1F, 0.1F);
   }

   public EntityCactusSpike(World world, EntityLivingBase entity, DamageProfile profile) {
      super(world, entity);
      this.func_70105_a(0.1F, 0.1F);
      this.damageProfile = profile;
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70173_aa > 200) {
         this.func_70106_y();
      }
   }

   protected float func_70185_h() {
      return 0.0175F;
   }

   protected float func_70182_d() {
      return 4.5F;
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
         Entity entity = mop.field_72308_g;
         if (entity != null) {
            if (this.field_70146_Z.nextBoolean()) {
               entity.field_70172_ad = 0;
            }

            if (!this.damageProfile.apply(entity, this.func_85052_h(), ModDamageSources.causeSpikeDamage(this, this.func_85052_h()), false)) {
               return;
            }
         }

         this.func_70106_y();
      }
   }

   @Override
   public boolean canPierceDurability(EntityLivingBase entity) {
      return false;
   }
}
