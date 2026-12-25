package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityCactus (1.7.10) — 242 linhas originais: cacto vivo (fiel: extends
 * EntityGolem -> AbstractGolem 1.21.1). AI/comportamento na fase 3; cores do ovo 1348644/13949088 fiéis.
 * Chave de traducao original preservada: entity.fiskheroes.Cactus.name
 */
public class EntityCactus extends AbstractGolem implements INonBreathing {
   public EntityCactus(EntityType<? extends AbstractGolem> type, Level level) {
      super(type, level);
   }

   @Override
   protected net.minecraft.network.chat.Component getTypeName() {
      // fiel: entity.fiskheroes.Cactus.name
      return net.minecraft.network.chat.Component.translatable("entity.fiskheroes.Cactus.name");
   }
   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return net.minecraft.world.entity.monster.AbstractGolem.createMobAttributes();
   }
}
