package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;

public class ModifierFrostWalking extends Modifier {
   public ModifierFrostWalking() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && !entity.field_70170_p.field_72995_K && entity.field_70122_E && !entity.func_70090_H()) {
         int x = MathHelper.func_76128_c(entity.field_70165_t);
         int y = MathHelper.func_76128_c(entity.field_70163_u + 0.5) - 1;
         int z = MathHelper.func_76128_c(entity.field_70161_v);
         int r = MathHelper.func_76141_d(entry.get(PowerProperty.RADIUS));

         for (int x1 = -r; x1 <= r; x1++) {
            for (int z1 = -r; z1 <= r; z1++) {
               if (entity.func_70011_f(x + x1 + 0.5, entity.field_70163_u, z + z1 + 0.5) <= r) {
                  Block block = entity.field_70170_p.func_147439_a(x + x1, y, z + z1);
                  if (block == Blocks.field_150355_j || block == ModBlocks.frostedIce) {
                     entity.field_70170_p.func_147465_d(x + x1, y, z + z1, ModBlocks.frostedIce, 0, 2);
                  }
               }
            }
         }
      }
   }
}
