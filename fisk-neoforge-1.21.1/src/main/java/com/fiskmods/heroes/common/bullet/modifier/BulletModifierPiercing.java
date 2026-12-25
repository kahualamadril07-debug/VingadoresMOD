package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import net.minecraft.ChatFormatting;

/** Port fiel de BulletModifierPiercing (1.7.10): perfura múltiplas entidades. */
public class BulletModifierPiercing extends BulletModifier {
   public BulletModifierPiercing(ChatFormatting color) {
      super(color);
   }

   @Override
   public boolean canPierceMultiple(Bullet bullet) {
      return true;
   }
}
