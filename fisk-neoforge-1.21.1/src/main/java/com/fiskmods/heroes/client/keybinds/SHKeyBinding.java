package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.event.ClientInputHandler;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de SHKeyBinding (1.7.10) para 1.21.1 (KeyMapping): tecla do mod com índice
 * original (auto-registra em SHKeyBinds.KEY_MAPPINGS), bloqueada enquanto
 * ClientInputHandler.blockKeyPresses (telas/menus abertos).
 * Adaptacao 1.21.1: codigos de tecla GLFW (InputConstants KEYSYM) no lugar dos LWJGL2 originais.
 */
@OnlyIn(Dist.CLIENT)
public class SHKeyBinding extends KeyMapping {
   public final int keyIndex;
   public String suitKeyDescription;
   public String keyValue = "";

   public SHKeyBinding(String name, int index, int key) {
      super(name, com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, key, "Fisk's Superheroes");
      this.suitKeyDescription = name;
      this.keyIndex = index;
      SHKeyBinds.KEY_MAPPINGS[index] = this;
   }

   // fiel: precisa de input extra (scroll/cliques) alem da tecla?
   public boolean needsMoreInput() {
      return this.hasScroll() || this.hasLeftClick() || this.hasRightClick();
   }

   // fiel: teclas de ciclo com scroll do mouse
   public boolean hasScroll() {
      return this.keyValue.equals("SUPER_SPEED")
         || this.keyValue.equals("UTILITY_BELT")
         || this.keyValue.equals("SIZE_MANIPULATION")
         || this.keyValue.equals("GRAVITY_MANIPULATION")
         || this.keyValue.equals("QUIVER_CYCLE");
   }

   // fiel: teclas disparadas tambem pelo clique esquerdo
   public boolean hasLeftClick() {
      return this.keyValue.equals("SHIELD_THROW");
   }

   // fiel: teclas disparadas tambem pelo clique direito
   public boolean hasRightClick() {
      return this.keyValue.equals("EARTHQUAKE") || this.keyValue.equals("GROUND_SMASH");
   }

   // fiel: isDown original (func_151470_d) — nao dispara com input bloqueado
   @Override
   public boolean isDown() {
      return super.isDown() && !ClientInputHandler.blockKeyPresses;
   }

   // fiel: consumeClick original (func_151468_f) — limpa e retorna false se bloqueado
   @Override
   public boolean consumeClick() {
      if (ClientInputHandler.blockKeyPresses) {
         super.consumeClick();
         return false;
      } else {
         return super.consumeClick();
      }
   }

   @Override
   public String toString() {
      return this.getName();
   }
}
