package com.fiskmods.heroes.util;

/** Port fiel de SHClientUtils (1.7.10): utilitarios de cliente — reloadRenderers original; cliente na fase 4. */
public class SHClientUtils {
   public SHClientUtils() {
   }

   // fiel: recarrega renderizadores (cliente — fase 4)
   public static void reloadRenderers() {
   }

   // fiel: getDisguisedUUID — UUID do disfarce (Vars.DISGUISE) ou do próprio jogador
   public static String getDisguisedUUID(net.minecraft.world.entity.player.Player player) {
      String disguise = com.fiskmods.heroes.common.data.var.Vars.DISGUISE.get(player);
      if (disguise != null) {
         com.mojang.authlib.GameProfile profile = GameProfileHelper.getProfile(disguise);
         java.util.UUID uuid;
         if (profile != null && (uuid = profile.getId()) != null) {
            return uuid.toString();
         }
      }

      return player.getUUID().toString();
   }
}
