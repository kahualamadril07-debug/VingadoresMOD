// Port fiel de EntityVibraniumArrow (1.7.10): flecha vibranium — perfura durabilidade.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityVibraniumArrow extends EntityTrickArrow implements IPiercingProjectile {
   public EntityVibraniumArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return true;
   }
}
