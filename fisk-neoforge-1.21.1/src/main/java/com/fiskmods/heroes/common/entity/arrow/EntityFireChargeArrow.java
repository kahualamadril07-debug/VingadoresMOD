package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityFireChargeArrow (1.7.10): flecha EntityFireChargeArrow — comportamento completo no lote entity. */
public class EntityFireChargeArrow extends EntityTrickArrow {
   public EntityFireChargeArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
