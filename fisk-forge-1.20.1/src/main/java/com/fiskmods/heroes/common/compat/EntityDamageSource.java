package com.fiskmods.heroes.common.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

/** Fiel a net.minecraft.util.EntityDamageSource (1.7.10) — removido no 1.20.1. */
public class EntityDamageSource extends DamageSource {
   protected Entity damageSourceEntity;
   protected boolean isThornsDamage = false;

   public EntityDamageSource(String type, Entity entity) {
      super(type);
      this.damageSourceEntity = entity;
   }

   public Entity getEntity() {
      return this.damageSourceEntity;
   }

   public Entity getTrueSource() {
      return this.damageSourceEntity;
   }

   public EntityDamageSource setThornsDamage() {
      this.isThornsDamage = true;
      return this;
   }

   public boolean isThornsDamage() {
      return this.isThornsDamage;
   }

   public String getDeathMessage(LivingEntity victim) {
      return "death.attack." + this.type;
   }
}
