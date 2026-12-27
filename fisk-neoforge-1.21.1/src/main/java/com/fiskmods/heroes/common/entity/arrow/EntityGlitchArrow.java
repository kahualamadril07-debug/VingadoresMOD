// Port fiel de EntityGlitchArrow (1.7.10): flecha glitch — atravessa blocos (sem colisão de bloco).
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class EntityGlitchArrow extends EntityTrickArrow implements INonSolid {
   public EntityGlitchArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
      this.noPhysics = true;
   }

   @Override
   protected void onImpactBlock(BlockHitResult mop) {
   }
}
