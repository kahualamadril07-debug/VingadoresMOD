package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

public class ModifierEterniumWeakness extends Modifier {
   public ModifierEterniumWeakness() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && !entity.field_70170_p.field_72995_K && entity.field_70173_aa % 10 == 0) {
         boolean flag = false;
         if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)entity;

            for (ItemStack stack : player.field_71071_by.field_70462_a) {
               if (stack != null && SHHelper.isPoisonEternium(stack.func_77973_b())) {
                  flag = true;
                  break;
               }
            }
         }

         float radius;
         if (!flag && (radius = entry.get(PowerProperty.RADIUS)) > 0.0F) {
            AxisAlignedBB aabb = entity.field_70121_D.func_72314_b(radius, radius, radius);
            int minX = MathHelper.func_76128_c(aabb.field_72340_a);
            int maxX = MathHelper.func_76128_c(aabb.field_72336_d + 1.0);
            int minY = MathHelper.func_76128_c(aabb.field_72338_b);
            int maxY = MathHelper.func_76128_c(aabb.field_72337_e + 1.0);
            int minZ = MathHelper.func_76128_c(aabb.field_72339_c);
            int maxZ = MathHelper.func_76128_c(aabb.field_72334_f + 1.0);
            if (entity.field_70170_p.func_72904_c(minX, minY, minZ, maxX, maxY, maxZ)) {
               for (int x = minX; x < maxX; x++) {
                  for (int y = minY; y < maxY; y++) {
                     for (int z = minZ; z < maxZ; z++) {
                        Block block = entity.field_70170_p.func_147439_a(x, y, z);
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
