package com.fiskmods.heroes.common.util;

/**
 * Port fiel de cpw.mods.fml.relauncher.Side (1.7.10) — lado lógico de execução.
 * A plataforma 1.21.1 não possui mais esse enum; as interações e handlers do mod
 * originais dependem dele como parâmetro (isClient/isServer), então foi portado.
 */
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
