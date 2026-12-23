package com.fiskmods.fisktag.util;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.world.World;

public class ScoreboardHelper {
   public ScoreboardHelper() {
   }

   public static ScorePlayerTeam getTeam(World world, String name) {
      return world.func_96441_U().func_96509_i(name);
   }

   public static boolean removeFromTeams(World world, String name) {
      return world.func_96441_U().func_96524_g(name);
   }

   public static boolean removeFromTeams(EntityLivingBase entity) {
      return removeFromTeams(entity.field_70170_p, entity.func_70005_c_());
   }
}
