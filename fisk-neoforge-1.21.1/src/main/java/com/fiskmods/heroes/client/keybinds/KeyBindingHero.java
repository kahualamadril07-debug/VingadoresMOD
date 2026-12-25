package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.config.SHClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de KeyBindingHero (1.7.10): tecla de habilidade do herói configurável
 * pelo KeySetup (CVBFG/CVBNM/NMJKH/XCVBN do SHClientConfig).
 * Adaptacao 1.21.1: codigos LWJGL2 do KeySetup convertidos para GLFW.
 */
@OnlyIn(Dist.CLIENT)
public class KeyBindingHero extends SHKeyBinding {
   public KeyBindingHero(String name, int index, int key) {
      super(name, index + 1, key);
   }

   // fiel: aplica o setup apenas se a tecla continua a padrao (func_151463_i == func_151469_h)
   public void load(SHClientConfig.KeySetup setup) {
      if (this.getKey().equals(this.getDefaultKey())) {
         this.setKey(new com.mojang.blaze3d.platform.InputConstants.Key(
            com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, lwjglToGlfw(setup.keys[this.keyIndex - 2])));
      }
   }

   // fiel: codigo padrao da tecla (func_151469_h) — GLFW
   public int getDefaultKeyCode() {
      return this.getDefaultKey().getValue();
   }

   // adaptacao 1.21.1: mapa LWJGL2 (KeySetup original) -> GLFW (InputConstants)
   static int lwjglToGlfw(int lwjgl) {
      return switch (lwjgl) {
         case 2 -> 49; // 1
         case 3 -> 50; // 2
         case 4 -> 51; // 3
         case 5 -> 52; // 4
         case 6 -> 53; // 5
         case 7 -> 54; // 6
         case 8 -> 55; // 7
         case 9 -> 56; // 8
         case 10 -> 57; // 9
         case 11 -> 48; // 0
         case 12 -> 45; // minus
         case 13 -> 61; // equals
         case 14 -> 259; // backspace
         case 15 -> 258; // tab
         case 16 -> 81; // Q
         case 17 -> 87; // W
         case 18 -> 69; // E
         case 19 -> 82; // R
         case 20 -> 84; // T
         case 21 -> 89; // Y
         case 22 -> 85; // U
         case 23 -> 73; // I
         case 24 -> 79; // O
         case 25 -> 80; // P
         case 26 -> 91; // [
         case 27 -> 93; // ]
         case 28 -> 257; // return
         case 29 -> 341; // lcontrol
         case 30 -> 65; // A
         case 31 -> 83; // S
         case 32 -> 68; // D
         case 33 -> 70; // F
         case 34 -> 71; // G
         case 35 -> 72; // H
         case 36 -> 74; // J
         case 37 -> 75; // K
         case 38 -> 76; // L
         case 39 -> 59; // semicolon
         case 40 -> 39; // apostrophe
         case 41 -> 96; // grave
         case 42 -> 340; // lshift
         case 43 -> 92; // backslash
         case 44 -> 90; // Z
         case 45 -> 88; // X
         case 46 -> 67; // C
         case 47 -> 86; // V
         case 48 -> 66; // B
         case 49 -> 78; // N
         case 50 -> 77; // M
         case 51 -> 44; // comma
         case 52 -> 46; // period
         case 53 -> 47; // slash
         case 54 -> 344; // rshift
         case 55 -> 332; // multiply (keypad)
         case 56 -> 342; // lmenu (left alt)
         case 57 -> 32; // space
         case 184 -> 346; // rmenu (right alt)
         default -> lwjgl;
      };
   }
}
