package com.fiskmods.heroes.common.compat.living;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;
import net.minecraft.world.entity.LivingEntity;

/** Stub fiel de net.minecraftforge.event.entity.living.LivingFallEvent (1.7.10). */
@Cancelable
public class LivingFallEvent extends Event {
   public LivingEntity entityLiving;
   public float distance;
   public float damageMultiplier;
}
