package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

/** Port fiel de ModifierEterniumWeakness (1.7.10): fraqueza a eternium — lógica original integral. */
public class ModifierEterniumWeakness extends Modifier {
   public ModifierEterniumWeakness() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && !entity.level().isClientSide() && entity.tickCount % 10 == 0) {
         boolean flag = false;
         if (entity instanceof Player player) {
            for (ItemStack stack : player.getInventory().items) {
               if (!stack.isEmpty() && SHHelper.isPoisonEternium(stack.getItem())) {
                  flag = true;
                  break;
               }
            }
         }

         float radius;
         if (!flag && (radius = entry.get(PowerProperty.RADIUS)) > 0.0F) {
            AABB aabb = entity.getBoundingBox().inflate(radius, radius, radius);
            int minX = Mth.floor(aabb.minX);
            int maxX = Mth.floor(aabb.maxX + 1.0);
            int minY = Mth.floor(aabb.minY);
            int maxY = Mth.floor(aabb.maxY + 1.0);
            int minZ = Mth.floor(aabb.minZ);
            int maxZ = Mth.floor(aabb.maxZ + 1.0);
            if (entity.level().hasChunksAt(minX, minZ, maxX, maxZ)) {
               for (int x = minX; x < maxX && !flag; x++) {
                  for (int y = minY; y < maxY && !flag; y++) {
                     for (int z = minZ; z < maxZ && !flag; z++) {
                        Block block = entity.level().getBlockState(new BlockPos(x, y, z)).getBlock();
                        if (SHHelper.isPoisonEternium(block)) {
                           flag = true;
                        }
                     }
                  }
               }
            }
         }

         if (flag) {
            int duration = entry.get(PowerProperty.DURATION);
            if (duration > 0) {
               if (!StatEffect.has(entity, StatEffect.ETERNIUM_WEAKNESS)) {
                  entry.dispatchSoundAtEntity(entity, SoundTrigger.INFLICT);
               }

               StatEffect.add(entity, StatEffect.ETERNIUM_WEAKNESS, duration, 0);
            }
         }
      }
   }
}
