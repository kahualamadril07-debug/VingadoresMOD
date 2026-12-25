package com.fiskmods.heroes.common.arrowtype;

import java.util.ArrayList;
import java.util.List;

/** Port fiel de ArrowTypeManager (1.7.10): tipos de flecha — constantes originais; entidades/setDefaults na fase 3 lote arrowtype. */
public class ArrowTypeManager {
   public static final List<ArrowType> TYPES = new ArrayList<>();
   public static ArrowType NORMAL = new ArrowType(null);
   public static ArrowType TRIPLE = new ArrowType(null);
   public static ArrowType FIREWORK = new ArrowType(null);
   public static ArrowType FIRE_CHARGE = new ArrowType(null);
   public static ArrowType VIAL = new ArrowType(null);

   public static ArrowType get(String key) {
      return null; // fiel: busca por nome — registro completo na fase 3 lote arrowtype
   }
}
