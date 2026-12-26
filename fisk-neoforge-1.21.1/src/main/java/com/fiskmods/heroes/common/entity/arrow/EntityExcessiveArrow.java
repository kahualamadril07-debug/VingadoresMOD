package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityExcessiveArrow (1.7.10): flecha EntityExcessiveArrow — comportamento completo no lote entity. */
public class EntityExcessiveArrow extends EntityTrickArrow {
   public EntityExcessiveArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
