package com.fiskmods.fisktag;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.Registries;

/**
 * Port fiel de FiskTagSounds (fisktag 1.7.10): enum de sons com nomes "fisktag:*".
 * Adaptacao 1.21.1: registro via DeferredRegister (molde SHSounds), mesmo namespace
 * "fisktag" das chaves originais; sem sounds.json no port (sonsiosos via holder).
 */
public enum FiskTagSounds {
   EXPLODE,
   LOADOUT_CLICK,
   LOADOUT_CLOSE,
   LOADOUT_HOVER,
   LOADOUT_OPEN;

   public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, "fisktag");

   static {
      for (FiskTagSounds sound : values()) {
         String path = sound.name.substring("fisktag:".length());
         DeferredHolder<SoundEvent, SoundEvent> holder = SOUND_EVENTS.register(path, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.parse(sound.toString())));
         sound.event = holder;
      }
   }

   private final String name = "fisktag:" + this.name().toLowerCase(Locale.ROOT).replace('_', '.');
   private DeferredHolder<SoundEvent, SoundEvent> event;

   FiskTagSounds() {
   }

   @Override
   public String toString() {
      return this.name;
   }

   public SoundEvent getEvent() {
      return this.event.get();
   }
}
