package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de AbstractEntityWeb (1.7.10): base das teias (StickyWeb/ImpactWeb/RapidWeb/RicochetWeb fieis). */
public abstract class AbstractEntityWeb extends EntityProjectile implements IPiercingProjectile, IButtonActivator {
   protected AbstractEntityWeb(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   // fiel: teias perfuram durabilidade (original: return true)
   @Override
   public boolean canPierceDurability(net.minecraft.world.entity.LivingEntity entity) {
      return true;
   }
}
