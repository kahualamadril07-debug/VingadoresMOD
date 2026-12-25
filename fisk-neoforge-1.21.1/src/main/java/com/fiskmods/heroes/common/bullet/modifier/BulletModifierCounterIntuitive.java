package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import net.minecraft.ChatFormatting;

/** Port fiel de BulletModifierCounterIntuitive (1.7.10): dano maior em balas lentas. */
public class BulletModifierCounterIntuitive extends BulletModifier {
   public BulletModifierCounterIntuitive(ChatFormatting color) {
      super(color);
   }

   @Override
   public float calculateDamage(Bullet bullet, float damage) {
      return damage * (1.0F - 1.0F * (bullet.getSpeed() - 1.0F));
   }
}
