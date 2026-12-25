package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.Heroes;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.TickableSound;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de MovingSoundSpodermen (1.7.10): zumbido de teia do Spodermen.
 * NOTA (1.21.1): ver MovingSoundColdGun (AbstractSoundInstance + TickableSound).
 */
public class MovingSoundSpodermen extends AbstractSoundInstance implements TickableSound {
   private static final RandomSource RANDOM = RandomSource.create();
   public final LivingEntity theEntity;
   private final float defPitch;
   private boolean done;

   public MovingSoundSpodermen(LivingEntity entity, float vol, float pitch) {
      super(SHSounds.RANDOM_SPIDER.getEvent(), SoundSource.PLAYERS, RANDOM);
      this.theEntity = entity;
      this.volume = vol;
      this.defPitch = this.pitch = pitch;
   }

   @Override
   public void tick() {
      if (!this.theEntity.isRemoved() && HeroTracker.get(this.theEntity) == Heroes.spodermen) {
         this.x = this.theEntity.getX();
         this.y = this.theEntity.getY();
         this.z = this.theEntity.getZ();
         this.pitch = this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.done = true;
      }
   }

   @Override
   public boolean isStopped() {
      return this.done;
   }
}
