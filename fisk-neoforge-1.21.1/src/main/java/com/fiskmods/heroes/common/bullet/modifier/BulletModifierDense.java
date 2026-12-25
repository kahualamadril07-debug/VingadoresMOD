package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import net.minecraft.ChatFormatting;

/** Port fiel de BulletModifierDense (1.7.10): dano pela velocidade. */
public class BulletModifierDense extends BulletModifier {
   public BulletModifierDense(ChatFormatting color) {
      super(color);
   }

   @Override
   public float calculateDamage(Bullet bullet, float damage) {
      return damage * (1.0F + 1.0F * (bullet.getSpeed() - 1.0F));
   }
}
