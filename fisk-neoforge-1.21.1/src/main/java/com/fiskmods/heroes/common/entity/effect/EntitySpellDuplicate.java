package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntitySpellDuplicate (1.7.10) — 366 linhas originais: duplicata magica. */
public class EntitySpellDuplicate extends Entity {
   public EntitySpellDuplicate(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados definidos no comportamento completo (fase 3)
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }
}
