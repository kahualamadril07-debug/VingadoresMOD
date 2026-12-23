package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityBoxingGloveArrow extends EntityTrickArrow {
   public EntityBoxingGloveArrow(World world) {
      super(world);
   }

   public EntityBoxingGloveArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityBoxingGloveArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityBoxingGloveArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected float getGravityVelocity() {
      return (this.getArrowId() == 0 ? ArrowTypeManager.NORMAL : ArrowTypeManager.BOXING_GLOVE).getGravityFactor();
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      float dmg = super.calculateDamage(entityHit);
      if (this.getArrowId() == 0) {
         dmg /= ArrowTypeManager.BOXING_GLOVE.getDamageMultiplier();
         dmg *= ArrowTypeManager.NORMAL.getDamageMultiplier();
      }

      return dmg;
   }

   @Override
   protected void handlePostDamageEffects(EntityLivingBase entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (this.getArrowId() > 0) {
         int k = 2;
         if (k > 0) {
            float velocity = MathHelper.func_76133_a(
               this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
            );
            if (velocity > 0.0F) {
               double knockback = k * 0.6F / velocity;
               entityHit.func_70024_g(this.field_70159_w * knockback, this.field_70181_x * knockback, this.field_70179_y * knockback);
            }
         }
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (this.getArrowId() == 0) {
         super.onImpactEntity(mop);
      } else {
         if (mop.field_72308_g != null) {
            this.field_70250_c = this.getShooter();
            float dmg = this.calculateDamage(mop.field_72308_g);
            if (dmg > 0.0F) {
               if (this.isBurningInternal() && this.canTargetEntity(mop.field_72308_g)) {
                  SHHelper.ignite(mop.field_72308_g, 5);
               }

               if (mop.field_72308_g.func_70097_a(this.getDamageSource(mop.field_72308_g), dmg)) {
                  if (mop.field_72308_g instanceof EntityLivingBase) {
                     this.handlePostDamageEffects((EntityLivingBase)mop.field_72308_g);
                     if (this.field_70250_c instanceof EntityPlayerMP && mop.field_72308_g != this.field_70250_c && mop.field_72308_g instanceof EntityPlayer) {
                        ((EntityPlayerMP)this.field_70250_c).field_71135_a.func_147359_a(new S2BPacketChangeGameState(6, 0.0F));
                     }
                  }

                  this.func_85030_a("random.bowhit", 1.0F, 1.2F / (this.field_70146_Z.nextFloat() * 0.2F + 0.9F));
               }
            }
         }

         this.field_70159_w *= -0.1F;
         this.field_70181_x *= -0.1F;
         this.field_70179_y *= -0.1F;
         this.field_70177_z += 180.0F;
         this.field_70126_B += 180.0F;
         this.field_70257_an = 0;
         this.setArrowId(0);
         this.func_70239_b(0.0);
         this.func_70240_a(0);
         this.func_70243_d(false);
      }
   }
}
