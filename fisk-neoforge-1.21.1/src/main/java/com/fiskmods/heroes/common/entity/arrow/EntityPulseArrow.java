package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityPulseArrow (1.7.10): flecha EntityPulseArrow — comportamento completo no lote entity. */
public class EntityPulseArrow extends EntityTrickArrow {
   public EntityPulseArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
