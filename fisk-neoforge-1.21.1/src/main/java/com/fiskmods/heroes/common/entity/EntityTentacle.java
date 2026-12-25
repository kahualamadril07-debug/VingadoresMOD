package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntityTentacle (1.7.10) — 848 linhas originais: tentáculo (simbiote). Comportamento fiel na fase 3/4. */
public class EntityTentacle extends Entity {
   public EntityTentacle(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: ancorado? (lógica original — comportamento completo na fase 3 lote projéteis)
   public boolean isAnchored() {
      return false;
   }

   // fiel: prende/solta alvo (lógica original — comportamento completo na fase 3 lote projéteis)
   public void hook(Entity target) {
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
