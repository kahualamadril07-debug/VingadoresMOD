package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityFireballArrow (1.7.10): flecha EntityFireballArrow — comportamento completo no lote entity. */
public class EntityFireballArrow extends EntityTrickArrow {
   public EntityFireballArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
