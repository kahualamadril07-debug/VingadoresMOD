package com.fiskmods.heroes.common.recipe.pizza;

import java.util.HashSet;
import java.util.Set;

public interface FlavorAttributes {
   int SWEET = 1;
   int SALTY = 2;
   int HOT = 4;
   int FOUL = 8;
   int CURSED = 16;
   int HOLY = 32;
   int EXPLOSIVE = 64;
   int SLIMY = 128;
   int CREAMY = 256;
   int DRY = 512;
   int COLD = 1024;
   int FATTENING = 2048;
   int SAVORY = 4096;
   int JUICY = 8192;
   int THICK = 16384;
   int CRUNCHY = 32768;
   int TOXIC = 65536;
   int WET = 131072;
   int HEALTHY = 262144;
   int ITALIANS_ARE_SAD = 198104;
   String[] FLAVORS = new String[]{
      "sweet",
      "salty",
      "hot",
      "foul",
      "cursed",
      "holy",
      "explosive",
      "slimy",
      "creamy",
      "dry",
      "cold",
      "fattening",
      "savory",
      "juicy",
      "thick",
      "crunchy",
      "toxic",
      "wet",
      "healthy"
   };

   static Set<String> getFlavors(int hash) {
      Set<String> set = new HashSet<>();

      for (int i = 0; i < FLAVORS.length; i++) {
         int j = 1 << i;
         if ((hash & j) == j) {
            set.add(FLAVORS[i]);
         }
      }

      return set;
   }
}
