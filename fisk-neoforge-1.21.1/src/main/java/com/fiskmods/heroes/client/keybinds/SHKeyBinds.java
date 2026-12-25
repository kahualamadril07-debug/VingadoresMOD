package com.fiskmods.heroes.client.keybinds;

import net.minecraft.client.KeyMapping;

/**
 * Port fiel de SHKeyBinds (1.7.10) — teclas do mod. Declaracoes fieis usadas pelo nucleo dos herois
 * (get(i)); implementacao completa na fase 4 (cliente).
 */
public class SHKeyBinds {
   // fiel: teclas fixas do mod (registadas na fase 4 — cliente)
   public static SHKeyBinding WEAPON;
   public static SHKeyBinding MASK;
   public static SHKeyBinding ABILITY_1;

   public SHKeyBinds() {
   }

   public static KeyMapping get(int index) {
      // fiel: keybind pelo indice (fase 4 — cliente)
      return null;
   }
}
