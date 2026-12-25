package com.fiskmods.heroes.common.spell;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel integral de KeySequence (1.7.10): sequência WASD de magia + Sequencer (so cliente). */
public class KeySequence {
   public final KeySequence.Key[] keys;

   public KeySequence(String sequence) {
      if (sequence == null || sequence.isEmpty()) {
         this.keys = new KeySequence.Key[0];
      } else {
         List<KeySequence.Key> list = new ArrayList<>();

         for (int i = 0; i < sequence.length(); i++) {
            KeySequence.Key key = KeySequence.Key.parse(sequence.charAt(i));
            if (key != null) {
               list.add(key);
            }
         }

         this.keys = list.toArray(new KeySequence.Key[0]);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public KeySequence.Sequencer sequence(Runnable onSuccess, Runnable onFail) {
      return new KeySequence.Sequencer(onSuccess, onFail);
   }

   public enum Key {
      W,
      A,
      S,
      D;

      // somente cliente: resolvido sob demanda (sem referencias de cliente no clinit do enum)
      @OnlyIn(Dist.CLIENT)
      public KeyMapping get() {
         return switch (this) {
            case W -> Minecraft.getInstance().options.keyUp;
            case A -> Minecraft.getInstance().options.keyLeft;
            case S -> Minecraft.getInstance().options.keyDown;
            case D -> Minecraft.getInstance().options.keyRight;
         };
      }

      private static KeySequence.Key parse(int c) {
         switch (c) {
            case 97:
               return A;
            case 100:
               return D;
            case 115:
               return S;
            case 119:
               return W;
            default:
               return null;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class Sequencer {
      private final boolean[] keyPressed = new boolean[KeySequence.Key.values().length];
      private final Runnable success;
      private final Runnable fail;
      public int index;

      public Sequencer(Runnable onSuccess, Runnable onFail) {
         this.success = onSuccess;
         this.fail = onFail;
      }

      public boolean keyPress() {
         int i = this.index;
         if (this.index >= 0) {
            for (KeySequence.Key key : KeySequence.Key.values()) {
               KeyMapping keyBind = key.get();
               if (keyBind.isDown()) {
                  if (!this.keyPressed[key.ordinal()]) {
                     this.keyPressed[key.ordinal()] = true;
                     this.keyPress(key, keyBind);
                  }
               } else {
                  this.keyPressed[key.ordinal()] = false;
               }
            }
         }

         return this.index > i;
      }

      private void keyPress(KeySequence.Key key, KeyMapping keyBind) {
         if (key == KeySequence.this.keys[this.index]) {
            if (++this.index >= KeySequence.this.keys.length) {
               this.success.run();
               this.index = -1;
            }
         } else {
            this.fail.run();
            this.index = -1;
         }
      }
   }
}
