package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntityCactusArrow extends EntityTrickArrow {
   public EntityCactusArrow(Level world) {
      super(world);
   }

   public EntityCactusArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityCactusArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityCactusArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      super.onImpact(mop);
      this.explode();
   }

   public void explode() {
      if (!this.level.isClientSide) {
         int j = 20 + this.random.nextInt(2);

         for (int i = 0; i < j; i++) {
            EntityCactusSpike entity = new EntityCactusSpike(this.level);
            if (this.getShooter() instanceof LivingEntity) {
               entity = new EntityCactusSpike(this.level, (LivingEntity)this.getShooter(), DamageProfiles.SPIKE);
            }

            float multiplier = 0.2F;
            float divider = 0.05F;
            entity.motionX = (this.getX() - this.xo) / divider + (this.random.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.motionY = (this.getY() - this.yo) / divider + (this.random.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.motionZ = (this.getZ() - this.zo) / divider + (this.random.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.setPos(this.getX(), this.getY(), this.getZ());
            this.level.addFreshEntity(entity);
         }

         this.level.explode(this.getShooter(), this.getX(), this.getY(), this.getZ(), 1.999F, false);
         this.discard();
      }
   }
}
