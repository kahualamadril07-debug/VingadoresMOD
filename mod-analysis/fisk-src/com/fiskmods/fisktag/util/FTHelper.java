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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings.GameType;

public class FTHelper {
   public FTHelper() {
   }

   public static FTMap getMap(World world) {
      return FiskTagSession.get(world).map(FiskTagSession::getMatch).map(FiskTagMatch::getMap).orElse(null);
   }

   public static FTMap getMap(World world, String id) {
      return FTMapData.get(world).maps.get(id);
   }

   public static boolean importMap(World world, String id, String path) {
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
         data.func_76185_a();
         return true;
      } else {
         return false;
      }
   }

   public static List<String> getMapZipNames(World world) {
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

   public static boolean isFiskTagActive(World world) {
      return FTMapData.get(world).isActive();
   }

   public static boolean isGameInProgress(World world) {
      return FiskTagSession.get(world).map(FiskTagSession::getMatch).isPresent();
   }

   public static boolean isPlaying(EntityPlayer player) {
      return isGameInProgress(player.field_70170_p) && FTPlayerData.PlayerState.get(player).isPlaying();
   }

   public static boolean isTournamentInProgress(World world) {
      return FiskTagSession.get(world).map(FiskTagSession::getTournament).isPresent();
   }

   public static void stopGame(World world) {
      FiskTagSession.get(world).ifPresent(t -> t.stopGame(world));
   }

   public static void stopTournament(World world) {
      FiskTagSession.get(world).ifPresent(t -> t.stopTournament(world));
   }

   public static void setPlayerPos(EntityPlayer player, ChunkCoordinates coords) {
      if (player instanceof EntityPlayerMP) {
         EntityPlayerMP playermp = (EntityPlayerMP)player;
         playermp.field_71135_a
            .func_147364_a(coords.field_71574_a + 0.5, coords.field_71572_b, coords.field_71573_c + 0.5, player.field_70177_z, player.field_70125_A);
      }
   }

   public static void setPlayerInLobby(EntityPlayer player) {
      setPlayerPos(player, player.field_70170_p.func_72861_E());
   }

   public static void setPlayerOnMap(EntityPlayer player, FTMap map) {
      ChunkCoordinates coords = new ChunkCoordinates(FTMapData.get(player.field_70170_p).mapCoords);
      coords.field_71572_b = coords.field_71572_b + map.getRoofHeight();
      setPlayerPos(player, coords);
   }

   public static void prepareRespawn(EntityPlayer player) {
      for (int i = 1; i <= 4; i++) {
         player.func_70062_b(i, null);
      }

      SHPlayerData.getData(player).updateWornSuit();
      player.field_71071_by.func_146027_a(null, -1);
      player.field_71069_bz.func_75142_b();
      if (player instanceof EntityPlayerMP) {
         EntityPlayerMP playermp = (EntityPlayerMP)player;
         if (!player.field_71075_bZ.field_75098_d) {
            playermp.func_71113_k();
         }

         if (playermp.field_71134_c.func_73081_b() != GameType.ADVENTURE) {
            player.func_71033_a(GameType.ADVENTURE);
         }
      }
   }

   public static <T extends DamageSource & IExtendedDamage<T>> void damageEntity(
      Entity target, Entity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon, int damage, Function<Entity, T> source
   ) {
      if (!isFiskTagActive(target.field_70170_p) || !hasDamageCooldown(target)) {
         if (target instanceof EntityPlayer) {
            FTPlayerData.getData((EntityPlayer)target).damageWithAnimation(attacker, damageType, weapon, damage);
         } else {
            DamageProfiles.LASER_BOLT_FT.apply(target, attacker, source.apply(attacker), MathHelper.func_76123_f(6.6666665F * damage), false);
         }
      }
   }

   public static boolean hasDamageCooldown(Entity entity) {
      return entity instanceof EntityPlayer && FTPlayerData.getData((EntityPlayer)entity).spawnProtection > 0;
   }

   public static boolean hasNewWeaponControls(EntityLivingBase entity, ItemStack stack) {
      FiskTagWeapon weapon;
      return stack != null && isFiskTagActive(entity.field_70170_p) && (weapon = ItemFTWeapon.get(stack)) != null && weapon.getMelee() == null;
   }

   public static boolean hasNewWeaponControls(EntityLivingBase entity) {
      return hasNewWeaponControls(entity, entity.func_70694_bm());
   }

   public static boolean shouldDisableSprinting(EntityLivingBase entity) {
      return Vars.RELOAD_TIMER.get(entity) > 0.0F || Vars.SCOPING.get(entity) || entity instanceof EntityPlayer && ((EntityPlayer)entity).func_71039_bw();
   }

   public static void broadcastChatMessage(World world, IChatComponent message) {
      MinecraftServer.func_71276_C().func_145747_a(message);
      MinecraftServer.func_71276_C().func_71203_ab().func_148537_a(new S02PacketChat(message, true), world.field_73011_w.field_76574_g);
   }
}
