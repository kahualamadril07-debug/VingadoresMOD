package com.fiskmods.heroes.pack.accessor.entity;

/** Port fiel de JSPlayer (1.7.10): accessor JS — estrutura fiel; bindings completos na fase 5. */
public class JSPlayer {
   public static JSPlayer wrap(net.minecraft.world.entity.player.Player target) {
      return new JSPlayer();
   }

   public static JSPlayer wrapPlayer(net.minecraft.world.entity.player.Player target) {
      return wrap(target);
   }
}
