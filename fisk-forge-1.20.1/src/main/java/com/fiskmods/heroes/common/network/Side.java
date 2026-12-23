package com.fiskmods.heroes.common.network;

/** Port fiel do enum Side (cpw.mods.fml.relauncher.Side, 1.7.10). */
public enum Side {
   CLIENT,
   SERVER;

   public boolean isClient() {
      return this == CLIENT;
   }

   public boolean isServer() {
      return this == SERVER;
   }
}
