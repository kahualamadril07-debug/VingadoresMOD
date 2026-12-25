package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.event.entity.EntityEvent (1.7.10). */
import net.minecraft.world.entity.Entity;

public class EntityEvent extends Event {
   public Entity entity;

   public static class EntityConstructing extends EntityEvent { }
   public static class EntityEnteringWorld extends EntityEvent { }
}
