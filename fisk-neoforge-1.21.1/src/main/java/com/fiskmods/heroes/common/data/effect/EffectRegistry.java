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
      EFFECTS.put("minecraft:speed", MobEffects.MOVEMENT_SPEED);
      EFFECTS.put("minecraft:slowness", MobEffects.MOVEMENT_SLOWDOWN);
      EFFECTS.put("minecraft:haste", MobEffects.DIG_SPEED);
      EFFECTS.put("minecraft:mining_fatigue", MobEffects.DIG_SLOWDOWN);
      EFFECTS.put("minecraft:strength", MobEffects.DAMAGE_BOOST);
      EFFECTS.put("minecraft:instant_health", MobEffects.HEAL);
      EFFECTS.put("minecraft:instant_damage", MobEffects.HARM);
      EFFECTS.put("minecraft:jump_boost", MobEffects.JUMP);
      EFFECTS.put("minecraft:nausea", MobEffects.CONFUSION);
      EFFECTS.put("minecraft:regeneration", MobEffects.REGENERATION);
      EFFECTS.put("minecraft:resistance", MobEffects.DAMAGE_RESISTANCE);
      EFFECTS.put("minecraft:fire_resistance", MobEffects.FIRE_RESISTANCE);
      EFFECTS.put("minecraft:water_breathing", MobEffects.WATER_BREATHING);
      EFFECTS.put("minecraft:invisibility", MobEffects.INVISIBILITY);
      EFFECTS.put("minecraft:blindness", MobEffects.BLINDNESS);
      EFFECTS.put("minecraft:night_vision", MobEffects.NIGHT_VISION);
      EFFECTS.put("minecraft:hunger", MobEffects.HUNGER);
      EFFECTS.put("minecraft:weakness", MobEffects.WEAKNESS);
      EFFECTS.put("minecraft:poison", MobEffects.POISON);
      EFFECTS.put("minecraft:wither", MobEffects.WITHER);
      EFFECTS.put("minecraft:health_boost", MobEffects.HEALTH_BOOST);
      EFFECTS.put("minecraft:absorption", MobEffects.ABSORPTION);
      EFFECTS.put("minecraft:saturation", MobEffects.SATURATION);
      EFFECTS.put("fiskheroes:space_breathing", SHPotions.spaceBreathing);
   }
}
