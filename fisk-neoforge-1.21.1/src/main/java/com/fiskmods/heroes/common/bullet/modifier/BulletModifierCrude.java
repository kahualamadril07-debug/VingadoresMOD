package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import net.minecraft.ChatFormatting;

/** Port fiel de BulletModifierCrude (1.7.10): dano pela imprecisão. */
public class BulletModifierCrude extends BulletModifier {
   public BulletModifierCrude(ChatFormatting color) {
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
