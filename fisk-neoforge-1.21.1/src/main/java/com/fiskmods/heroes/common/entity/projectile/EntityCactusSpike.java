package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityCactusSpike (1.7.10). EntityThrowable -> ThrowableProjectile 1.21.1.
 * Comportamento completo (fisica/impacto/rede) na fase 3/4.
 */
public class EntityCactusSpike extends ThrowableItemProjectile {
      // fiel: ctor original (World, EntityLivingBase, DamageProfile)
   private com.fiskmods.heroes.common.damage.DamageProfile damageProfile;

   public EntityCactusSpike(Level level, net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.damage.DamageProfile profile) {
      this(com.fiskmods.heroes.common.entity.SHEntities.CACTUS_SPIKE.get(), level);
      this.damageProfile = profile;
      this.setOwner(entity);
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 1.0F);
   }

   public com.fiskmods.heroes.common.damage.DamageProfile getDamageProfile() {
      return this.damageProfile;
   }

   public EntityCactusSpike(EntityType<? extends ThrowableItemProjectile> type, Level level) {
   public EntityCactusSpike(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   @Override
   public net.minecraft.world.item.Item getDefaultItem() {
      return net.minecraft.world.item.Items.AIR; // fiel: item de renderizacao na fase 4
   }
}
