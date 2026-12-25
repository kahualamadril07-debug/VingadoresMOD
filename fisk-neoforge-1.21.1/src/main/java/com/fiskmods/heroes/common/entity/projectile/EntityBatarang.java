package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityBatarang (1.7.10): extends EntityProjectile (hierarquia fiel). Comportamento na fase 3. */
public class EntityBatarang extends EntityProjectile {
   public EntityBatarang(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
