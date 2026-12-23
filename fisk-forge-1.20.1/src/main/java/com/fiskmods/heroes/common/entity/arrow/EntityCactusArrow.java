package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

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
      this.createExplosion();
   }

   public void createExplosion() {
      if (!this.worldObj.isRemote) {
         int j = 20 + this.rand.nextInt(2);

         for (int i = 0; i < j; i++) {
            EntityCactusSpike entity = new EntityCactusSpike(this.worldObj);
            if (this.getShooter() instanceof LivingEntity) {
               entity = new EntityCactusSpike(this.worldObj, (LivingEntity)this.getShooter(), DamageProfiles.SPIKE);
            }

            float multiplier = 0.2F;
            float divider = 0.05F;
            entity.motionX = (this.posX - this.prevPosX) / divider + (this.rand.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.motionY = (this.posY - this.prevPosY) / divider + (this.rand.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.motionZ = (this.posZ - this.prevPosZ) / divider + (this.rand.nextDouble() * 2.0 - 1.0) * multiplier;
            entity.setPosition(this.posX, this.posY, this.posZ);
            this.worldObj.spawnEntityInWorld(entity);
         }

         this.worldObj.createExplosion(this.getShooter(), this.posX, this.posY, this.posZ, 1.999F, false);
         this.setDead();
      }
   }
}
