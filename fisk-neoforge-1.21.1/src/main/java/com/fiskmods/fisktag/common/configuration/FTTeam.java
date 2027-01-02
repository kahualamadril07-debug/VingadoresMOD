package com.fiskmods.fisktag.common.configuration;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.network.chat.Component;

/** Port fiel de FTTeam (1.7.10). */
public class FTTeam {
   private final String unlocalizedName;
   public final FTTeam.TeamColor color;

   public FTTeam(String unlocalizedName, FTTeam.TeamColor color) {
      this.unlocalizedName = unlocalizedName;
      this.color = color;
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public int getUIColor() {
      return this.color.ui;
   }

   public int getAmmoColor() {
      return this.color.ammo;
   }

   public int getGameColor() {
      return this.color.game;
   }

   public static FTTeam read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      }

      String teamName = null;
      FTTeam.TeamColor color = FTTeam.TeamColor.DEFAULT;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("name") && in.peek() == JsonToken.STRING) {
               teamName = in.nextString();
               continue;
            }

            if (name.equals("color")) {
               color = FTTeam.TeamColor.read(in);
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return teamName != null && color != null ? new FTTeam(teamName, color) : null;
   }

   public static class TeamColor {
      public static final FTTeam.TeamColor DEFAULT = new FTTeam.TeamColor(-1);
      public final int ui;
      public final int ammo;
      public final int game;

      public TeamColor(int ui, int ammo, int game) {
         this.ui = ui;
         this.ammo = ammo;
         this.game = game;
      }

      public TeamColor(int color) {
         this(color, color, color);
      }

      public static FTTeam.TeamColor read(JsonReader in) throws IOException {
         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            return new FTTeam.TeamColor(JsonHelper.readInt(in, -1));
         }

         int ui = -1;
         int game = -1;
         Integer ammo = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("ui")) {
                  ui = JsonHelper.readInt(in, -1);
                  continue;
               }

               if (name.equals("ammo")) {
                  ammo = JsonHelper.readInt(in, -1);
                  continue;
               }

               if (name.equals("game")) {
                  game = JsonHelper.readInt(in, -1);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (ammo == null) {
            ammo = ui;
         }

         return new FTTeam.TeamColor(ui, ammo, game);
      }
   }
}
