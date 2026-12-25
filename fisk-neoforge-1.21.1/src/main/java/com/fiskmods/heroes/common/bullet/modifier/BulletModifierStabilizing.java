package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import net.minecraft.ChatFormatting;

/** Port fiel de BulletModifierStabilizing (1.7.10): precisão pela velocidade. */
public class BulletModifierStabilizing extends BulletModifier {
   public BulletModifierStabilizing(ChatFormatting color) {
      super(color);
   }

   @Override
   public float calculateAccuracy(Bullet bullet, float accuracy) {
      return accuracy * (1.0F + 1.0F * (bullet.getSpeed() - 1.0F));
   }
}
