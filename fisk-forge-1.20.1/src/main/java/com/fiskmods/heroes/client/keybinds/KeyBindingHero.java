package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.config.SHClientConfig;

public class KeyBindingHero extends SHKeyBinding {
   public KeyBindingHero(String name, int index, int key) {
      super(name, index + 1, key);
   }

   public void load(SHClientConfig.KeySetup setup) {
      if (this.getKeyCode() == this.getKeyCodeDefault()) {
         this.setKeyCode(setup.keys[this.keyIndex - 2]);
      }
   }

   public int getKeyCodeDefault() {
      return SHClientConfig.keySetup.keys[this.keyIndex - 2];
   }
}
