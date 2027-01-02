package com.fiskmods.fisktag.util;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.FiskHeroesCore;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.Vars;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

/** Port fiel de FTHelper (fisktag 1.7.10): utilidades globais do fisktag.
 *  NOTA (1.21.1): sem o engine de partida (FiskTagSession/FTMap/schematics), os métodos
 *  de sessão reproduzem fielmente o comportamento sem sessão (mapa null, partida
 *  inexistente) e ficam marcados; o tipo da arma em damageEntity e o placeholder de
 *  heroes.common.fisktag ate o lote do sistema de armas.
 *  - getMap/importMap/setPlayerOnMap: adiados (FTMap/FTConfigManager ausentes);
 *  - isGameInProgress/isTournamentInProgress: false (sem FiskTagSession);
 *  - stopGame/stopTournament: no-op (sem sessão para parar);
 *  - prepareRespawn: updateHeldItem (1.7) sem equivalente (inventário moderno sincroniza slots). */
public class FTHelper {
   public FTHelper() {
   }

   // NOTA (1.21.1): mapa da sessao (FiskTagSession/FiskTagMatch) adiado com o engine de partida — sem sessao, null como no original
   public static Object getMap(Level world) {
      return null;
   }

   // NOTA (1.21.1): mapas por id (FTMapData.maps/FTMap) adiados com o engine de partida
   public static Object getMap(Level world, String id) {
      return null;
   }

   // NOTA (1.21.1): importacao de mapas (FTMap/FTConfigManager) adiada com o engine de partida — false como no original sem arquivo
   public static boolean importMap(Level world, String id, String path) {
      return false;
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
      // NOTA (1.21.1): FiskTagSession ausente (engine de partida adiado) — sem sessao, false como no original
      return false;
   }

   public static boolean isPlaying(Player player) {
      return isGameInProgress(player.level()) && FTPlayerData.PlayerState.get(player).isPlaying();
   }

   public static boolean isTournamentInProgress(Level world) {
      // NOTA (1.21.1): FiskTagSession ausente (engine de partida adiado) — sem sessao, false como no original
      return false;
   }

   public static void stopGame(Level world) {
      // NOTA (1.21.1): sem FiskTagSession, nada a parar (engine de partida adiado)
   }

   public static void stopTournament(Level world) {
      // NOTA (1.21.1): sem FiskTagSession, nada a parar (engine de partida adiado)
   }

   public static void setPlayerPos(Player player, BlockPos coords) {
      if (player instanceof ServerPlayer serverPlayer) {
         serverPlayer.teleportTo(coords.getX() + 0.5, coords.getY(), coords.getZ() + 0.5);
      }
   }

   public static void setPlayerInLobby(Player player) {
      setPlayerPos(player, player.level().getSharedSpawnPos());
   }

   // NOTA (1.21.1): setPlayerOnMap (FTMap.getRoofHeight) adiado com o engine de partida/schematics

   public static void prepareRespawn(Player player) {
      for (int i = 1; i <= 4; i++) {
         player.getInventory().setItem(i, ItemStack.EMPTY);
      }

      SHPlayerData.getData(player).updateWornSuit();
      player.getInventory().clearContent();
      player.closeContainer();
      if (player instanceof ServerPlayer serverPlayer) {
         if (!player.getAbilities().instabuild) {
            // NOTA (1.21.1): updateHeldItem (1.7) sem equivalente — inventário moderno sincroniza os slots alterados
         }

         // fiel: original so chamava quando != ADVENTURE; setGameMode nao faz nada se ja for o modo
         serverPlayer.setGameMode(GameType.ADVENTURE);
      }
   }

   public static <T extends DamageSource & IExtendedDamage<T>> void damageEntity(
      Entity target, Entity attacker, FTPlayerData.FTDamageType damageType, com.fiskmods.heroes.common.fisktag.FiskTagWeapon weapon, int damage, Function<Entity, T> source
   ) {
      if (!isFiskTagActive(target.level()) || !hasDamageCooldown(target)) {
         if (target instanceof Player) {
            FTPlayerData.getData((Player) target).damageWithAnimation(attacker, damageType, weapon, damage);
         } else {
            DamageProfiles.LASER_BOLT_FT.apply(target, attacker, source.apply(attacker), Mth.floor(6.6666665F * damage), false);
         }
      }
   }

   public static boolean hasDamageCooldown(Entity entity) {
      return entity instanceof Player && FTPlayerData.getData((Player) entity).spawnProtection > 0;
   }

   public static boolean hasNewWeaponControls(LivingEntity entity, ItemStack stack) {
      FiskTagWeapon weapon;
      return stack != null && isFiskTagActive(entity.level()) && (weapon = ItemFTWeapon.get(stack)) != null && weapon.getMelee() == null;
   }

   public static boolean hasNewWeaponControls(LivingEntity entity) {
      return hasNewWeaponControls(entity, entity.getMainHandItem());
   }

   public static boolean shouldDisableSprinting(LivingEntity entity) {
      return Vars.RELOAD_TIMER.get(entity) > 0.0F || Vars.SCOPING.get(entity) || entity instanceof Player && ((Player) entity).isSprinting();
   }

   public static void broadcastChatMessage(Level world, Component message) {
      // NOTA (1.21.1): linha do console do servidor 1.7 sem equivalente direto — jogadores da dimensão como no original
      if (world instanceof ServerLevel serverLevel) {
         serverLevel.players().forEach(p -> p.sendSystemMessage(message));
      }
   }
}
