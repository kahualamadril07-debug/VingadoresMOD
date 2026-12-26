package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityVineArrow (1.7.10): flecha vinha — DW20 byte snake fiel; comportamento no lote entity. */
public class EntityVineArrow extends EntityGrappleArrow {
   private static final EntityDataAccessor<Byte> SNAKE = SynchedEntityData.defineId(EntityVineArrow.class, EntityDataSerializers.BYTE);

   public EntityVineArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SNAKE, (byte)0);
   }

   public boolean getIsSnake() {
      return this.entityData.get(SNAKE) > 0;
   }

   public void setIsSnake(boolean flag) {
      this.entityData.set(SNAKE, (byte)(flag ? 1 : 0));
   }
}
