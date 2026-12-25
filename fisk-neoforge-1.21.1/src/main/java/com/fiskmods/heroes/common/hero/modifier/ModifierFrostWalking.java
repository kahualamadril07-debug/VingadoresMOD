package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;

/** Port fiel de ModifierFrostWalking (1.7.10): caminhar sobre água (Iceman) — lógica original integral. */
public class ModifierFrostWalking extends Modifier {
   public ModifierFrostWalking() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && !entity.level().isClientSide() && entity.onGround() && !entity.isInWater()) {
         int x = Mth.floor(entity.getX());
         int y = Mth.floor(entity.getY() + 0.5) - 1;
         int z = Mth.floor(entity.getZ());
         int r = Mth.floor(entry.get(PowerProperty.RADIUS));

         for (int x1 = -r; x1 <= r; x1++) {
            for (int z1 = -r; z1 <= r; z1++) {
               if (entity.distanceToSqr(x + x1 + 0.5, entity.getY(), z + z1 + 0.5) <= r * r) {
                  var block = entity.level().getBlockState(new net.minecraft.core.BlockPos(x + x1, y, z + z1)).getBlock();
                  if (block == Blocks.WATER || block == ModBlocks.frostedIce) {
                     entity.level().setBlock(new net.minecraft.core.BlockPos(x + x1, y, z + z1),
                        ModBlocks.frostedIce.defaultBlockState(), 2); // fiel: func_147465_d(..., 0, 2)
                  }
               }
            }
         }
      }
   }
}
