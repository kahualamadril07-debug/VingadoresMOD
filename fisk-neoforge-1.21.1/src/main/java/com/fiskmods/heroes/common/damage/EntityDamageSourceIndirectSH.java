package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de EntityDamageSourceIndirectSH (1.7.10): fonte de dano indireta por entidade do mod.
 * 1.21.1: EntityDamageSourceIndirect removida — construída com entidades direta/indireta (semântica idêntica).
 */
public class EntityDamageSourceIndirectSH extends DamageSource implements IExtendedDamage<EntityDamageSourceIndirectSH> {
   private final ExtendedDamage extendedDamage = new ExtendedDamage();

   public EntityDamageSourceIndirectSH(String s, Entity entity, Entity indirectEntity) {
      super(DamageSourceSH.holder(), entity, indirectEntity);
   }

   public EntityDamageSourceIndirectSH(Holder<DamageType> type, String s, Entity entity, Entity indirectEntity) {
      super(type, entity, indirectEntity);
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }
}
