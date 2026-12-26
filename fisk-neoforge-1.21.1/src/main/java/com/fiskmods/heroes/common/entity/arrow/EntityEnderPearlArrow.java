package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityEnderPearlArrow (1.7.10): flecha EntityEnderPearlArrow — comportamento completo no lote entity. */
public class EntityEnderPearlArrow extends EntityTrickArrow {
   public EntityEnderPearlArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
