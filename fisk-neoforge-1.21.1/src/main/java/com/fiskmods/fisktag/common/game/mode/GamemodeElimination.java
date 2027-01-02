package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.world.entity.player.Player;

/** Port fiel de GamemodeElimination (fisktag 1.7.10): mortos viram espectadores; pontos de eliminação. */
public class GamemodeElimination extends Gamemode {
   public GamemodeElimination(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public FiskTagMatch.RespawnResult onPlayerRespawn(
      ServerFiskTagMatch match, Player player, AtomicReference<ScoreTeam> team, FiskTagMatch.MatchState state
   ) {
      return state != FiskTagMatch.MatchState.START ? FiskTagMatch.RespawnResult.SPECTATE : FiskTagMatch.RespawnResult.NONE;
   }

   @Override
   public ScoreEvent getScoreEvent(ScoreEvent.ScoreReason reason) {
      switch (reason) {
         case KILL:
            return ScoreEvent.ELIMINATION;
         case MELEE:
            return ScoreEvent.MELEE_ELIM;
         case FRIENDLY_FIRE:
            return ScoreEvent.FRIENDLY_FIRE_ELIM;
         case VICTORY:
            return ScoreEvent.VICTORY_ELIM;
         default:
            return null;
      }
   }
}
