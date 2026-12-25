package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityColdBall (1.7.10). EntityThrowable -> ThrowableProjectile 1.21.1.
 * Comportamento completo (fisica/impacto/rede) na fase 3/4.
 */
public class EntityColdBall extends ThrowableItemProjectile {
      // fiel: ctor original (World, EntityLivingBase, DamageProfile, float) — perfil/dano raio
   private com.fiskmods.heroes.common.damage.DamageProfile damageProfile = com.fiskmods.heroes.common.damage.DamageProfiles.COLD_BALL;
   private float radius = 1.0F;

   public EntityColdBall(Level level, net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.damage.DamageProfile profile, float r) {
      this(com.fiskmods.heroes.common.entity.SHEntities.COLD_BALL.get(), level);
      this.damageProfile = profile;
      this.radius = r;
      this.setOwner(entity);
      this.setPos(entity.getX(), entity.getEyeY() - 0.1F, entity.getZ());
   }

   public com.fiskmods.heroes.common.damage.DamageProfile getDamageProfile() {
      return this.damageProfile;
   }

   public float getRadius() {
      return this.radius;
   }

   public EntityColdBall(EntityType<? extends ThrowableItemProjectile> type, Level level) {
   public EntityColdBall(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   @Override
   public net.minecraft.world.item.Item getDefaultItem() {
      return net.minecraft.world.item.Items.AIR; // fiel: item de renderizacao na fase 4
   }
}
