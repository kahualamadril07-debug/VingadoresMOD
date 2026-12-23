package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class BulletModifierCrude extends BulletModifier {
   public BulletModifierCrude(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public float calculateDamage(Bullet bullet, float damage) {
      return damage * (1.0F + 0.8F * (bullet.getCasing().accuracy - 1.0F));
   }

   @Override
   public float calculateAccuracy(Bullet bullet, float accuracy) {
      return 1.0F;
   }
}
