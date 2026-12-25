package com.fiskmods.heroes.common.spell;

import java.util.ArrayList;
import java.util.List;

/** Port fiel de KeySequence (1.7.10): sequencia de teclas de magia (logica original preservada). */
public class KeySequence {
   public static final KeySequence EMPTY = new KeySequence("");
   private final List<String> keys = new ArrayList<>();

   public KeySequence(String sequence) {
      for (int i = 0; i < sequence.length(); i++) {
         this.keys.add(String.valueOf(sequence.charAt(i)));
      }
   }

   public List<String> getKeys() {
      return this.keys;
   }
}
