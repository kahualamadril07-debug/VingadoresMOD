package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityProjectile (1.7.10): base dos projéteis-bala (Batarang/ThrowingStar/AbstractEntityWeb fieis). */
public class EntityProjectile extends EntityTrickArrow {
   protected EntityProjectile(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
