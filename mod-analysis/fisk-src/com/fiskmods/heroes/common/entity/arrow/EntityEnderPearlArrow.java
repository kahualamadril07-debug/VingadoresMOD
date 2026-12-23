package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public class EntityEnderPearlArrow extends EntityTrickArrow {
   public EntityEnderPearlArrow(World world) {
      super(world);
   }

   public EntityEnderPearlArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityEnderPearlArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityEnderPearlArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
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
         this.field_70170_p
            .func_72869_a(
               this.getParticleName(),
               this.field_70165_t,
               this.field_70163_u,
               this.field_70161_v,
               (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
               (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
               (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f
            );
      }
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (this.getArrowId() > 0) {
         if (this.field_70170_p.field_72995_K) {
            for (int i = 0; i < 32; i++) {
               this.field_70170_p
                  .func_72869_a(
                     "portal",
                     this.field_70165_t,
                     this.field_70163_u + this.field_70146_Z.nextDouble() * 2.0,
                     this.field_70161_v,
                     this.field_70146_Z.nextGaussian(),
                     0.0,
                     this.field_70146_Z.nextGaussian()
                  );
            }
         } else if (this.getShooter() instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP)this.getShooter();
            if (player.field_71135_a.func_147362_b().func_150724_d() && player.field_70170_p == this.field_70170_p) {
               double x = this.field_70165_t;
               double y = this.field_70163_u;
               double z = this.field_70161_v;
               if (mop.field_72307_f != null) {
                  x = mop.field_72307_f.field_72450_a;
                  y = mop.field_72307_f.field_72448_b;
                  z = mop.field_72307_f.field_72449_c;
               }

               if (mop.field_72313_a == MovingObjectType.BLOCK) {
                  ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
                  x += dir.offsetX * 0.5;
                  z += dir.offsetZ * 0.5;
                  if (dir.offsetY < 0) {
                     y -= player.field_70131_O;
                  }
               }

               EnderTeleportEvent event = new EnderTeleportEvent(player, x, y, z, 5.0F);
               if (!MinecraftForge.EVENT_BUS.post(event)) {
                  if (player.func_70115_ae()) {
                     player.func_70078_a(null);
                  }

                  player.func_70634_a(event.targetX, event.targetY, event.targetZ);
                  player.field_70143_R = 0.0F;
                  player.func_70097_a(DamageSource.field_76379_h, event.attackDamage);
               }
            }
         }

         this.setArrowId(0);
      }

      super.onImpact(mop);
   }
}
