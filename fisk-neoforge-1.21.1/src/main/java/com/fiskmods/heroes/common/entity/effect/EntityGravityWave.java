package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntityGravityWave (1.7.10): extends AbstractEntityCastEffect (hierarquia fiel). Comportamento na fase 3/4. */
public class EntityGravityWave extends AbstractEntityCastEffect {
   // fiéis: raio e lado do acerto originais (sincronizados via pacote de spawn
   // no original; a sincronização completa entra no lote de comportamento)
   public float radius;
   public int sideHit;

   public EntityGravityWave(EntityType<?> type, Level level) {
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
