package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.MinecraftForge;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import com.fiskmods.heroes.common.compat.event.EnderTeleportEvent;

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
         this.level
            .spawnParticle(
               this.getParticleName(),
               this.getX(),
               this.getY(),
               this.getZ(),
               (this.random.nextDouble() * 2.0 - 1.0) * f,
               (this.random.nextDouble() * 2.0 - 1.0) * f,
               (this.random.nextDouble() * 2.0 - 1.0) * f
            );
      }
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (this.getArrowId() > 0) {
         if (this.level.isClientSide) {
            for (int i = 0; i < 32; i++) {
               this.level
                  .spawnParticle(
                     "portal",
                     this.getX(),
                     this.getY() + this.random.nextDouble() * 2.0,
                     this.getZ(),
                     this.random.nextGaussian(),
                     0.0,
                     this.random.nextGaussian()
                  );
            }
         } else if (this.getShooter() instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)this.getShooter();
            if (player.playerNetServerHandler.getNetworkManager().isChannelOpen() && player.level == this.level) {
               double x = this.getX();
               double y = this.getY();
               double z = this.getZ();
               if (mop.hitVec != null) {
                  x = mop.hitVec.x;
                  y = mop.hitVec.y;
                  z = mop.hitVec.z;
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

                  player.teleportTo(event.targetX, event.targetY, event.targetZ);
                  player.fallDistance = 0.0F;
                  player.hurt(DamageSource.fall, event.attackDamage);
               }
            }
         }

         this.setArrowId(0);
      }

      super.onImpact(mop);
   }
}
