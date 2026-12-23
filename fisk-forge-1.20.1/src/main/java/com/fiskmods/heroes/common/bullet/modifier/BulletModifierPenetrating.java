package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class BulletModifierPenetrating extends BulletModifier {
   public BulletModifierPenetrating(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public boolean canPierceDurability(SimulatedProjectile projectile, LivingEntity entity, Bullet bullet) {
      return true;
   }
}
