package com.fiskmods.fisktag.util;

import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.scores.ScorePlayerTeam;
import net.minecraft.world.level.level.Level;

public class ScoreboardHelper {
   public ScoreboardHelper() {
   }

   public static PlayerTeam getTeam(Level world, String name) {
      return world.getScoreboard().getPlayersTeam(name);
   }

   public static boolean removeFromTeams(Level world, String name) {
      return world.getScoreboard().removePlayerFromTeams(name);
   }

   public static boolean removeFromTeams(LivingEntity entity) {
      return removeFromTeams(entity.worldObj, entity.getCommandSenderName());
   }
}
