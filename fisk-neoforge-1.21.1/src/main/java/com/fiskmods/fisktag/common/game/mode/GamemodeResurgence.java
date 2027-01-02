package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.EliminationMap;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de GamemodeResurgence (fisktag 1.7.10): eliminados ressuscitam ao logout/morte do matador. */
public class GamemodeResurgence extends Gamemode {
   public GamemodeResurgence(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public void onPlayerLoggedIn(FiskTagSession session, FiskTagMatch match, Player player) {
      match.getEliminations().get(player).clear();
      match.getEliminations().markDirty();
   }

   @Override
   public void onPlayerLoggedOut(FiskTagSession session, FiskTagMatch match, Player player) {
      this.clearAndRespawnAll(session, match, player);
      match.getEliminations().markDirty();
   }

   public void clearAndRespawnAll(FiskTagSession session, FiskTagMatch match, Player player) {
      Collection<EliminationMap.Elimination> c = match.getEliminations().get(player);
      List<EliminationMap.Elimination> list = new ArrayList<>(c);
      c.clear();

      for (EliminationMap.Elimination e : list) {
         Player p = e.get(player.level());
         FTPlayerData data = FTPlayerData.getData(p);
         if (data.lastTeam != null) {
            data.setState(FTPlayerData.PlayerState.PLAYING);
            data.lastTeam.join(p);
            data.lastTeam = null;
            session.respawn(p, FiskTagMatch.MatchState.UNKNOWN);
         }
      }
   }

   @Override
   public void onPlayerDeath(
      FiskTagSession session, FiskTagMatch match, Player player, LivingEntity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
      if (attacker != null && !attacker.isOnSameTeam(player)) {
         FTPlayerData.getData(player).lastTeam = ScoreTeam.get(player);
         match.getEliminations().put(attacker, player);
      }

      this.clearAndRespawnAll(session, match, player);
      match.getEliminations().markDirty();
   }

   @Override
   public FiskTagMatch.RespawnResult onPlayerRespawn(
      ServerFiskTagMatch match, Player player, AtomicReference<ScoreTeam> team, FiskTagMatch.MatchState state
   ) {
      return state != FiskTagMatch.MatchState.START && match.getEliminations().isEliminated(player) && match.getEliminations().get(player).isEmpty()
         ? FiskTagMatch.RespawnResult.SPECTATE
         : FiskTagMatch.RespawnResult.NONE;
   }
}
