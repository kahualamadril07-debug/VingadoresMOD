package com.fiskmods.heroes.client.sound;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/**
 * Port fiel de SoundSH (1.7.10): som posicionado base do mod.
 * NOTA (1.21.1): PositionedSound vira AbstractSoundInstance (campos volume,
 * pitch, x, y, z, looping, delay, attenuation); o repeatDelay do original é
 * o campo delay. A categoria (SoundSource) não existia no 1.7.10: MASTER.
 */
public class SoundSH extends AbstractSoundInstance {
   private static final RandomSource RANDOM = RandomSource.create();

   public static SoundSH makeSound(ResourceLocation resourceLocation, boolean loop) {
      SoundSH sound = new SoundSH(resourceLocation, 1.0F, 1.0F, false, 0, SoundInstance.Attenuation.NONE, 0.0F, 0.0F, 0.0F);
      sound.looping = loop;
      return sound;
   }

   public static SoundSH makeSound(ResourceLocation resourceLocation, boolean loop, float volume, float pitch) {
      return new SoundSH(resourceLocation, volume, pitch, loop, 0, SoundInstance.Attenuation.NONE, 0.0F, 0.0F, 0.0F);
   }

   public static SoundSH makeSound(ResourceLocation resourceLocation, boolean loop, float x, float y, float z) {
      return new SoundSH(resourceLocation, 1.0F, 1.0F, loop, 0, SoundInstance.Attenuation.LINEAR, x, y, z);
   }

   public static SoundSH makeSound(
      ResourceLocation resourceLocation, boolean loop, float x, float y, float z, float volume, float pitch, SoundInstance.Attenuation attenuationType
   ) {
      return new SoundSH(resourceLocation, volume, pitch, loop, 0, attenuationType, x, y, z);
   }

   public SoundSH(
      ResourceLocation location, float volume, float pitch, boolean loop, int repeatDelay, SoundInstance.Attenuation attenuationType, float x, float y, float z
   ) {
      super(location, SoundSource.MASTER, RANDOM);
      this.volume = volume;
      this.pitch = pitch;
      this.x = x;
      this.y = y;
      this.z = z;
      this.looping = loop;
      this.delay = repeatDelay;
      this.attenuation = attenuationType;
   }
}
