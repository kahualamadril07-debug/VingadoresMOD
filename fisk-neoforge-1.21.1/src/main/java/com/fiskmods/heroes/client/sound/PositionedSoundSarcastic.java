package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de PositionedSoundSarcastic (1.7.10): batfish sarcástico quando a
 * placa assina "bAtFiSh" (o pitch oscila com o seno do tick).
 * NOTA (1.21.1): ITickableSound vira TickableSoundInstance; o campo pitch próprio do
 * original (o herdado é o pitch tocado) vira basePitch para não sombrear.
 */
public class PositionedSoundSarcastic extends SoundSH implements TickableSoundInstance {
   private final float basePitch;

   public PositionedSoundSarcastic(
      ResourceLocation location, float volume, float pitch, boolean loop, int repeatDelay, SoundInstance.Attenuation attenuationType, float x, float y, float z
   ) {
      super(location, volume, pitch, loop, repeatDelay, attenuationType, x, y, z);
      this.basePitch = pitch;
   }

   @Override
   public boolean isStopped() {
      return false;
   }

   @Override
   public void tick() {
      float t = Minecraft.getInstance().player.tickCount + ClientRenderHandler.renderTick;
      this.pitch = TickrateHandler.clientTickrate / 20.0F * (this.basePitch + (float)Math.sin(t * 1.5F) * 0.2F);
   }
}
