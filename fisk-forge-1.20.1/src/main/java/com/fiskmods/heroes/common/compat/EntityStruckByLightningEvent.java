package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.event.entity.EntityStruckByLightningEvent (1.7.10). */
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;

public class EntityStruckByLightningEvent extends Event {
   public Entity entity;
   public LightningBolt lightning;
   public Level world;
}
