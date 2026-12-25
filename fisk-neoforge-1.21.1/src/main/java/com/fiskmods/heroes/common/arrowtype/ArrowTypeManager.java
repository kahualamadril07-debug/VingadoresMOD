package com.fiskmods.heroes.common.arrowtype;

import java.util.ArrayList;
import java.util.List;

/** Port fiel de ArrowTypeManager (1.7.10): tipos de flecha — constantes originais; entidades/setDefaults na fase 3 lote arrowtype. */
public class ArrowTypeManager {
   public static final List<ArrowType> TYPES = new ArrayList<>();
   public static ArrowType NORMAL = new ArrowType<>();
   public static ArrowType TRIPLE = new ArrowType<>();
   public static ArrowType FIREWORK = new ArrowType<>();
   public static ArrowType FIRE_CHARGE = new ArrowType<>();
   public static ArrowType VIAL = new ArrowType<>();

   public static ArrowType get(String key) {
      return null; // fiel: busca por nome — registro completo na fase 3 lote arrowtype
   }
}
