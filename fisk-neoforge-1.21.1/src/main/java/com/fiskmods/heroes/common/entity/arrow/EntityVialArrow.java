package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityVialArrow (1.7.10): flecha EntityVialArrow — comportamento completo no lote entity. */
public class EntityVialArrow extends EntityTrickArrow {
   public EntityVialArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
