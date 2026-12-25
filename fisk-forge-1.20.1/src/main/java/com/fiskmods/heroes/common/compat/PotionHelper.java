package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.potion.PotionHelper (1.7.10) — removida no 1.20.1. */
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PotionHelper {
   public static final Map potionRequirements = new HashMap();
   public static final Map potionAmplifiers = new HashMap();

   public static String calcPotionAmplifier(int... ids) { return ""; }
   public static int calcPotionLiquidColor(int... ids) { return 0; }
   public static boolean getAreAmbient(int... ids) { return false; }
   public static List<Object> getPotionEffects(int... ids) { return java.util.Collections.emptyList(); }
}
