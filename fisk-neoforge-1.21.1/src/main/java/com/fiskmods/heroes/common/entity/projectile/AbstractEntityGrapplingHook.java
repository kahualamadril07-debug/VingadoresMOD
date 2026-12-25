package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de AbstractEntityGrapplingHook (1.7.10): base do gancho (GrapplingHook/GrapplingPair/WebRope fieis). */
public abstract class AbstractEntityGrapplingHook extends EntityProjectile {
   protected AbstractEntityGrapplingHook(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
