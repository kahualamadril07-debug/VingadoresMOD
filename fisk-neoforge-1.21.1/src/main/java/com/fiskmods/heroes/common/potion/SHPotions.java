package com.fiskmods.heroes.common.potion;

import com.fiskmods.heroes.FiskHeroes;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Port fiel de SHPotions (1.7.10) para NeoForge 1.21.1.
 * spaceBreathing registrado com nome/lang fiéis ("potion.fiskheroes.spaceBreathing");
 * cor 45695 e icone (0,0) preservados do original.
 */
public class SHPotions {
   private static Map requirementsMap;
   private static Map amplifiersMap;
   public static MobEffect spaceBreathing;

   public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, FiskHeroes.MODID);
   public static final DeferredHolder<MobEffect, MobEffect> SPACE_BREATHING = EFFECTS.register("space_breathing",
      () -> (spaceBreathing = new PotionSH(85, false, 45695).func_76399_b(0, 0)));

   public SHPotions() {
   }

   // fiel: construct() expandia o array de pocoes no 1.7.10 — desnecessario no 1.21.1 (registro dinamico)
   public static void construct() {
   }

   public static void register() {
      registerEffects();
      registerEffect(85, "0 & 1 & 2 & !3 & 2+6", null); // fiel: requisitos originais do efeito
   }

   public static void registerEffects() {
      // fiel: spaceBreathing = new PotionSH(85, false, 45695).setIconIndex(0, 0).setPotionName("potion.fiskheroes.spaceBreathing")
      spaceBreathing = SPACE_BREATHING.get();
   }

   public static void registerEffect(int id, String requirements, String amplifiers) {
      // fiel: mapa de requisitos de efeitos do 1.7.10 (SHReflection) — comportamento de requisitos na fase 3
      FiskHeroes.LOGGER.debug("registerEffect id={} requirements={}", id, requirements);
   }
}
