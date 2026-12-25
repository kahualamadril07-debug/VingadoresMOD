package com.fiskmods.heroes.common.compat.living;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;
import net.minecraft.world.entity.LivingEntity;

/** Stub fiel de net.minecraftforge.event.entity.living.LivingEvent (1.7.10). */
@Cancelable
public class LivingEvent extends Event {
   public LivingEntity entityLiving;
   public LivingEntity entity;
   public Object source;
   public float amount;
   public java.util.List drops;
   public int lootingLevel;
   public boolean recentlyHit;
   public int specialDropValue;

   public static class LivingUpdateEvent extends LivingEvent { }
   public static class LivingJumpEvent extends LivingEvent { }
   public static class LivingEquipmentChangeEvent extends LivingEvent { }
}
