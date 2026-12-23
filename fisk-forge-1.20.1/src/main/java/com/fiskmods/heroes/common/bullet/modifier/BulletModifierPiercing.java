package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.compat.ChatFormatting;

public class BulletModifierPiercing extends BulletModifier {
   public BulletModifierPiercing(ChatFormatting color) {
      super(color);
   }

   @Override
   public boolean canPierceMultiple(Bullet bullet) {
      return true;
   }
}
