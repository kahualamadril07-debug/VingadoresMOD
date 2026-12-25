package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de BulletModifierPenetrating (1.7.10): perfura durabilidade. */
public class BulletModifierPenetrating extends BulletModifier {
   public BulletModifierPenetrating(ChatFormatting color) {
      super(color);
   }

   @Override
   public boolean canPierceDurability(SimulatedProjectile projectile, LivingEntity entity, Bullet bullet) {
      return true;
   }
}
