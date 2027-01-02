package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.client.pack.json.sound.MovingSoundEvent;
import com.fiskmods.heroes.mapper.Accessor;

/** Port fiel de JSSound (1.7.10): accessor JS de som em reproducao (lado cliente).
 *  NOTA (1.21.1): id/volume/pitch via SoundInstance moderno (getLocation/getVolume/getPitch). */
@Accessor
public class JSSound {
   private final MovingSoundEvent sound;

   private JSSound(MovingSoundEvent sound) {
      this.sound = sound;
   }

   public static JSSound wrap(MovingSoundEvent sound) {
      return new JSSound(sound);
   }

   public String id() {
      return this.sound.getLocation().toString();
   }

   @Accessor.Desc("Gets the object representing additional context for this sound, or null if no such object exists.")
   public Object context() {
      return this.sound.getContext();
   }

   @Accessor.Desc("Gets the amount of time this sound has been playing for, in ticks.")
   public int ticksPlaying() {
      return this.sound.ticks;
   }

   @Accessor.Desc("Gets the volume of this sound event represented as a decimal from 0.0-1.0, where 1.0 is full volume and 0.0 is silent.")
   public double volume() {
      return this.sound.getVolume();
   }

   @Accessor.Desc(
      "Gets the pitch of this sound event represented as a decimal from 0.5-1.5, where 0.5 is 50% lower than standard pitch and 1.5 is 50% higher."
   )
   public double pitch() {
      return this.sound.getPitch();
   }

   @Accessor.Desc("Gets the range of this sound event represented as a decimal from 0.0-1.0, where 1.0 is its standard range.")
   public double range() {
      return this.sound.getRange();
   }

   public double fadeProgress() {
      return this.sound.getFadeProgress();
   }

   @Accessor.ParamNames("volume")
   public void setVolume(float volume) {
      this.sound.setVolume(volume);
   }

   @Accessor.ParamNames("pitch")
   public void setPitch(float pitch) {
      this.sound.setPitch(pitch);
   }

   @Accessor.ParamNames("range")
   @Accessor.Desc("Sets the range of this sound event as a decimal percentage of its standard range.")
   public void setRange(float range) {
      this.sound.setRange(range);
   }
}
