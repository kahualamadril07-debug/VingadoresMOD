// Port fiel de EntityRapidWeb (1.7.10): teia rápida (stray maior).
package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityRapidWeb extends AbstractEntityWeb {
   public EntityRapidWeb(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public float getStrayFactor() {
      return 0.75F;
   }
}
