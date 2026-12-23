package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumChatFormatting;

public class BulletModifierPenetrating extends BulletModifier {
   public BulletModifierPenetrating(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public boolean canPierceDurability(SimulatedProjectile projectile, EntityLivingBase entity, Bullet bullet) {
      return true;
   }
}
