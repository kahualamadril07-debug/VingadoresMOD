package com.fiskmods.heroes.common.potion;

import com.fiskmods.heroes.SHReflection;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;

public class SHPotions {
   private static Map requirementsMap;
   private static Map amplifiersMap;
   public static MobEffect spaceBreathing;

   public SHPotions() {
   }

   public static void construct() {
      MobEffect[] potionTypes = MobEffect.potionTypes;
      if (potionTypes.length < 128) {
         try {
            Field field = new SHReflection.GenericField<>(MobEffect.class, MobEffect[].class, "field_76425_a", "potionTypes").getField();
            if ((field.getModifiers() & 16) == 16) {
               Field modifiers = Field.class.getDeclaredField("modifiers");
               modifiers.setAccessible(true);
               modifiers.setInt(field, field.getModifiers() & -17);
            }

            field.set(null, new MobEffect[128]);
            System.arraycopy(potionTypes, 0, MobEffect.potionTypes, 0, potionTypes.length);
         } catch (Exception e) {
            throw new RuntimeException("Failed to expand potion array", e);
         }
      }
   }

   public static void register() {
      registerEffects();
      registerEffect(spaceBreathing.id, "0 & 1 & 2 & !3 & 2+6", null);
   }

   public static void registerEffects() {
      spaceBreathing = new PotionSH(85, false, 45695).setIconIndex(0, 0).setPotionName("potion.fiskheroes.spaceBreathing");
   }

   public static void registerEffect(int id, String requirements, String amplifiers) {
      if (requirementsMap == null) {
         requirementsMap = SHReflection.potionRequirementsField.get(null);
      }

      requirementsMap.put(id, requirements);
      if (amplifiers != null) {
         if (amplifiersMap == null) {
            amplifiersMap = SHReflection.potionAmplifiersField.get(null);
         }

         amplifiersMap.put(id, amplifiers);
      }
   }
}
