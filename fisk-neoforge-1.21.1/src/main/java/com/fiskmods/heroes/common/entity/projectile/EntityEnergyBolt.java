package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityEnergyBolt (1.7.10). EntityThrowable -> ThrowableProjectile 1.21.1.
 * Comportamento completo (fisica/impacto/rede) na fase 3/4.
 */
public class EntityEnergyBolt extends ThrowableItemProjectile {
      // fiel: campos originais do laser bolt (scoped = dano de escopo; shooterSuit = iteracao do traje)
   public boolean scoped;
   public com.fiskmods.heroes.common.hero.HeroIteration shooterSuit;
   private com.fiskmods.heroes.common.damage.DamageProfile damageProfile;
   private boolean explosive;

   public EntityEnergyBolt(Level level, net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.damage.DamageProfile profile,
         com.fiskmods.heroes.common.hero.HeroIteration iter, boolean scopeDamage) {
      this(com.fiskmods.heroes.common.entity.SHEntities.ENERGY_BOLT.get(), level);
      this.noPhysics = true;
      this.damageProfile = profile;
      this.shooterSuit = iter;
      this.setOwner(entity);
      float f1 = com.fiskmods.heroes.common.data.var.Vars.SCOPE_TIMER.get(entity);
      if (scopeDamage && f1 > 0.0F) {
         this.scoped = true;
      }

      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 1.0F);
   }

   public com.fiskmods.heroes.common.damage.DamageProfile getDamageProfile() {
      return this.damageProfile;
   }

   public void setExplosive(boolean explosive) {
      this.explosive = explosive;
   }

   public boolean isExplosive() {
      return this.explosive;
   }

   public EntityEnergyBolt(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   @Override
   public net.minecraft.world.item.Item getDefaultItem() {
      return net.minecraft.world.item.Items.AIR; // fiel: item de renderizacao na fase 4
   }
}
