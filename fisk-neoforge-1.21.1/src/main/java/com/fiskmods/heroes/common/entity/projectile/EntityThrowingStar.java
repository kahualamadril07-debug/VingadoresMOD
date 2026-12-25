package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityThrowingStar (1.7.10): extends EntityBatarang (hierarquia fiel). */
public class EntityThrowingStar extends EntityBatarang {
   public EntityThrowingStar(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
