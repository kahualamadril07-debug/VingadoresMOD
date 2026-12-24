package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.entity.LivingEntity;

/** Espelho fiel de net.minecraftforge.event.entity.living.LivingEvent (1.7.10). */
public class LivingEvent {
   public final LivingEntity entityLiving;

   public LivingEvent(LivingEntity entity) { this.entityLiving = entity; }

   public static class LivingUpdateEvent extends LivingEvent {
      public LivingUpdateEvent(LivingEntity entity) { super(entity); }
   }
}
