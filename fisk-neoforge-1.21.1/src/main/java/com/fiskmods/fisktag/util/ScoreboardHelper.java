package com.fiskmods.fisktag.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;

/** Port fiel de ScoreboardHelper (fisktag 1.7.10): helpers de times do scoreboard vanilla.
 *  NOTA (1.21.1): ScorePlayerTeam vira PlayerTeam; removePlayerFromTeam moderno e void (o boolean
 *  espelha o retorno do func_96524_g do 1.7 via getPlayerTeam). */
public class ScoreboardHelper {
   public ScoreboardHelper() {
   }

   public static PlayerTeam getTeam(Level world, String name) {
      return world.getScoreboard().getPlayerTeam(name);
   }

   public static boolean removeFromTeams(Level world, String name) {
      PlayerTeam team = world.getScoreboard().getPlayerTeam(name);
      if (team != null) {
         world.getScoreboard().removePlayerFromTeam(name, team);
         return true;
      }

      return false;
   }

   public static boolean removeFromTeams(LivingEntity entity) {
      return removeFromTeams(entity.level(), entity.getName().getString());
   }
}
