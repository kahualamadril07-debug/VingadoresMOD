package com.fiskmods.fisktag.common.interaction;

import com.fiskmods.heroes.common.interaction.Interaction;

public class FTInteractions {
   public FTInteractions() {
   }

   public static void register() {
      Interaction.register(new InteractionPlaceShield());
   }
}
