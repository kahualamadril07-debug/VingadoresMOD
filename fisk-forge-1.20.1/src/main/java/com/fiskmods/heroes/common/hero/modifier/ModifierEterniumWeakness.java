package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;

public class ModifierEterniumWeakness extends Modifier {
   public ModifierEterniumWeakness() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && !entity.worldObj.isRemote && entity.ticksExisted % 10 == 0) {
         boolean flag = false;
         if (entity instanceof Player) {
            Player player = (Player)entity;

            for (ItemStack stack : player.inventory.mainInventory) {
               if (stack != null && SHHelper.isPoisonEternium(stack.getItem())) {
                  flag = true;
                  break;
               }
            }
         }

         float radius;
         if (!flag && (radius = entry.get(PowerProperty.RADIUS)) > 0.0F) {
            AABB aabb = entity.boundingBox.expand(radius, radius, radius);
            int minX = Mth.floor_double(aabb.minX);
            int maxX = Mth.floor_double(aabb.maxX + 1.0);
            int minY = Mth.floor_double(aabb.minY);
            int maxY = Mth.floor_double(aabb.maxY + 1.0);
            int minZ = Mth.floor_double(aabb.minZ);
            int maxZ = Mth.floor_double(aabb.maxZ + 1.0);
            if (entity.worldObj.checkChunksExist(minX, minY, minZ, maxX, maxY, maxZ)) {
               for (int x = minX; x < maxX; x++) {
                  for (int y = minY; y < maxY; y++) {
                     for (int z = minZ; z < maxZ; z++) {
                        Block block = entity.worldObj.getBlock(x, y, z);
                        if (SHHelper.isPoisonEternium(block)) {
                           flag = true;
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (flag) {
            int duration = entry.get(PowerProperty.DURATION);
            if (duration > 0) {
               if (!StatusEffect.has(entity, StatEffect.ETERNIUM_WEAKNESS)) {
                  entry.dispatchSoundAtEntity(entity, SoundTrigger.INFLICT);
               }

               StatusEffect.add(entity, StatEffect.ETERNIUM_WEAKNESS, duration, 0);
            }
         }
      }
   }
}
