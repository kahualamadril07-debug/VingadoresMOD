package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

/** Port fiel de AbstractEntityCastEffect (1.7.10): efeitos conjurados (Earthquake/EnergyBlast/GravityWave fieis).
 *  NOTA (1.21.1): o caster do spawn-data 1.7 (writeSpawnData/readSpawnData) vira o dado sincronizado
 *  CASTER_ID definido aqui na base (o ctor completo das subclasses chama syncCasterEntity);
 *  shouldRenderInPass(1) original sem equivalente (passes de render morreram — controle no renderer, assets F6). */
public abstract class AbstractEntityCastEffect extends AbstractEntityEffect {
   private static final EntityDataAccessor<Integer> CASTER_ID = SynchedEntityData.defineId(AbstractEntityCastEffect.class, EntityDataSerializers.INT);

   // fiel: quem conjurou o efeito (original: public EntityLivingBase casterEntity)
   public LivingEntity casterEntity;

   protected AbstractEntityCastEffect(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(CASTER_ID, -1);
   }

   // fiel: writeSpawnData da base 1.7 (id do caster) — grava o dado sincronizado
   protected final void syncCasterEntity() {
      if (this.casterEntity != null) {
         this.entityData.set(CASTER_ID, this.casterEntity.getId());
      }
   }

   // fiel: readSpawnData da base 1.7 — resolve o caster pelo id sincronizado (lado cliente)
   protected final void resolveCasterEntity() {
      if (this.casterEntity == null && this.entityData.get(CASTER_ID) >= 0) {
         LivingEntity resolved = this.resolveLivingById(this.entityData.get(CASTER_ID));
         if (resolved != null) {
            this.casterEntity = resolved;
         }
      }
   }

   protected final LivingEntity resolveLivingById(int id) {
      if (this.level() == null) {
         return null;
      }

      for (LivingEntity entity : this.level().getEntities(EntityTypeTest.forClass(LivingEntity.class), new AABB(-3.0E7, -2048.0, -3.0E7, 3.0E7, 2048.0, 3.0E7), e -> e.getId() == id)) {
         return entity;
      }

      return null;
   }
}
