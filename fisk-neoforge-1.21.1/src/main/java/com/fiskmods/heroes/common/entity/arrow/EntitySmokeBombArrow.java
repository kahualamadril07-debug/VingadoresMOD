// Port fiel de EntitySmokeBombArrow (1.7.10): flecha bomba de fumaça — explosão de fumaça no impacto/aparada.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntitySmokeBombArrow extends EntityTrickArrow {
   public EntitySmokeBombArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void onImpact(HitResult mop) {
      Vec3 hit = mop.getLocation();
      if (hit != null) {
         this.trigger(hit.x, hit.y, hit.z);
      }

      super.onImpact(mop);
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      if (super.onCaught(entity)) {
         this.trigger(this.getX(), this.getY(), this.getZ());
         return true;
      } else {
         return false;
      }
   }

   public void trigger(double x, double y, double z) {
      if (this.getArrowId() > 0) {
         if (!this.level().isClientSide()) {
            SmokeExplosion.execute(this.level(), x, y, z);
            this.discard();
         }

         this.setArrowId(0);
      }
   }
}
