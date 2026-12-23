package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import net.minecraft.util.EnumChatFormatting;

public class BulletModifierPiercing extends BulletModifier {
   public BulletModifierPiercing(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public boolean canPierceMultiple(Bullet bullet) {
      return true;
   }
}
