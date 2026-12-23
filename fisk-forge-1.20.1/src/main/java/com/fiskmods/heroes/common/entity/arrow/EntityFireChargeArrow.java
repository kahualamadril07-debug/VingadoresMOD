package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityFireChargeArrow extends EntityTrickArrow {
   public EntityFireChargeArrow(Level world) {
      super(world);
   }

   public EntityFireChargeArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityFireChargeArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityFireChargeArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "flame";
   }

   @Override
   protected void spawnTrailingParticles() {
      float f = 0.1F;

      for (int i = 0; i < 2; i++) {
         this.worldObj
            .spawnParticle(
               this.getParticleName(),
               this.posX,
               this.posY,
               this.posZ,
               (this.rand.nextDouble() * 2.0 - 1.0) * f,
               (this.rand.nextDouble() * 2.0 - 1.0) * f,
               (this.rand.nextDouble() * 2.0 - 1.0) * f
            );
      }
   }

   public boolean isBurning() {
      return true;
   }

   @Override
   protected boolean isBurningInternal() {
      return false;
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      SHHelper.ignite(entityHit, 5);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      super.onImpactBlock(mop);
      if (this.getArrowId() > 0) {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         int x = mop.blockX + dir.offsetX;
         int y = mop.blockY + dir.offsetY;
         int z = mop.blockZ + dir.offsetZ;
         if (GriefRules.FIRECHARGEARROW.get()
            && this.worldObj.isAirBlock(x, y, z)
            && FiskServerUtils.canEntityEdit(this.getShooter(), x, y, z, mop.sideHit, this.getArrowItem())) {
            if (!this.worldObj.isRemote) {
               this.worldObj.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "fire.ignite", 1.0F, this.rand.nextFloat() * 0.4F + 0.8F);
               this.worldObj.setBlock(x, y, z, Blocks.fire);
            }

            this.setArrowId(0);
         }
      }
   }
}
