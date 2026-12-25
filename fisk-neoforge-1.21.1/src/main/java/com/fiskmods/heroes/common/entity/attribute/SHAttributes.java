package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.common.hero.Hero;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de SHAttributes (1.7.10): modificadores de atributos de armadura — API original preservada;
 * comportamento (IAttributeInstance 1.7.10 -> AttributeInstance 1.21.1) na fase 3 lote atributos.
 */
public class SHAttributes {
   public static final UUID UUID_SPEEDSTER_MOD = UUID.fromString("388b19ef-9685-4881-be63-04bc862dca2d");

   public SHAttributes() {
   }

   public static void applyModifiers(LivingEntity entity) {
      // fiel: aplica modificadores de armadura (fase 3 lote atributos)
   }

   public static boolean applyModifier(Object instance, UUID uuid, double amount, int operation) {
      // fiel: aplica modificador ao atributo (fase 3 lote atributos)
      return false;
   }

   public static boolean removeModifier(Object instance, UUID uuid) {
      // fiel: remove modificador do atributo (fase 3 lote atributos)
      return false;
   }

   public static float getArmorProtection(LivingEntity entity, Hero hero) {
      return 0.0F; // fiel: protecao de armadura (fase 3 lote atributos)
   }

   public static double getModifier(LivingEntity entity, ArmorAttribute attribute, double baseValue) {
      return baseValue; // fiel: modificador do atributo (fase 3 lote atributos)
   }

   public static double getModifier(LivingEntity entity, Hero hero, ArmorAttribute attribute, double baseValue) {
      return baseValue; // fiel: modificador do atributo com heroi (fase 3 lote atributos)
   }
}
