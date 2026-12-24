package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.client.audio.PositionedSound (1.7.10). */
public class PositionedSound {
   public net.minecraft.resources.ResourceLocation positionedSoundLocation;
   public float xPosF, yPosF, zPosF;
   public float volume = 1.0F, pitch = 1.0F;
   public boolean repeat = false;
   public int repeatDelay = 0;
   public boolean donePlaying = false;
   public boolean playing = false;
   public void update() { }
   public void stop() { this.donePlaying = true; }
   public Object getSound() { return null; }
   public boolean canRepeat() { return this.repeat; }
}
