// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.sound;

public interface ISoundInstance {
   ISoundInstance NULL = new ISoundInstance() {
      @Override
      public void stop() {
      }

      @Override
      public void setVolume(float volume) {
      }
   };

   void stop();

   void setVolume(float var1);
}
