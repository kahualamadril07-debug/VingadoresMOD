package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class BulletModifierDense extends BulletModifier {
   public BulletModifierDense(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public float calculateDamage(Bullet bullet, float damage) {
      return damage * (1.0F + 1.0F * (bullet.getSpeed() - 1.0F));
   }
}
