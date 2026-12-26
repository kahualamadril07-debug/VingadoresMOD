package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityFireworkArrow (1.7.10): flecha EntityFireworkArrow — comportamento completo no lote entity. */
public class EntityFireworkArrow extends EntityTrickArrow {
   public EntityFireworkArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
