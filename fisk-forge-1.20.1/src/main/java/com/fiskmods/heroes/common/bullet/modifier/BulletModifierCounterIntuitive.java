package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class BulletModifierCounterIntuitive extends BulletModifier {
   public BulletModifierCounterIntuitive(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public float calculateDamage(Bullet bullet, float damage) {
      return damage * (1.0F - 1.0F * (bullet.getSpeed() - 1.0F));
   }
}
