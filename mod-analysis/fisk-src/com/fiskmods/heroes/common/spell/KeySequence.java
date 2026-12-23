package com.fiskmods.heroes.common.spell;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.StringUtils;

public class KeySequence {
   public final KeySequence.Key[] keys;

   public KeySequence(String sequence) {
      if (StringUtils.func_151246_b(sequence)) {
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
      W(() -> Minecraft.func_71410_x().field_71474_y.field_74351_w),
      A(() -> Minecraft.func_71410_x().field_71474_y.field_74370_x),
      S(() -> Minecraft.func_71410_x().field_71474_y.field_74368_y),
      D(() -> Minecraft.func_71410_x().field_71474_y.field_74366_z);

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
               if (keyBind.func_151470_d()) {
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
