package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import net.minecraft.util.EnumChatFormatting;

public class BulletModifierStabilizing extends BulletModifier {
   public BulletModifierStabilizing(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public float calculateAccuracy(Bullet bullet, float accuracy) {
      return accuracy * (1.0F + 1.0F * (bullet.getSpeed() - 1.0F));
   }
}
