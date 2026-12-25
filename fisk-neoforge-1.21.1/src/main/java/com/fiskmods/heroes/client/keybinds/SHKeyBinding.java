package com.fiskmods.heroes.client.keybinds;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de SHKeyBinding (1.7.10) para 1.21.1 (KeyMapping): tecla do mod com índice
 * original — usado por KeyReleaseBase para casar info.pressIndex com a tecla.
 * Registro/telas de controles na fase 4 (cliente).
 */
@OnlyIn(Dist.CLIENT)
public class SHKeyBinding extends KeyMapping {
   public int keyIndex = -1;

   public SHKeyBinding(String description, int key, String category) {
      super(description, com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, key, category);
   }

   public SHKeyBinding keyIndex(int index) {
      this.keyIndex = index;
      return this;
   }
}
