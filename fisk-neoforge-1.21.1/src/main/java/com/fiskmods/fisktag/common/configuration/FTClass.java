package com.fiskmods.fisktag.common.configuration;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.RegistryReference;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

/** Port fiel de FTClass (1.7.10). */
public class FTClass {
   public static final FTClass UNKNOWN = new FTClass(null, "unknown", null, null, false);
   private final FTClass.Suit suit;
   private final String unlocalizedName;
   private final String description;
   private final List<String> weaponList;
   private final boolean blacklist;

   public FTClass(FTClass.Suit suit, String unlocalizedName, String description, List<String> weaponList, boolean blacklist) {
      this.suit = suit;
      this.unlocalizedName = unlocalizedName;
      this.description = description;
      this.weaponList = weaponList;
      this.blacklist = blacklist;
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public String getDescription() {
      return this.description != null ? Component.translatable(this.description).getString().replaceAll("(?i)&([0-9A-FK-OR])", "§$1") : null;
   }

   public HeroIteration getSuit(ScoreTeam team, int altIndex) {
      if (this.suit != null && altIndex >= this.suit.getAll(team).length) {
         altIndex = 0;
      }

      return this.suit != null ? this.suit.get(team, altIndex).get() : null;
   }

   public int getSuits(ScoreTeam team) {
      return this.suit != null ? this.suit.getAll(team).length : 0;
   }

   public boolean isWeaponAllowed(FiskTagWeapon weapon) {
      return this.weaponList == null || this.weaponList.contains(weapon.getName()) != this.blacklist;
   }

   public List<FiskTagWeapon> filterWeapons(Collection<FiskTagWeapon> c) {
      return c.stream().filter(this::isWeaponAllowed).collect(Collectors.toList());
   }

   public Optional<FiskTagWeapon> getFirstAllowedWeapon(Level world) {
      return FTMapData.get(world).config().map(t -> t.getWeapons().stream().filter(this::isWeaponAllowed).findFirst()).orElseGet(Optional::empty);
   }

   public static FTClass read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      }

      FTClass.Suit suit = null;
      String className = null;
      String desc = null;
      List<String> weaponList = null;
      boolean blacklist = false;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("suit")) {
               suit = FTClass.Suit.read(in);
               continue;
            }

            if (name.equals("name") && in.peek() == JsonToken.STRING) {
               className = in.nextString();
               continue;
            }

            if (name.equals("description") && in.peek() == JsonToken.STRING) {
               desc = in.nextString();
               continue;
            }

            if ((name.equals("weaponBlacklist") || name.equals("weaponWhitelist")) && in.peek() == JsonToken.BEGIN_ARRAY) {
               weaponList = JsonHelper.readStringList(in);
               blacklist = name.equals("weaponBlacklist");
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return className != null && suit != null ? new FTClass(suit, className, desc, weaponList, blacklist) : null;
   }

   private static class Suit {
      private final RegistryReference<HeroIteration>[][] suit;

      public Suit(List<String> keys) {
         this.suit = new RegistryReference[1][];
         this.suit[0] = this.init(keys);
      }

      public Suit(List<String> red, List<String> blue) {
         this.suit = new RegistryReference[2][];
         this.suit[0] = this.init(red);
         this.suit[1] = this.init(blue);
      }

      private RegistryReference[] init(List<String> keys) {
         RegistryReference[] refs = new RegistryReference[keys.size()];

         for (int i = 0; i < keys.size(); i++) {
            refs[i] = RegistryReference.of(keys.get(i), HeroIteration::get).markTransient();
         }

         return refs;
      }

      public RegistryReference<HeroIteration>[] getAll(ScoreTeam team) {
         return this.suit.length > 1 && team == ScoreTeam.BLUE ? this.suit[1] : this.suit[0];
      }

      public RegistryReference<HeroIteration> get(ScoreTeam team, int index) {
         RegistryReference<HeroIteration>[] refs = this.getAll(team);
         return refs[Math.abs(index % refs.length)];
      }

      public static FTClass.Suit read(JsonReader in) throws IOException {
         if (in.peek() == JsonToken.STRING) {
            return new FTClass.Suit(Collections.singletonList(in.nextString()));
         }

         if (in.peek() == JsonToken.BEGIN_ARRAY) {
            return new FTClass.Suit(JsonHelper.readStringList(in));
         }

         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            in.skipValue();
            return null;
         }

         List<String> red = null;
         List<String> blue = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("red")) {
                  red = JsonHelper.readStringList(in, true);
                  continue;
               }

               if (name.equals("blue")) {
                  blue = JsonHelper.readStringList(in, true);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (red == null && blue == null) {
            return null;
         } else if (red == null) {
            return new FTClass.Suit(blue);
         } else {
            return blue == null ? new FTClass.Suit(red) : new FTClass.Suit(red, blue);
         }
      }
   }
}
