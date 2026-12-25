package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityIllusionDrone (1.7.10) — 248 linhas originais. EntityFlying -> FlyingMob 1.21.1.
 * Chave de traducao original preservada: entity.fiskheroes.IllusionDrone.name
 */
public class EntityIllusionDrone extends FlyingMob implements INonBreathing {
   public EntityIllusionDrone(EntityType<? extends FlyingMob> type, Level level) {
      super(type, level);
   }

   @Override
   protected net.minecraft.network.chat.Component getTypeName() {
      // fiel: entity.fiskheroes.IllusionDrone.name
      return net.minecraft.network.chat.Component.translatable("entity.fiskheroes.IllusionDrone.name");
   }
}
