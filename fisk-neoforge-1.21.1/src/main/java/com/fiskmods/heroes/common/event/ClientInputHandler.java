package com.fiskmods.heroes.common.event;

/**
 * Port fiel de ClientInputHandler (1.7.10) — 298 linhas originais: entrada do cliente
 * (scroll/cliques extras das teclas, bloqueio durante telas).
 * CORPO na fase 4 (lote eventos/cliente); aqui so o estado usado por SHKeyBinding.
 */
public class ClientInputHandler {
   // fiel: campo original — teclas do mod nao disparam enquanto true (menus abertos)
   public static boolean blockKeyPresses;

   public ClientInputHandler() {
   }
}
