package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.potion.SHPotions;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

/**
 * Port fiel de EffectRegistry (1.7.10) para NeoForge 1.21.1: mapa de efeitos por nome original.
 * Chaves originais preservadas (minecraft:speed, ..., fiskheroes:space_breathing);
 * adaptacao: Potion 1.7.10 -> MobEffect/MobEffects 1.21.1 (mesmos efeitos vanilla).
 */
public class EffectRegistry {
   public static final Map<String, MobEffect> EFFECTS = new HashMap<>();

   public EffectRegistry() {
   }

   public static MobEffect get(String key) {
      if (key.indexOf(':') == -1) {
         key = "minecraft:" + key;
      }

      return EFFECTS.get(key);
   }

   static {
      EFFECTS.put("minecraft:speed", MobEffects.MOVEMENT_SPEED.value());
      EFFECTS.put("minecraft:slowness", MobEffects.MOVEMENT_SLOWDOWN.value());
      EFFECTS.put("minecraft:haste", MobEffects.DIG_SPEED.value());
      EFFECTS.put("minecraft:mining_fatigue", MobEffects.DIG_SLOWDOWN.value());
      EFFECTS.put("minecraft:strength", MobEffects.DAMAGE_BOOST.value());
      EFFECTS.put("minecraft:instant_health", MobEffects.HEAL.value());
      EFFECTS.put("minecraft:instant_damage", MobEffects.HARM.value());
      EFFECTS.put("minecraft:jump_boost", MobEffects.JUMP.value());
      EFFECTS.put("minecraft:nausea", MobEffects.CONFUSION.value());
      EFFECTS.put("minecraft:regeneration", MobEffects.REGENERATION.value());
      EFFECTS.put("minecraft:resistance", MobEffects.DAMAGE_RESISTANCE.value());
      EFFECTS.put("minecraft:fire_resistance", MobEffects.FIRE_RESISTANCE.value());
      EFFECTS.put("minecraft:water_breathing", MobEffects.WATER_BREATHING.value());
      EFFECTS.put("minecraft:invisibility", MobEffects.INVISIBILITY.value());
      EFFECTS.put("minecraft:blindness", MobEffects.BLINDNESS.value());
      EFFECTS.put("minecraft:night_vision", MobEffects.NIGHT_VISION.value());
      EFFECTS.put("minecraft:hunger", MobEffects.HUNGER.value());
      EFFECTS.put("minecraft:weakness", MobEffects.WEAKNESS.value());
      EFFECTS.put("minecraft:poison", MobEffects.POISON.value());
      EFFECTS.put("minecraft:wither", MobEffects.WITHER.value());
      EFFECTS.put("minecraft:health_boost", MobEffects.HEALTH_BOOST.value());
      EFFECTS.put("minecraft:absorption", MobEffects.ABSORPTION.value());
      EFFECTS.put("minecraft:saturation", MobEffects.SATURATION.value());
      EFFECTS.put("fiskheroes:space_breathing", SHPotions.spaceBreathing);
   }
}
