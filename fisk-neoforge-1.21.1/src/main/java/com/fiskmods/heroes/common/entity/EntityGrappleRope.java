package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntityGrappleRope (1.7.10): corda do gancho. */
public class EntityGrappleRope extends Entity {
   // fiéis: alvo/dono e cores da corda originais (comportamento completo no lote entidade)
   public net.minecraft.world.entity.LivingEntity entity;
   public net.minecraft.world.entity.player.Player player;
   public int primaryColor = 8349260;
   public int secondaryColor = 5916470;

   public EntityGrappleRope(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: ctor original (posicionado no alvo, metade da altura)
   public EntityGrappleRope(Level level, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.player.Player player) {
      this(com.fiskmods.heroes.common.entity.SHEntities.GRAPPLE_ROPE.get(), level);
      this.entity = entity;
      this.player = player;
      this.setPos(entity.getX(), entity.getY() + entity.getBbHeight() / 2.0F, entity.getZ());
      this.setYRot(entity.getYRot());
      this.setXRot(entity.getXRot());
   }

   // fiel: setColor original
   public EntityGrappleRope setColor(int primary, int secondary) {
      this.primaryColor = primary;
      this.secondaryColor = secondary;
      return this;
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
