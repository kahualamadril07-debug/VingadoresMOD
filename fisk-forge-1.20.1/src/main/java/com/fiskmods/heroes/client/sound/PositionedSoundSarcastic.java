package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.ITickableSound;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;

public class PositionedSoundSarcastic extends SoundSH implements ITickableSound {
   private final float pitch;

   public PositionedSoundSarcastic(
      ResourceLocation location, float volume, float pitch, boolean loop, int i, AttenuationType attenuationType, float x, float y, float z
   ) {
      super(location, volume, pitch, loop, i, attenuationType, x, y, z);
      this.pitch = pitch;
   }

   public boolean isDonePlaying() {
      return false;
   }

   public void update() {
      float t = Minecraft.getMinecraft().thePlayer.ticksExisted + ClientRenderHandler.renderTick;
      this.pitch = TickrateHandler.clientTickrate / 20.0F * (this.pitch + (float)Math.sin(t * 1.5F) * 0.2F);
   }
}
