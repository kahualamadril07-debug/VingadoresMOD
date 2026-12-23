package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.potion.SHPotions;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;

public class EffectRegistry {
   public static final Map<String, MobEffect> EFFECTS = new HashMap<>();

   public EffectRegistry() {
   }

   public static MobEffect get(String key) {
      if (key.indexOf(58) == -1) {
         key = "minecraft:" + key;
      }

      return EFFECTS.get(key);
   }

   static {
      EFFECTS.put("minecraft:speed", MobEffect.moveSpeed);
      EFFECTS.put("minecraft:slowness", MobEffect.moveSlowdown);
      EFFECTS.put("minecraft:haste", MobEffect.digSpeed);
      EFFECTS.put("minecraft:mining_fatigue", MobEffect.digSlowdown);
      EFFECTS.put("minecraft:strength", MobEffect.damageBoost);
      EFFECTS.put("minecraft:instant_health", MobEffect.heal);
      EFFECTS.put("minecraft:instant_damage", MobEffect.harm);
      EFFECTS.put("minecraft:jump_boost", MobEffect.jump);
      EFFECTS.put("minecraft:nausea", MobEffect.confusion);
      EFFECTS.put("minecraft:regeneration", MobEffect.regeneration);
      EFFECTS.put("minecraft:resistance", MobEffect.resistance);
      EFFECTS.put("minecraft:fire_resistance", MobEffect.fireResistance);
      EFFECTS.put("minecraft:water_breathing", MobEffect.waterBreathing);
      EFFECTS.put("minecraft:invisibility", MobEffect.invisibility);
      EFFECTS.put("minecraft:blindness", MobEffect.blindness);
      EFFECTS.put("minecraft:night_vision", MobEffect.nightVision);
      EFFECTS.put("minecraft:hunger", MobEffect.hunger);
      EFFECTS.put("minecraft:weakness", MobEffect.weakness);
      EFFECTS.put("minecraft:poison", MobEffect.poison);
      EFFECTS.put("minecraft:wither", MobEffect.wither);
      EFFECTS.put("minecraft:health_boost", MobEffect.healthBoost);
      EFFECTS.put("minecraft:absorption", MobEffect.absorption);
      EFFECTS.put("minecraft:saturation", MobEffect.saturation);
      EFFECTS.put("fiskheroes:space_breathing", SHPotions.spaceBreathing);
   }
}
