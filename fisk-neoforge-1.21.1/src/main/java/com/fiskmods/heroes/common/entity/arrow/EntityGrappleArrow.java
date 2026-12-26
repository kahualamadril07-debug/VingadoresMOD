package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityGrappleArrow (1.7.10): flecha gancho — comportamento
 * completo no lote entity. DW19 byte cableCut e fireSpread fiéis (usados
 * pelo renderizador de cabo).
 */
public class EntityGrappleArrow extends EntityTrickArrow {
   private static final EntityDataAccessor<Byte> CABLE_CUT = SynchedEntityData.defineId(EntityGrappleArrow.class, EntityDataSerializers.BYTE);

   public float fireSpread;

   public EntityGrappleArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(CABLE_CUT, (byte)0);
   }

   public boolean getIsCableCut() {
      return this.entityData.get(CABLE_CUT) > 0;
   }

   public void setIsCableCut(boolean flag) {
      this.entityData.set(CABLE_CUT, (byte)(flag ? 1 : 0));
   }
}
