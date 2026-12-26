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
   private static final net.minecraft.network.syncher.EntityDataAccessor<Byte> SIZE =
      net.minecraft.network.syncher.SynchedEntityData.defineId(EntityCreetle.class, net.minecraft.network.syncher.EntityDataSerializers.BYTE);

   public EntityCreetle(EntityType<? extends Monster> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SIZE, (byte)1);
   }

   // fiel: tamanho do creetle (datawatcher 13 no original)
   public int getSize() {
      return this.entityData.get(SIZE);
   }

   // fiel: define o tamanho (datawatcher + setSize 0.7x0.3 por unidade)
   // NOTA (fase 3): atributos de vida/velocidade por tamanho adiados com o EntityCreetle integral
   public void setSize(int size) {
      this.entityData.set(SIZE, (byte)size);
      com.fiskmods.heroes.util.SHReflection.setSize(this, 0.7F * size, 0.3F * size);
      this.setPos(this.getX(), this.getY(), this.getZ());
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
