package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.config.SHClientConfig;

public class KeyBindingHero extends SHKeyBinding {
   public KeyBindingHero(String name, int index, int key) {
      super(name, index + 1, key);
   }

   public void load(SHClientConfig.KeySetup setup) {
      if (this.func_151463_i() == this.func_151469_h()) {
         this.func_151462_b(setup.keys[this.keyIndex - 2]);
      }
   }

   public int func_151469_h() {
      return SHClientConfig.keySetup.keys[this.keyIndex - 2];
   }
}
