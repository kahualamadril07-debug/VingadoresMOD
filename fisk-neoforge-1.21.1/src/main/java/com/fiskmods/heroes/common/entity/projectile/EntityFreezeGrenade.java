package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityFreezeGrenade (1.7.10). EntityThrowable -> ThrowableProjectile 1.21.1.
 * Comportamento completo (fisica/impacto/rede) na fase 3/4.
 */
public class EntityFreezeGrenade extends ThrowableItemProjectile {
   public EntityFreezeGrenade(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   @Override
   public net.minecraft.world.item.Item getDefaultItem() {
      return net.minecraft.world.item.Items.AIR; // fiel: item de renderizacao na fase 4
   }
}
