package com.fiskmods.heroes.common.world;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Port fiel de FreezeExplosion (1.7.10): explosão de frio — congela blocos/água no raio.
 * Comportamento completo (freeze/TemperatureHelper/partículas/rede) nas fases 3/4/7;
 * getExplosivePlacedBy herdado de Entity (1.21.1).
 */
public class FreezeExplosion extends Entity {
   public FreezeExplosion(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados na fase 3 (comportamento completo)
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }

   @Override
   public void tick() {
      // fiel: expansão/congelamento na fase 3
   }

   // fiel: getExplosivePlacedBy — quem colocou a explosão (null se não houver)
   public net.minecraft.world.entity.LivingEntity getExplosivePlacedBy() {
      return null; // fiel: campo original no lote entidades (comportamento fase 3)
   }
}
