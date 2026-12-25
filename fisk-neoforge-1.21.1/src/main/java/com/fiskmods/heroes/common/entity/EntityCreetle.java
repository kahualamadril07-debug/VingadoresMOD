package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityCreetle (1.7.10) — 510 linhas originais: o monstro-tartaruga do mod.
 * EntityMob -> Monster 1.21.1. Comportamento/AI fiel na fase 3; cores do ovo 5915790/5159568 fiéis.
 * Chave de traducao original preservada: entity.fiskheroes.Creetle.name
 */
public class EntityCreetle extends Monster {
   public EntityCreetle(EntityType<? extends Monster> type, Level level) {
      super(type, level);
   }

   @Override
   protected net.minecraft.network.chat.Component getTypeName() {
      // fiel: entity.fiskheroes.Creetle.name
      return net.minecraft.network.chat.Component.translatable("entity.fiskheroes.Creetle.name");
   }
   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return net.minecraft.world.entity.monster.Monster.createMonsterAttributes();
   }
}
