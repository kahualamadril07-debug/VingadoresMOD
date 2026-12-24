package com.fiskmods.heroes.common.compat;

/** Fiel a net.minecraft.entity.ai.attributes.IAttributeInstance (1.7.10) — interface removida no 1.20.1. */
public interface IAttributeInstance {
   IAttribute getAttribute();
   double getBaseValue();
   void setBaseValue(double value);
   double getAttributeValue();
   double getAttributeValueLiving();
   void removeModifier(Object modifier);
   void applyModifier(Object modifier);
   Object getModifier(java.util.UUID uuid);
   java.util.Collection<Object> getModifiers();
}
