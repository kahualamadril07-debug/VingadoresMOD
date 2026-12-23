package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.world.sfx.DwarfStarExplosion;
import net.minecraft.world.level.entity.Entity;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class BulletModifierExplode extends BulletModifier {
   public BulletModifierExplode(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public void onImpact(Level world, Entity shooter, Entity target, Vec3 hitVec, Vec3 direction, BlockPos pos, int sideHit, boolean successful) {
      if (!world.isRemote) {
         DwarfStarExplosion.execute(world, shooter, hitVec.xCoord, hitVec.yCoord, hitVec.zCoord, 6.0F);
      }
   }
}
