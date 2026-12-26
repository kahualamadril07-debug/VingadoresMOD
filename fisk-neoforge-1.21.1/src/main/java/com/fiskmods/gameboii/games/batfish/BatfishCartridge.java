// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish;

import com.fiskmods.gameboii.Cartridge;

public class BatfishCartridge {
   public static final Cartridge INSTANCE = new Cartridge("batfish", () -> Batfish.INSTANCE);

   public BatfishCartridge() {
   }
}
