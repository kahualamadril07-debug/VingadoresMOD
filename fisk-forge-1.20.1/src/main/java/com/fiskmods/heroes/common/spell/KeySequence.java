package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import org.apache.commons.lang3.StringUtils;

public class KeySequence {
   public final KeySequence.Key[] keys;

   public KeySequence(String sequence) {
      if (StringUtils.isNullOrEmpty(sequence)) {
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

   @SideOnly(Side.CLIENT)
   public KeySequence.Sequencer sequence(Runnable onSuccess, Runnable onFail) {
      return new KeySequence.Sequencer(onSuccess, onFail);
   }

   public enum Key {
      W(() -> Minecraft.getMinecraft().gameSettings.keyBindForward),
      A(() -> Minecraft.getMinecraft().gameSettings.keyBindLeft),
      S(() -> Minecraft.getMinecraft().gameSettings.keyBindBack),
      D(() -> Minecraft.getMinecraft().gameSettings.keyBindRight);

      private final Supplier key;

      Key(Supplier s) {
         this.key = s;
      }

      @SideOnly(Side.CLIENT)
      public KeyBinding get() {
         return (KeyBinding)this.key.get();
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

   @SideOnly(Side.CLIENT)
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
               KeyBinding keyBind = key.get();
               if (keyBind.getIsKeyPressed()) {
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

      private void keyPress(KeySequence.Key key, KeyBinding keyBind) {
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
