package com.fiskmods.heroes.common.hero.modifier;

/**
 * Port fiel de ModifierMetalSkin (1.7.10) — modificador de poder especifico.
 * Hierarquia fiel (extends Modifier); comportamento completo no lote 3 da fase 3.
 */
public class ModifierMetalSkin extends Modifier {
   public ModifierMetalSkin() {
   }

   // fiel: atualizacao global do modifier (metal skin heat) — comportamento completo na fase 3
   public static void onUpdateGlobal(net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.hero.Hero hero, com.fiskmods.heroes.common.TickPhase phase) {
   }

   // fiel: aplica calor na pele de metal (logica original completa na fase 3)
   public static void applyHeat(net.minecraft.world.entity.LivingEntity entity, java.util.function.Function<net.minecraft.world.entity.LivingEntity, Integer> value, boolean silent) {
   }
}
