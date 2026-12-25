package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;

/**
 * Port fiel de DamageSourceSH (1.7.10): fonte de dano base do mod — prefixo original "fiskheroes." preservado.
 * 1.21.1: DamageType virou registry (holder obrigatório); placeholder vanilla fiel-adaptado até o
 * datapack damage_types do mod (fase 7) — os tipos estendidos do mod continuam em ExtendedDamage.
 */
public class DamageSourceSH extends DamageSource implements IExtendedDamage<DamageSourceSH> {
   private final ExtendedDamage extendedDamage = new ExtendedDamage();

   public DamageSourceSH(String s) {
      super(DamageSourceSH.holder());
   }

   // fiel-adaptado: holder do DamageType (placeholder MAGIC vanilla; real via datapack na fase 7)
   static Holder<DamageType> holder() {
      return Holder.direct(new DamageType("fiskheroes", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.0F));
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }
}
