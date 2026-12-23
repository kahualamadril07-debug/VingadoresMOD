package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityCactusArrow extends EntityTrickArrow {
   public EntityCactusArrow(World world) {
      super(world);
   }

   public EntityCactusArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityCactusArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityCactusArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      super.onImpact(mop);
      this.createExplosion();
   }

   public void createExplosion() {
      if (!this.field_70170_p.field_72995_K) {
         int j = 20 + this.field_70146_Z.nextInt(2);

         for (int i = 0; i < j; i++) {
            EntityCactusSpike entity = new EntityCactusSpike(this.field_70170_p);
            if (this.getShooter() instanceof EntityLivingBase) {
               entity = new EntityCactusSpike(this.field_70170_p, (EntityLivingBase)this.getShooter(), DamageProfiles.SPIKE);
            }

            float multiplier = 0.2F;
            float divider = 0.05F;
            entity.field_70159_w = (this.field_70165_t - this.field_70169_q) / divider + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.field_70181_x = (this.field_70163_u - this.field_70167_r) / divider + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.field_70179_y = (this.field_70161_v - this.field_70166_s) / divider + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
            this.field_70170_p.func_72838_d(entity);
         }

         this.field_70170_p.func_72876_a(this.getShooter(), this.field_70165_t, this.field_70163_u, this.field_70161_v, 1.999F, false);
         this.func_70106_y();
      }
   }
}
