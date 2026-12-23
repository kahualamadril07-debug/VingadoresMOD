package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.game.SpawnLocation;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.util.FiskMath;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.entity.player.EntityPlayer;

public class GamemodeFFA extends Gamemode {
   public GamemodeFFA(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public boolean isTeamBased() {
      return false;
   }

   @Override
   public SpawnLocation selectSpawnLocation(ServerFiskTagMatch match, EntityPlayer player, ScoreTeam team, FiskTagMatch.MatchState state) {
      if (player.field_70170_p.field_73010_i.size() < 2) {
         return super.selectSpawnLocation(match, player, team, state);
      }

      List<SpawnLocation> spawns = match.getMap().getSpawns(SpawnTeam.NEUTRAL);
      List<EntityPlayer> enemies = new ArrayList<>();
      enemies.addAll(player.field_70170_p.field_73010_i);
      enemies.remove(player);
      if (spawns.isEmpty()) {
         spawns = match.getMap().getSpawns(SpawnTeam.RED);
      }

      return (SpawnLocation)FiskMath.getWeighted(
            player.func_70681_au(),
            spawns.stream()
               .map(spawn -> Pair.of(spawn, enemies.stream().collect(Collectors.averagingDouble(spawn::distanceToSq))))
               .collect(Collectors.toList()),
            Pair::getValue
         )
         .getKey();
   }

   @Override
   public ScoreEvent getScoreEvent(ScoreEvent.ScoreReason reason) {
      switch (reason) {
         case VICTORY:
            return ScoreEvent.VICTORY_SOLO;
         default:
            return super.getScoreEvent(reason);
      }
   }
}
