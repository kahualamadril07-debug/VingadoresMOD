package com.fiskmods.heroes.common.compat;

import net.minecraft.world.entity.LivingEntity;

/** Fiel a net.minecraft.entity.ai.attributes.IAttribute (1.7.10) — interface removida no 1.20.1. */
public interface IAttribute {
   String getAttributeName();
   double getDefaultValue();
   boolean getShouldWatch();
   IAttribute getParent();

   double clampValue(double value);
}
