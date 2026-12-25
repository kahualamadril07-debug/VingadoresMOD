package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.event.entity.EntityJoinWorldEvent (1.7.10). */
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

@Cancelable
public class EntityJoinWorldEvent extends Event {
   public Entity entity;
   public Level world;
}
