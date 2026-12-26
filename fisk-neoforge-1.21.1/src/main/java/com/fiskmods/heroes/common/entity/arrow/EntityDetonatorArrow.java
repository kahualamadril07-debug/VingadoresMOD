package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityDetonatorArrow (1.7.10): flecha detonadora — timers fiéis (usados pelo renderizador); comportamento no lote entity. */
public class EntityDetonatorArrow extends EntityTrickArrow {
   public float grappleTimer;
   public float prevGrappleTimer;

   public EntityDetonatorArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
