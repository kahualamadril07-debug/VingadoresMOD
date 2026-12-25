package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.world.sfx.DwarfStarExplosion;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de BulletModifierExplode (1.7.10): explosão de anã estrela no impacto. */
public class BulletModifierExplode extends BulletModifier {
   public BulletModifierExplode(ChatFormatting color) {
      super(color);
   }

   @Override
   public void onImpact(Level world, Entity shooter, Entity target, Vec3 hitVec, Vec3 direction, BlockPos pos, int sideHit, boolean successful) {
      if (!world.isClientSide()) {
         DwarfStarExplosion.execute(world, shooter, hitVec.x, hitVec.y, hitVec.z, 6.0F);
      }
   }
}
