package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.common.world.TeleporterMoon;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.server.level.ServerLevel;

public class ModifierTeleportation extends Modifier {
   public ModifierTeleportation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         int delay = Vars.TELEPORT_DELAY.get(entity) & 255;
         SHHelper.incr(Vars.TELEPORT_TIMER, entity, 5.0F, delay > 0);
         if (delay > 0) {
            delay--;
            if (Vars.TELEPORT_DELAY.set(entity, (byte)delay).success() && delay == 0 && !entity.level.isClientSide) {
               DimensionalCoords coords = Vars.TELEPORT_DEST.get(entity);
               if (coords != null) {
                  if (entity.isRiding()) {
                     entity.mountEntity(null);
                  }

                  int id = Vars.GRABBED_BY.get(entity);
                  Entity grabber;
                  if (id > -1 && (grabber = entity.level.getEntityByID(id)) != null) {
                     Vars.GRAB_ID.set(grabber, -1).sync();
                     Vars.GRABBED_BY.set(entity, -1).sync();
                  }

                  Vars.TELEPORT_DEST.set(entity, null);
                  if (coords.dimension != entity.dimension && entity instanceof ServerPlayer) {
                     ServerPlayer playerMP = (ServerPlayer)entity;
                     if (entity.dimension == ModDimensions.MOON_ID) {
                        ServerLevel world = playerMP.mcServer.worldServerForDimension(0);
                        ChunkPosition spawn = playerMP.getBedLocation(0);
                        if (spawn != null) {
                           spawn = Player.verifyRespawnCoordinates(world, spawn, true);
                        }

                        if (spawn == null) {
                           spawn = world.getSpawnPoint();
                        }

                        if (spawn != null) {
                           playerMP.mcServer.getConfigurationManager().transferPlayerToDimension(playerMP, 0, new TeleporterMoon(world));
                           playerMP.playerNetServerHandler.setPlayerLocation(spawn.getX() + 0.5, spawn.getY() + 0.5, spawn.getZ() + 0.5, 0.0F, 0.0F);
                        }
                     } else {
                        playerMP.mcServer
                           .getConfigurationManager()
                           .transferPlayerToDimension(
                              playerMP, ModDimensions.MOON_ID, new TeleporterMoon(playerMP.mcServer.worldServerForDimension(ModDimensions.MOON_ID))
                           );
                        playerMP.triggerAchievement(SHAchievements.MOON);
                     }
                  } else {
                     Block block = entity.level.getBlockState(coords.getX(), coords.getY() - 1, coords.getZ());
                     AABB aabb = block.getCollisionShape(entity.level, coords.getX(), coords.getY() - 1, coords.getZ());
                     entity.teleportTo(coords.getX() + 0.5, aabb == null ? coords.getY() - 1 : aabb.maxY, coords.getZ() + 0.5);
                     entity.fallDistance = 0.0F;
                  }
               }
            }
         }
      }
   }
}
