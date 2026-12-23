package com.fiskmods.fisktag.util;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTConfigManager;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.FiskHeroesCore;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.Vars;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.S02PacketChat;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.WorldSettings.GameType;

public class FTHelper {
   public FTHelper() {
   }

   public static FTMap getMap(Level world) {
      return FiskTagSession.get(world).map(FiskTagSession::getMatch).map(FiskTagMatch::getMap).orElse(null);
   }

   public static FTMap getMap(Level world, String id) {
      return FTMapData.get(world).maps.get(id);
   }

   public static boolean importMap(Level world, String id, String path) {
      File file = new File(FiskHeroesCore.getSaveDir(), path);
      if (file.exists()) {
         FTMapData data = FTMapData.get(world);

         FTMap map;
         try {
            map = FTConfigManager.readMap(new FileInputStream(file), id);
         } catch (IOException e) {
            e.printStackTrace();
            return false;
         }

         data.maps.put(id, map);
         data.markDirty();
         return true;
      } else {
         return false;
      }
   }

   public static List<String> getMapZipNames(Level world) {
      File dir = new File(FiskHeroesCore.getSaveDir(), "fisktag");
      List<String> list = new ArrayList<>();
      if (!dir.exists()) {
         dir.mkdirs();
      }

      String suffix = ".zip";
      File[] files = dir.listFiles((f, sx) -> sx.endsWith(suffix));
      if (files != null) {
         for (File file : files) {
            String s = file.getName();
            list.add(s.substring(0, s.length() - suffix.length()));
         }
      }

      return list;
   }

   public static boolean isFiskTagActive(Level world) {
      return FTMapData.get(world).isActive();
   }

   public static boolean isGameInProgress(Level world) {
      return FiskTagSession.get(world).map(FiskTagSession::getMatch).isPresent();
   }

   public static boolean isPlaying(Player player) {
      return isGameInProgress(player.worldObj) && FTPlayerData.PlayerState.get(player).isPlaying();
   }

   public static boolean isTournamentInProgress(Level world) {
      return FiskTagSession.get(world).map(FiskTagSession::getTournament).isPresent();
   }

   public static void stopGame(Level world) {
      FiskTagSession.get(world).ifPresent(t -> t.stopGame(world));
   }

   public static void stopTournament(Level world) {
      FiskTagSession.get(world).ifPresent(t -> t.stopTournament(world));
   }

   public static void setPlayerPos(Player player, ChunkCoordinates coords) {
      if (player instanceof ServerPlayer) {
         ServerPlayer playermp = (ServerPlayer)player;
         playermp.playerNetServerHandler
            .setPlayerLocation(coords.posX + 0.5, coords.posY, coords.posZ + 0.5, player.rotationYaw, player.rotationPitch);
      }
   }

   public static void setPlayerInLobby(Player player) {
      setPlayerPos(player, player.worldObj.getSpawnPoint());
   }

   public static void setPlayerOnMap(Player player, FTMap map) {
      ChunkCoordinates coords = new ChunkCoordinates(FTMapData.get(player.worldObj).mapCoords);
      coords.posY = coords.posY + map.getRoofHeight();
      setPlayerPos(player, coords);
   }

   public static void prepareRespawn(Player player) {
      for (int i = 1; i <= 4; i++) {
         player.setCurrentItemOrArmor(i, null);
      }

      SHPlayerData.getData(player).updateWornSuit();
      player.inventory.clearInventory(null, -1);
      player.inventoryContainer.detectAndSendChanges();
      if (player instanceof ServerPlayer) {
         ServerPlayer playermp = (ServerPlayer)player;
         if (!player.capabilities.isCreativeMode) {
            playermp.updateHeldItem();
         }

         if (playermp.theItemInWorldManager.getGameType() != GameType.ADVENTURE) {
            player.setGameType(GameType.ADVENTURE);
         }
      }
   }

   public static <T extends DamageSource & IExtendedDamage<T>> void damageEntity(
      Entity target, Entity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon, int damage, Function<Entity, T> source
   ) {
      if (!isFiskTagActive(target.worldObj) || !hasDamageCooldown(target)) {
         if (target instanceof Player) {
            FTPlayerData.getData((Player)target).damageWithAnimation(attacker, damageType, weapon, damage);
         } else {
            DamageProfiles.LASER_BOLT_FT.apply(target, attacker, source.apply(attacker), Mth.ceiling_float_int(6.6666665F * damage), false);
         }
      }
   }

   public static boolean hasDamageCooldown(Entity entity) {
      return entity instanceof Player && FTPlayerData.getData((Player)entity).spawnProtection > 0;
   }

   public static boolean hasNewWeaponControls(LivingEntity entity, ItemStack stack) {
      FiskTagWeapon weapon;
      return stack != null && isFiskTagActive(entity.worldObj) && (weapon = ItemFTWeapon.get(stack)) != null && weapon.getMelee() == null;
   }

   public static boolean hasNewWeaponControls(LivingEntity entity) {
      return hasNewWeaponControls(entity, entity.getHeldItem());
   }

   public static boolean shouldDisableSprinting(LivingEntity entity) {
      return Vars.RELOAD_TIMER.get(entity) > 0.0F || Vars.SCOPING.get(entity) || entity instanceof Player && ((Player)entity).isUsingItem();
   }

   public static void broadcastChatMessage(Level world, IChatComponent message) {
      MinecraftServer.getServer().addChatMessage(message);
      MinecraftServer.getServer().getConfigurationManager().sendPacketToAllPlayersInDimension(new S02PacketChat(message, true), world.provider.dimensionId);
   }
}
