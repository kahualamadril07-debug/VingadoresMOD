package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;

/** Port fiel de JSTeam (1.7.10): accessor JS de time (scoreboard). */
@Accessor
public class JSTeam {
   public static final JSTeam NULL = new JSTeam.Null();
   private final PlayerTeam team;

   private JSTeam(PlayerTeam team) {
      this.team = team;
   }

   public static JSTeam wrap(Team team) {
      return team instanceof PlayerTeam ? new JSTeam((PlayerTeam) team) : NULL;
   }

   @Accessor.ParamNames("team")
   @Accessor.Desc("Checks if this team is the same as the one specified.")
   public boolean matches(JSTeam t) {
      return this.team.getName().equals(t.team.getName());
   }

   @Accessor.Desc("Checks if this team is actually a real team that exists in the world.")
   public boolean exists() {
      return true;
   }

   @Accessor.Desc("Gets the registered name of this team.")
   public String name() {
      return this.team.getName();
   }

   @Accessor.Desc("Gets the display name of this team.")
   public String displayName() {
      // NOTA (1.21.1): getFormattedName(Component) decora o componente com prefixo/sufixo do time
      return this.team.getFormattedName(Component.literal(this.team.getName())).getString();
   }

   @Accessor.Desc("Checks whether entities on this same team can damage each other.")
   public boolean allowsFriendlyFire() {
      return this.team.isAllowFriendlyFire();
   }

   @Accessor.Desc("Checks whether entities on this same team can see each other when invisibe.")
   public boolean canSeeFriendlyInvisibles() {
      return this.team.canSeeFriendlyInvisibles();
   }

   @Accessor.ParamNames("text")
   @Accessor.Desc("Formats the given text with this team's color and formatting, if any.")
   public String formatText(String s) {
      return this.team.getFormattedName(Component.literal(s)).getString();
   }

   private static class Null extends JSTeam {
      public Null() {
         super(null);
      }

      @Override
      public boolean matches(JSTeam t) {
         return t == this;
      }

      @Override
      public boolean exists() {
         return false;
      }

      @Override
      public String name() {
         return "null";
      }

      @Override
      public String displayName() {
         return "null";
      }

      @Override
      public boolean allowsFriendlyFire() {
         return true;
      }

      @Override
      public boolean canSeeFriendlyInvisibles() {
         return false;
      }

      @Override
      public String formatText(String s) {
         return s;
      }
   }
}
