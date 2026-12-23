package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.world.sfx.DwarfStarExplosion;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class BulletModifierExplode extends BulletModifier {
   public BulletModifierExplode(EnumChatFormatting color) {
      super(color);
   }

   @Override
   public void onImpact(World world, Entity shooter, Entity target, Vec3 hitVec, Vec3 direction, BlockPos pos, int sideHit, boolean successful) {
      if (!world.field_72995_K) {
         DwarfStarExplosion.execute(world, shooter, hitVec.field_72450_a, hitVec.field_72448_b, hitVec.field_72449_c, 6.0F);
      }
   }
}
