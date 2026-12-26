// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.sound;

import com.fiskmods.gameboii.Engine;
import java.util.function.Supplier;

public class Sound {
   private final Supplier<ISoundDispatcher> sound;
   public final Sound.Category category;

   public Sound(Supplier<ISoundDispatcher> sound, Sound.Category category) {
      this.sound = sound;
      this.category = category;
   }

   public ISoundInstance play(float volume, float pitch) {
      return this.sound != null ? this.sound.get().dispatch(this.category, volume, pitch) : ISoundInstance.NULL;
   }

   public enum Category {
      EFFECT("Sounds"),
      MUSIC("Music");

      public final String name;

      Category(String name) {
         this.name = name;
      }

      public float getVolume() {
         return Engine.system().getVolume(this);
      }

      public void setVolume(float volume) {
         Engine.system().setVolume(this, volume);
      }
   }
}
