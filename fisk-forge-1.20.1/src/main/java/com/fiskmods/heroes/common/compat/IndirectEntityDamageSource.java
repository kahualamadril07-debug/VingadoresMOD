package com.fiskmods.heroes.common.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Fiel a net.minecraft.util.EntityDamageSourceIndirect (1.7.10) — removido no 1.20.1. */
public class IndirectEntityDamageSource extends EntityDamageSource {
   private final Entity indirectEntity;

   public IndirectEntityDamageSource(String type, Entity source, Entity indirect) {
      super(type, source);
      this.indirectEntity = indirect;
   }

   public Entity getTrueSource() {
      return this.indirectEntity;
   }

   public Entity getImmediateSource() {
      return this.indirectEntity;
   }

   public Entity getEntity() {
      return this.damageSourceEntity;
   }

   public String getDeathMessage(LivingEntity victim) {
      return "death.attack." + this.type;
   }
}
