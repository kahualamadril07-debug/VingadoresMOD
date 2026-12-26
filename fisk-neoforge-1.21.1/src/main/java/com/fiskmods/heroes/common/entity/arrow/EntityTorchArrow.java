package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityTorchArrow (1.7.10): flecha EntityTorchArrow — comportamento completo no lote entity. */
public class EntityTorchArrow extends EntityTrickArrow {
   public EntityTorchArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
