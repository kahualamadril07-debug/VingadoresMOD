package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.game.SpawnLocation;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.util.FiskMath;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class GamemodeJohnWick extends Gamemode {
   public GamemodeJohnWick(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public FiskTagMatch.Result onUpdateMatch(ServerFiskTagMatch match, World world, int redScore, int blueScore) {
      return redScore > 0 && blueScore > 0 ? FiskTagMatch.Result.CONTINUE : FiskTagMatch.Result.STOP;
   }

   @Override
   public SpawnLocation selectSpawnLocation(ServerFiskTagMatch match, EntityPlayer player, ScoreTeam team, FiskTagMatch.MatchState state) {
      if (state == FiskTagMatch.MatchState.UNKNOWN && team.getSize(player.field_70170_p, match) <= 1) {
         List<EntityPlayer> enemies = team.swap().getMembers(player.field_70170_p);
         return (SpawnLocation)FiskMath.getWeighted(
               player.func_70681_au(),
               Stream.of(SpawnTeam.TEAMS)
                  .flatMap(t -> match.getMap().getSpawns(t).stream())
                  .map(spawn -> Pair.of(spawn, enemies.stream().collect(Collectors.averagingDouble(spawn::distanceToSq))))
                  .collect(Collectors.toList()),
               Pair::getValue
            )
            .getKey();
      } else {
         return super.selectSpawnLocation(match, player, team, state);
      }
   }
}
