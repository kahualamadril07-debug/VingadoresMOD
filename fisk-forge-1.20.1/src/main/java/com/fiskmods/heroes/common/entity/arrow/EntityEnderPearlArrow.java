package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;
import net.minecraftforge.common.MinecraftForge;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public class EntityEnderPearlArrow extends EntityTrickArrow {
   public EntityEnderPearlArrow(Level world) {
      super(world);
   }

   public EntityEnderPearlArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityEnderPearlArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityEnderPearlArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "portal";
   }

   @Override
   protected void spawnTrailingParticles() {
      float f = 0.1F;

      for (int i = 0; i < 5; i++) {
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
   protected void onImpact(MovingObjectPosition mop) {
      if (this.getArrowId() > 0) {
         if (this.worldObj.isRemote) {
            for (int i = 0; i < 32; i++) {
               this.worldObj
                  .spawnParticle(
                     "portal",
                     this.posX,
                     this.posY + this.rand.nextDouble() * 2.0,
                     this.posZ,
                     this.rand.nextGaussian(),
                     0.0,
                     this.rand.nextGaussian()
                  );
            }
         } else if (this.getShooter() instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)this.getShooter();
            if (player.playerNetServerHandler.getNetworkManager().isChannelOpen() && player.worldObj == this.worldObj) {
               double x = this.posX;
               double y = this.posY;
               double z = this.posZ;
               if (mop.hitVec != null) {
                  x = mop.hitVec.xCoord;
                  y = mop.hitVec.yCoord;
                  z = mop.hitVec.zCoord;
               }

               if (mop.typeOfHit == MovingObjectType.BLOCK) {
                  ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
                  x += dir.offsetX * 0.5;
                  z += dir.offsetZ * 0.5;
                  if (dir.offsetY < 0) {
                     y -= player.height;
                  }
               }

               EnderTeleportEvent event = new EnderTeleportEvent(player, x, y, z, 5.0F);
               if (!MinecraftForge.EVENT_BUS.post(event)) {
                  if (player.isRiding()) {
                     player.mountEntity(null);
                  }

                  player.setPositionAndUpdate(event.targetX, event.targetY, event.targetZ);
                  player.fallDistance = 0.0F;
                  player.attackEntityFrom(DamageSource.fall, event.attackDamage);
               }
            }
         }

         this.setArrowId(0);
      }

      super.onImpact(mop);
   }
}
