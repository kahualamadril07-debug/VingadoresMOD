package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.Entity;

/** Port fiel de EntityDamageSourceSH (1.7.10): fonte de dano por entidade do mod — 1.21.1: holder de DamageType. */
public class EntityDamageSourceSH extends EntityDamageSource implements IExtendedDamage<EntityDamageSourceSH> {
   private final ExtendedDamage extendedDamage = new ExtendedDamage();

   public EntityDamageSourceSH(String s, Entity entity) {
      super(DamageSourceSH.holder(), entity, entity);
      // fiel: "fiskheroes." + s (prefixo do mod preservado — mensagem via DamageType datapack na fase 7)
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }
}
