package com.fiskmods.heroes.common.compat.living;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;
import net.minecraft.world.entity.LivingEntity;

/** Stub fiel de net.minecraftforge.event.entity.living.LivingAttackEvent (1.7.10). */
@Cancelable
public class LivingAttackEvent extends Event {
   public LivingEntity entityLiving;
   public LivingEntity entity;
   public Object source;
   public int amount;
   public float amount;
   public java.util.List drops;
   public int lootingLevel;
   public boolean recentlyHit;
   public int specialDropValue;
}
