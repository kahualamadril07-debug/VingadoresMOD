package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.TickableSound;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de MovingSoundColdGun (1.7.10): loop sonoro da cold gun em uso.
 * NOTA (1.21.1): MovingSound vira AbstractSoundInstance + TickableSound
 * (o donePlaying field_147668_j vira o flag done de isStopped()).
 */
public class MovingSoundColdGun extends AbstractSoundInstance implements TickableSound {
   private static final RandomSource RANDOM = RandomSource.create();
   public final LivingEntity living;
   private boolean done;

   public MovingSoundColdGun(LivingEntity entity, SHSounds sound) {
      super(sound.getEvent(), SoundSource.PLAYERS, RANDOM);
      this.living = entity;
      this.volume = 1.0F;
   }

   protected float volume() {
      return 1.0F;
   }

   @Override
   public void tick() {
      if (!this.living.isRemoved()
         && this.living instanceof Player player
         && player.isUsingItem()
         && this.living.getMainHandItem().getItem() == ModItems.coldGun) {
         this.x = this.living.getX();
         this.y = this.living.getY();
         this.z = this.living.getZ();
         this.pitch = TickrateHandler.clientTickrate / 20.0F;
         this.volume = this.volume();
      } else {
         this.done = true;
      }
   }

   @Override
   public boolean isStopped() {
      return this.done;
   }

   public static class Loop extends MovingSoundColdGun implements IDistantSound {
      public Loop(LivingEntity entity) {
         super(entity, SHSounds.ITEM_COLDGUN_BEAM_LOOP);
         this.looping = true;
      }

      @Override
      public float getSoundRange() {
         return 64.0F;
      }

      @Override
      protected float volume() {
         return Vars.GUN_SHOOTING_TIMER.interpolate(this.living);
      }
   }
}
