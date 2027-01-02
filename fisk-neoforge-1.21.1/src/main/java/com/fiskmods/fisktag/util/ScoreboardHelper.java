package com.fiskmods.fisktag.util;

import java.util.ArrayList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;

/** Port fiel de ScoreboardHelper (fisktag 1.7.10): helpers de times do scoreboard vanilla.
 *  NOTA (1.21.1): ScorePlayerTeam vira PlayerTeam; a remoção de todos os times itera a lista. */
public class ScoreboardHelper {
   public ScoreboardHelper() {
   }

   public static PlayerTeam getTeam(Level world, String name) {
      return world.getScoreboard().getPlayerTeam(name);
   }

   public static boolean removeFromTeams(Level world, String name) {
      boolean removed = false;
      for (PlayerTeam team : new ArrayList<>(world.getScoreboard().getPlayerTeams(name))) {
         removed |= world.getScoreboard().removePlayerFromTeam(name, team);
      }

      return removed;
   }

   public static boolean removeFromTeams(LivingEntity entity) {
      return removeFromTeams(entity.level(), entity.getName().getString());
   }
}
