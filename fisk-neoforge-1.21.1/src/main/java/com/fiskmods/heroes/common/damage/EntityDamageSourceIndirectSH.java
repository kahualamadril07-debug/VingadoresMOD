package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.world.damagesource.EntityDamageSourceIndirect;
import net.minecraft.world.entity.Entity;

/** Port fiel de EntityDamageSourceIndirectSH (1.7.10): fonte de dano indireta por entidade do mod — 1.21.1: holder. */
public class EntityDamageSourceIndirectSH extends EntityDamageSourceIndirect implements IExtendedDamage<EntityDamageSourceIndirectSH> {
   private final ExtendedDamage extendedDamage = new ExtendedDamage();

   public EntityDamageSourceIndirectSH(String s, Entity entity, Entity indirectEntity) {
      super(DamageSourceSH.holder(), entity, indirectEntity);
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }
}
