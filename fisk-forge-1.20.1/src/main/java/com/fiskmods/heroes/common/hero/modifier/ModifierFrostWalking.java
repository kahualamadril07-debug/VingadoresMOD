package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;

public class ModifierFrostWalking extends Modifier {
   public ModifierFrostWalking() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && !entity.worldObj.isRemote && entity.onGround && !entity.isInWater()) {
         int x = Mth.floor_double(entity.posX);
         int y = Mth.floor_double(entity.posY + 0.5) - 1;
         int z = Mth.floor_double(entity.posZ);
         int r = Mth.floor_float(entry.get(PowerProperty.RADIUS));

         for (int x1 = -r; x1 <= r; x1++) {
            for (int z1 = -r; z1 <= r; z1++) {
               if (entity.getDistance(x + x1 + 0.5, entity.posY, z + z1 + 0.5) <= r) {
                  Block block = entity.worldObj.getBlock(x + x1, y, z + z1);
                  if (block == Blocks.water || block == ModBlocks.frostedIce) {
                     entity.worldObj.setBlock(x + x1, y, z + z1, ModBlocks.frostedIce, 0, 2);
                  }
               }
            }
         }
      }
   }
}
