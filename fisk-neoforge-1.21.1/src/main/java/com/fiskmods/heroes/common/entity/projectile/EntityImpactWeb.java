// Port fiel de EntityImpactWeb (1.7.10): teia de impacto (base AbstractEntityWeb).
package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityImpactWeb extends AbstractEntityWeb {
   public EntityImpactWeb(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
