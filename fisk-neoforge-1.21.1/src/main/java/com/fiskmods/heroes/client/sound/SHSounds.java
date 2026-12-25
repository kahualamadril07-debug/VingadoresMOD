package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.FiskHeroes;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Port fiel de SHSounds (1.7.10) para NeoForge 1.21.1.
 * TODOS os 56 nomes originais preservados; identificador fiel "fiskheroes:" + nome minusculo
 * com '_' -> '.' (ex.: fiskheroes:block.pizza.dig). SoundType BLOCK_PIZZA original preservado.
 */
public enum SHSounds {
   BLOCK_BULLETPRESS_PRESS,
   BLOCK_NEXUSSOIL_IGNITE,
   BLOCK_PIZZA_DIG,
   BLOCK_PIZZA_STEP,
   BLOCK_PIZZABOX_CLOSE,
   BLOCK_PIZZABOX_OPEN,
   BLOCK_SUITAUGMENTOR_INVEST,
   BLOCK_SUITAUGMENTOR_UNLOCK,
   BLOCK_SUITAUGMENTOR_WHOOSH,
   BLOCK_SUITDATABASE_UNLOCK,
   BLOCK_SUITFABRICATOR_PRINT,
   ENTITY_ARROW_GRAPPLE_DISCONNECT,
   ENTITY_ARROW_PUFFERFISH_FLOP,
   ENTITY_ARROW_PUFFERFISH_PRIMED,
   ENTITY_ARROW_VINE_SNAP,
   ENTITY_FIREBALL_EXPLODE,
   ENTITY_FREEZEGRENADE_FREEZE,
   ENTITY_ICICLE_IMPACT,
   ENTITY_SMOKEBOMB_FIZZ,
   ENTITY_WEBROPE_CUT,
   ENTITY_WEB_BOUNCE,
   ITEM_BATTERY_ABSORB,
   ITEM_BATTERY_ATTACH,
   ITEM_BATTERY_DETACH,
   ITEM_BATTERY_ON,
   ITEM_BOW_SHOOT,
   ITEM_CHRONOSRIFLE_SHOOT,
   ITEM_RIPSGUN_SHOOT,
   ITEM_SHIELD_HIT,
   ITEM_SHIELD_THROW,
   ITEM_COLDGUN_AIM,
   ITEM_COLDGUN_GRENADE,
   ITEM_COLDGUN_BEAM_START,
   ITEM_COLDGUN_BEAM_LOOP,
   ITEM_COLDGUN_BEAM_STOP,
   ITEM_GUN_CLICK,
   ITEM_GUN_RELOAD,
   ITEM_GUN_RELOAD_DUAL,
   ITEM_GUN_BERETTA_SWITCH,
   ITEM_GUN_BERETTA_SHOOT,
   ITEM_GUN_DEAGLE_SHOOT,
   MOB_CACTUS_STEP,
   MOB_CREETLE_DEATH,
   MOB_CREETLE_HURT,
   MOB_CREETLE_SAY,
   MOB_CREETLE_STEP,
   MOB_CREETLE_FLY,
   MOB_CREETLE_FLY_BOSNIA,
   MOB_ILLUSIONDRONE_SHOOT,
   MOB_IRONMAN_HURT,
   RANDOM_BATFISH,
   RANDOM_BATFISH_SARCASTIC,
   RANDOM_FIRE_OFF,
   RANDOM_FIRE_ON,
   RANDOM_SPIDER,
   SUIT_BULLET_DEFLECT;

   // fiel: nome do som "fiskheroes:" + name().toLowerCase(Locale.ROOT).replace('_', '.')
   private final String name = "fiskheroes:" + this.name().toLowerCase(Locale.ROOT).replace('_', '.');

   SHSounds() {
   }

   @Override
   public String toString() {
      return this.name;
   }

   /** fiel: SoundType BLOCK_PIZZA do original (break=BLOCK_PIZZA_DIG, step=BLOCK_PIZZA_STEP,
    * demais sons "fiskheroes:pizza" como o SoundType("pizza", 1.0F, 1.0F) do 1.7.10). */
   public static final SoundType BLOCK_PIZZA = new SoundType(1.0F, 1.0F,
      SoundEvent.createVariableRangeEvent(ResourceLocation.parse(SHSounds.BLOCK_PIZZA_DIG.toString())),
      SoundEvent.createVariableRangeEvent(ResourceLocation.parse(SHSounds.BLOCK_PIZZA_STEP.toString())),
      SoundEvent.createVariableRangeEvent(ResourceLocation.parse("fiskheroes:pizza")),
      SoundEvent.createVariableRangeEvent(ResourceLocation.parse("fiskheroes:pizza")),
      SoundEvent.createVariableRangeEvent(ResourceLocation.parse("fiskheroes:pizza")));

   // fiel: registro dos sons (no 1.21.1 via RegisterEvent — mesma chave de som "fiskheroes:*")
   public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, FiskHeroes.MODID);

   static {
      for (SHSounds sound : values()) {
         String path = sound.name.substring("fiskheroes:".length());
         DeferredHolder<SoundEvent, SoundEvent> holder = SOUND_EVENTS.register(path, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.parse(sound.toString())));
         sound.event = holder;
      }
   }

   private DeferredHolder<SoundEvent, SoundEvent> event;

   public SoundEvent getEvent() {
      return this.event.get();
   }
}
