package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntitySlimeArrow extends EntityTrickArrow {
   public EntitySlimeArrow(Level world) {
      super(world);
   }

   public EntitySlimeArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntitySlimeArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntitySlimeArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "iconcrack_" + Item.getIdFromItem(Items.slime_ball);
   }

   @Override
   protected void spawnTrailingParticles() {
      float f = 0.1F;
      if (this.rand.nextFloat()
         < Mth.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ)
         )
       {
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

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (this.rand.nextFloat() < 0.75) {
         entityHit.addPotionEffect(new MobEffectInstance(MobEffect.moveSlowdown.id, 60, 0));
      }
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      float velocity = Mth.sqrt_double(
         this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
      );
      boolean flag = true;
      if (velocity > 0.25F) {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         if (block.getMaterial() != Material.air) {
            block.onEntityCollidedWithBlock(this.worldObj, mop.blockX, mop.blockY, mop.blockZ, this);
         }

         if (block.getCollisionBoundingBoxFromPool(this.worldObj, mop.blockX, mop.blockY, mop.blockZ) != null
            && this.worldObj.isAirBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
            float f = 0.6F;
            this.motionX = this.motionX * ((1 - Math.abs(dir.offsetX) * 2) * f);
            this.motionY = this.motionY * ((1 - Math.abs(dir.offsetY) * 2) * f);
            this.motionZ = this.motionZ * ((1 - Math.abs(dir.offsetZ) * 2) * f);
            this.arrowShake = 7;
            flag = false;
            float f1 = velocity * 0.125F;
            float f2 = velocity * 0.1F;

            for (int i = 0; i < 20; i++) {
               this.worldObj
                  .spawnParticle(
                     this.getParticleName(),
                     mop.hitVec.xCoord + (this.rand.nextDouble() * 2.0 - 1.0) * f1,
                     mop.hitVec.yCoord + (this.rand.nextDouble() * 2.0 - 1.0) * f1,
                     mop.hitVec.zCoord + (this.rand.nextDouble() * 2.0 - 1.0) * f1,
                     (this.rand.nextDouble() * 2.0 - 1.0) * f2,
                     (this.rand.nextDouble() * 2.0 - 1.0) * f2,
                     (this.rand.nextDouble() * 2.0 - 1.0) * f2
                  );
            }
         }
      }

      this.playSound("mob.slime.small", 1.0F, 1.0F);
      if (flag) {
         super.onImpactBlock(mop);
      }
   }
}
