// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii;

import com.fiskmods.gameboii.resource.IResourceProvider;
import com.fiskmods.gameboii.sound.Sound;
import java.nio.ByteBuffer;
import java.util.Arrays;

public abstract class GameboiiSystem implements ISaveObject, IResourceProvider {
   private final float[] volume = new float[Sound.Category.values().length];

   public GameboiiSystem() {
      Arrays.fill(this.volume, 1.0F);
   }

   public float getVolume(Sound.Category category) {
      return this.volume[category.ordinal()];
   }

   public void setVolume(Sound.Category category, float volume) {
      this.volume[category.ordinal()] = volume;
   }

   public abstract void quit();

   protected abstract void onLoad(Cartridge var1);

   protected abstract void onSave(Cartridge var1, byte[] var2) throws Exception;

   public abstract void setPartialTicks(float var1);

   public abstract float partialTicks();

   @Override
   public void read(ByteBuffer buf, int protocol) {
      for (int i = 0; i < this.volume.length; i++) {
         this.volume[i] = (buf.get() & 0xFF) / 255.0F;
      }
   }

   @Override
   public void write(ByteBuffer buf) {
      for (float volume : this.volume) {
         buf.put((byte)(volume * 255.0F));
      }
   }
}
