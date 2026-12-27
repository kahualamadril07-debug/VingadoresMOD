// Port fiel de EntityExcessiveArrow (1.7.10): flecha excessiva — não pode ser aparada.
package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityExcessiveArrow extends EntityTrickArrow {
   public EntityExcessiveArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      return false;
   }
}
