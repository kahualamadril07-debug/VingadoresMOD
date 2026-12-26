// Port fiel do original 1.7.10 (Fase 5g) - evento de remocao de entidade.
package com.fiskmods.heroes.common.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityEvent;

public class EntityRemovedEvent extends EntityEvent {
   public final Level world;

   public EntityRemovedEvent(Level world, Entity entity) {
      super(entity);
      this.world = world;
   }
}
