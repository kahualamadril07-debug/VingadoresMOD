package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.common.world.TeleporterMoon;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.WorldServer;

public class ModifierTeleportation extends Modifier {
   public ModifierTeleportation() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         int delay = Vars.TELEPORT_DELAY.get(entity) & 255;
         SHHelper.incr(Vars.TELEPORT_TIMER, entity, 5.0F, delay > 0);
         if (delay > 0) {
            delay--;
            if (Vars.TELEPORT_DELAY.set(entity, (byte)delay).success() && delay == 0 && !entity.field_70170_p.field_72995_K) {
               DimensionalCoords coords = Vars.TELEPORT_DEST.get(entity);
               if (coords != null) {
                  if (entity.func_70115_ae()) {
                     entity.func_70078_a(null);
                  }

                  int id = Vars.GRABBED_BY.get(entity);
                  Entity grabber;
                  if (id > -1 && (grabber = entity.field_70170_p.func_73045_a(id)) != null) {
                     Vars.GRAB_ID.set(grabber, -1).sync();
                     Vars.GRABBED_BY.set(entity, -1).sync();
                  }

                  Vars.TELEPORT_DEST.set(entity, null);
                  if (coords.dimension != entity.field_71093_bK && entity instanceof EntityPlayerMP) {
                     EntityPlayerMP playerMP = (EntityPlayerMP)entity;
                     if (entity.field_71093_bK == ModDimensions.MOON_ID) {
                        WorldServer world = playerMP.field_71133_b.func_71218_a(0);
                        ChunkCoordinates spawn = playerMP.getBedLocation(0);
                        if (spawn != null) {
                           spawn = EntityPlayer.func_71056_a(world, spawn, true);
                        }

                        if (spawn == null) {
                           spawn = world.func_72861_E();
                        }

                        if (spawn != null) {
                           playerMP.field_71133_b.func_71203_ab().transferPlayerToDimension(playerMP, 0, new TeleporterMoon(world));
                           playerMP.field_71135_a.func_147364_a(spawn.field_71574_a + 0.5, spawn.field_71572_b + 0.5, spawn.field_71573_c + 0.5, 0.0F, 0.0F);
                        }
                     } else {
                        playerMP.field_71133_b
                           .func_71203_ab()
                           .transferPlayerToDimension(
                              playerMP, ModDimensions.MOON_ID, new TeleporterMoon(playerMP.field_71133_b.func_71218_a(ModDimensions.MOON_ID))
                           );
                        playerMP.func_71029_a(SHAchievements.MOON);
                     }
                  } else {
                     Block block = entity.field_70170_p.func_147439_a(coords.field_71574_a, coords.field_71572_b - 1, coords.field_71573_c);
                     AxisAlignedBB aabb = block.func_149668_a(entity.field_70170_p, coords.field_71574_a, coords.field_71572_b - 1, coords.field_71573_c);
                     entity.func_70634_a(coords.field_71574_a + 0.5, aabb == null ? coords.field_71572_b - 1 : aabb.field_72337_e, coords.field_71573_c + 0.5);
                     entity.field_70143_R = 0.0F;
                  }
               }
            }
         }
      }
   }
}
