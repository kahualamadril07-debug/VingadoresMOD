package com.fiskmods.fisktag.common.interaction;

import com.fiskmods.heroes.common.interaction.Interaction;

/** Port fiel de FTInteractions (fisktag 1.7.10): registro das interações do fisktag. */
public class FTInteractions {
   public FTInteractions() {
   }

   public static void register() {
      Interaction.register(new InteractionPlaceShield());
   }
}
