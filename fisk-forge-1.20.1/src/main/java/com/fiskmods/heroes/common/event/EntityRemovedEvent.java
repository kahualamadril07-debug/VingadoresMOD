package com.fiskmods.heroes.common.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.EntityEvent;

public class EntityRemovedEvent extends EntityEvent {
   public final Level world;

   public EntityRemovedEvent(Level world, Entity entity) {
      super(entity);
      this.world = world;
   }
}
