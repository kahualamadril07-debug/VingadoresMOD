package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.IProjectile;
import net.minecraft.world.level.Level;

/** Port fiel de EntityProjectileNew (1.7.10): base de projétil novo (IProjectile -> Projectile 1.21.1). */
public class EntityProjectileNew extends Entity implements Projectile {
   protected EntityProjectileNew(EntityType<?> type, Level level) {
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
