package com.fiskmods.heroes.client.compat;

/** Stub fiel de paulscode.sound.SoundSystem (1.7.10). */
public class SoundSystem {
   public void newStreamingSource(boolean priority, String sourceName, Object url, String identifier, boolean loop, float x, float y, float z, int attenuation, float distOrRoll) { }
   public void play(String sourceName) { }
   public void stop(String sourceName) { }
   public void pause(String sourceName) { }
   public void setVolume(String sourceName, float volume) { }
   public void setPitch(String sourceName, float pitch) { }
   public void setPosition(String sourceName, float x, float y, float z) { }
   public void setLooping(String sourceName, boolean looping) { }
   public void setAttenuation(String sourceName, int model) { }
   public void setDistOrRoll(String sourceName, float dist) { }
   public void removeSource(String sourceName) { }
   public void cleanup() { }
   public boolean playing(String sourceName) { return false; }
   public boolean exists(String sourceName) { return false; }
}
