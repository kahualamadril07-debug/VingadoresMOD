package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityFireBlast (1.7.10). EntityThrowable -> ThrowableProjectile 1.21.1.
 * Comportamento completo (fisica/impacto/rede) na fase 3/4.
 */
public class EntityFireBlast extends ThrowableItemProjectile {
      // fiel: ctor original (World, EntityLivingBase, DamageProfile, float radius)
   private com.fiskmods.heroes.common.damage.DamageProfile damageProfile = com.fiskmods.heroes.common.damage.DamageProfiles.FIREBALL;
   private float blastRadius = 1.0F;

   public EntityFireBlast(Level level, net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.damage.DamageProfile profile, float radius) {
      this(com.fiskmods.heroes.common.entity.SHEntities.FIRE_BLAST.get(), level);
      this.damageProfile = profile;
      this.blastRadius = radius;
      this.setOwner(entity);
      this.setPos(entity.getX(), entity.getEyeY() - 0.1F, entity.getZ());
   }

   public com.fiskmods.heroes.common.damage.DamageProfile getDamageProfile() {
      return this.damageProfile;
   }

   public float getBlastRadius() {
      return this.blastRadius;
   }

   public EntityFireBlast(EntityType<? extends ThrowableItemProjectile> type, Level level) {
   public EntityFireBlast(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   @Override
   public net.minecraft.world.item.Item getDefaultItem() {
      return net.minecraft.world.item.Items.AIR; // fiel: item de renderizacao na fase 4
   }
}
