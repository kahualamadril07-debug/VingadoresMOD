package com.fiskmods.heroes.client.keybinds;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * Port fiel de SHKeyBinds (1.7.10): teclas fixas do mod.
 * Adaptacao 1.21.1: registro via RegisterKeyMappingsEvent (mod bus, so cliente);
 * codigos LWJGL2 originais convertidos para GLFW (mesma tecla fisica no teclado):
 * MASK 54(RShift)->344, WEAPON 56(LAlt)->342, ABILITY 46/47/48/33/34 (C/V/B/F/G) -> 67/86/66/70/71.
 */
@OnlyIn(Dist.CLIENT)
public class SHKeyBinds {
   public static final SHKeyBinding[] KEY_MAPPINGS = new SHKeyBinding[7];
   public static final SHKeyBinding MASK = new SHKeyBinding("key.openMask", 0, 344);
   public static final SHKeyBinding WEAPON = new SHKeyBinding("key.equipItem", 1, 342);
   public static final KeyBindingHero ABILITY_1 = new KeyBindingHero("key.suitAbility1", 1, 67);
   public static final KeyBindingHero ABILITY_2 = new KeyBindingHero("key.suitAbility2", 2, 86);
   public static final KeyBindingHero ABILITY_3 = new KeyBindingHero("key.suitAbility3", 3, 66);
   public static final KeyBindingHero ABILITY_4 = new KeyBindingHero("key.suitAbility4", 4, 70);
   public static final KeyBindingHero ABILITY_5 = new KeyBindingHero("key.suitAbility5", 5, 71);

   public SHKeyBinds() {
   }

   // fiel: registro das 7 teclas (ClientRegistry.registerKeyBinding no original)
   public static void register(RegisterKeyMappingsEvent event) {
      event.register(MASK);
      event.register(WEAPON);
      event.register(ABILITY_1);
      event.register(ABILITY_2);
      event.register(ABILITY_3);
      event.register(ABILITY_4);
      event.register(ABILITY_5);
   }

   // fiel: tecla pelo indice (i>=1 -> KEY_MAPPINGS[i+1])
   public static SHKeyBinding get(int i) {
      return i >= 1 && i < KEY_MAPPINGS.length ? KEY_MAPPINGS[i + 1] : null;
   }
}
