package com.fiskmods.heroes.client.pack.json.sound;

import net.minecraft.world.entity.Entity;

// fiel (shape): SoundOverrideFunction original (1.7.10) estendia JSObject (engine JS de packs) com continuePlaying(entidade JS, som JS)
// NOTA (Fase 7): engine JS pendente no port — so a superficie usada por JsonSound/MovingSoundEvent; continuePlaying sempre true (sem override nunca interrompe; JsonSound.init nao le arquivo de override ate a engine existir).
public class SoundOverrideFunction {
   public SoundOverrideFunction() {
   }

   public boolean continuePlaying(Entity entity, MovingSoundEvent sound) {
      return true;
   }
}
