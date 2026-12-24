package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.client.audio.SoundHandler (1.7.10) -> SoundManager 1.20.1. */
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;

public class SoundHandler {
   public Object manager;
   public void playSound(Object sound) { }
   public void playDelayedSound(Object sound, int delay) { }
   public void stopSound(Object sound) { }
   public void stopSounds() { }
   public void pauseAllSounds() { }
   public void resumeAllSounds() { }
   public void update() { }
   public void setSoundLevel(SoundSource category, float volume) { }
   public Object getSound(Object sound) { return null; }
   public boolean isSoundPlaying(Object sound) { return false; }
}
