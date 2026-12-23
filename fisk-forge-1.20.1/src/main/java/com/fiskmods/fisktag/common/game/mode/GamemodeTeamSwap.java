package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.world.level.entity.player.Player;

public class GamemodeTeamSwap extends Gamemode {
   public GamemodeTeamSwap(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public FiskTagMatch.RespawnResult onPlayerRespawn(
      ServerFiskTagMatch match, Player player, AtomicReference<ScoreTeam> team, FiskTagMatch.MatchState state
   ) {
      if (state == FiskTagMatch.MatchState.UNKNOWN) {
         team.getAndUpdate(t -> {
            t.swap().join(player);
            return t.swap();
         });
      }

      return FiskTagMatch.RespawnResult.NONE;
   }
}
