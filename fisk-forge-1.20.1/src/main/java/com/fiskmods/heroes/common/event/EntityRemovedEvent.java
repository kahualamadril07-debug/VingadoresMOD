package com.fiskmods.heroes.common.event;

import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.level.Level;
import net.minecraftforge.event.entity.EntityEvent;

public class EntityRemovedEvent extends EntityEvent {
   public final Level world;

   public EntityRemovedEvent(Level world, Entity entity) {
      super(entity);
      this.world = world;
   }
}
