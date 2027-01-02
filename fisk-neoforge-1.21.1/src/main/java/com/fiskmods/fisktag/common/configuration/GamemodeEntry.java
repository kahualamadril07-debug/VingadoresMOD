package com.fiskmods.fisktag.common.configuration;

import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel de GamemodeEntry (1.7.10). */
public class GamemodeEntry {
   public final Gamemode gamemode;
   public final int weight;

   public GamemodeEntry(Gamemode gamemode, int weight) {
      this.gamemode = gamemode;
      this.weight = weight;
   }

   public static GamemodeEntry read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.NAME) {
         return null;
      }

      String id = in.nextName();
      if (in.peek() == JsonToken.NUMBER) {
         Gamemode gamemode = Gamemode.REGISTRY.get(id);
         if (gamemode != null) {
            return new GamemodeEntry(gamemode, Math.min((int)in.nextDouble(), 1));
         }
      }

      return null;
   }
}
