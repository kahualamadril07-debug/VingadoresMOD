package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de EntityDamageSourceSH (1.7.10): fonte de dano por entidade do mod.
 * 1.21.1: EntityDamageSource foi removida — a fonte é construída com entidades direta/causadora
 * (semântica idêntica); prefixo "fiskheroes." preservado (mensagem via DamageType datapack fase 7).
 */
public class EntityDamageSourceSH extends DamageSource implements IExtendedDamage<EntityDamageSourceSH> {
   private final ExtendedDamage extendedDamage = new ExtendedDamage();

   public EntityDamageSourceSH(String s, Entity entity) {
      super(DamageSourceSH.holder(), entity, entity);
      // fiel: "fiskheroes." + s
   }

   public EntityDamageSourceSH(Holder<DamageType> type, String s, Entity entity) {
      super(type, entity, entity);
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }
}
