package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityExplPufferfArrow (1.7.10): flecha EntityExplPufferfArrow — comportamento completo no lote entity. */
public class EntityExplPufferfArrow extends EntityPufferfishArrow {
   public EntityExplPufferfArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
