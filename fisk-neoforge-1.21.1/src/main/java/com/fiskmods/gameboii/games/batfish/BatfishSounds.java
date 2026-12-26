// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish;

import com.fiskmods.gameboii.resource.GameResourceLoader;
import com.fiskmods.gameboii.resource.IResourceListener;
import com.fiskmods.gameboii.sound.Sound;

public enum BatfishSounds implements IResourceListener {
   INSTANCE;

   public static Sound click;
   public static Sound coin;
   public static Sound death;
   public static Sound explode;
   public static Sound pop;
   public static Sound scream;
   public static Sound whistle;
   public static Sound woodbreak;
   public static Sound world;
   public static Sound title;

   BatfishSounds() {
   }

   @Override
   public void load(GameResourceLoader loader) {
      click = loader.loadSound("click", Sound.Category.EFFECT);
      coin = loader.loadSound("coin", Sound.Category.EFFECT);
      death = loader.loadSound("death", Sound.Category.EFFECT);
      explode = loader.loadSound("explode", 4, Sound.Category.EFFECT);
      pop = loader.loadSound("pop", Sound.Category.EFFECT);
      scream = loader.loadSound("scream", Sound.Category.EFFECT);
      whistle = loader.loadSound("whistle", Sound.Category.EFFECT);
      woodbreak = loader.loadSound("woodbreak", Sound.Category.EFFECT);
      world = loader.loadSound("world", Sound.Category.EFFECT);
      title = loader.loadSound("title", Sound.Category.MUSIC);
   }
}
