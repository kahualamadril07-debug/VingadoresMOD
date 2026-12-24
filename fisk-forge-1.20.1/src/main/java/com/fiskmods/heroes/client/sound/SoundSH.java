package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.PositionedSound;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class SoundSH extends PositionedSound {
   public static SoundSH makeSound(ResourceLocation resourceLocation, boolean loop) {
      SoundSH sound = new SoundSH(resourceLocation, 1.0F, 1.0F, false, 0, AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
      sound.repeat = loop;
      return sound;
   }

   public static SoundSH makeSound(ResourceLocation resourceLocation, boolean loop, float volume, float pitch) {
      return new SoundSH(resourceLocation, volume, pitch, loop, 0, AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
   }

   public static SoundSH makeSound(ResourceLocation resourceLocation, boolean loop, float x, float y, float z) {
      return new SoundSH(resourceLocation, 1.0F, 1.0F, loop, 0, AttenuationType.LINEAR, x, y, z);
   }

   public static SoundSH makeSound(
      ResourceLocation resourceLocation, boolean loop, float x, float y, float z, float volume, float pitch, AttenuationType attenuationType
   ) {
      return new SoundSH(resourceLocation, volume, pitch, loop, 0, attenuationType, x, y, z);
   }

   public SoundSH(
      ResourceLocation location, float volume, float pitch, boolean loop, int repeatDelay, AttenuationType attenuationType, float x, float y, float z
   ) {
      super(location);
      this.volume = volume;
      this.pitch = pitch;
      this.xPosF = x;
      this.yPosF = y;
      this.zPosF = z;
      this.repeat = loop;
      this.repeatDelay = repeatDelay;
      this.attenuationType = attenuationType;
   }
}
