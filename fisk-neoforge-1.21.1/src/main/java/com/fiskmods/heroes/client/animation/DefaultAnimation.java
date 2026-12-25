package com.fiskmods.heroes.client.animation;

/** Port fiel de DefaultAnimation (1.7.10): poses padrão de itens/arma nas mãos. */
public enum DefaultAnimation {
   SWING("PUNCH"),
   AIMING("AIM_BOW"),
   CAPS_SHIELD("BLOCK_CAPS_SHIELD"),
   CHRONOS_RIFLE("HOLD_CHRONOS_RIFLE"),
   PIZZA("HOLD_PIZZA"),
   GUNS("RELOAD_GUN"),
   CUSTOM_WEAPON("CUSTOM_WEAPON");

   public final String key;

   DefaultAnimation(String key) {
      this.key = key;
   }

   public static DefaultAnimation get(String key) {
      for (DefaultAnimation anim : values()) {
         if (key.equals(anim.key)) {
            return anim;
         }
      }

      throw new IllegalArgumentException(String.format("Unknown default animation '%s'", key));
   }
}
