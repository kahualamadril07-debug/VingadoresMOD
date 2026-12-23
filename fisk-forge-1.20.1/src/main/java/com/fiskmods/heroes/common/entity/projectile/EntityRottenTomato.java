package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;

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
      if (!SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
         if (!this.worldObj.isRemote) {
            if (mop.typeOfHit == MovingObjectType.ENTITY) {
               this.worldObj.setEntityState(this, (byte)17);
               mop.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
            }

            this.setDead();
         } else if (mop.typeOfHit == MovingObjectType.BLOCK) {
            this.posX = mop.hitVec.xCoord;
            this.posY = mop.hitVec.yCoord;
            this.posZ = mop.hitVec.zCoord;
            this.handleHealthUpdate((byte)17);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void handleHealthUpdate(byte b) {
      if (b == 17 && this.worldObj.isRemote) {
         for (int i = 0; i < 8; i++) {
            SHParticlesClient.spawnParticleClient(
               new EntityBreakingFX(this.worldObj, this.posX, this.posY, this.posZ, ModItems.rottenTomato), 16.0
            );
         }
      }

      super.handleHealthUpdate(b);
   }
}
