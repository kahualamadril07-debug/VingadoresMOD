package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;

public class EntityRottenTomato extends ThrowableProjectile {
   public EntityRottenTomato(Level world) {
      super(world);
   }

   public EntityRottenTomato(Level world, LivingEntity entity) {
      super(world, entity);
   }

   public EntityRottenTomato(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.level, mop)) {
         if (!this.level.isClientSide) {
            if (mop.typeOfHit == MovingObjectType.ENTITY) {
               this.level.setEntityState(this, (byte)17);
               mop.entityHit.hurt(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
            }

            this.discard();
         } else if (mop.typeOfHit == MovingObjectType.BLOCK) {
            this.posX = mop.hitVec.x;
            this.posY = mop.hitVec.y;
            this.posZ = mop.hitVec.z;
            this.handleHealthUpdate((byte)17);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void handleHealthUpdate(byte b) {
      if (b == 17 && this.level.isClientSide) {
         for (int i = 0; i < 8; i++) {
            SHParticlesClient.spawnParticleClient(
               new EntityBreakingFX(this.level, this.getX(), this.getY(), this.getZ(), ModItems.rottenTomato), 16.0
            );
         }
      }

      super.handleHealthUpdate(b);
   }
}
