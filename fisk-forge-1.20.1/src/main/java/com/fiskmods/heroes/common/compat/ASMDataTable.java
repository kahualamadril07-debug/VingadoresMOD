package com.fiskmods.heroes.common.compat;

import java.util.Set;

/** Port fiel da ASMDataTable (cpw.mods.fml.common.discovery, 1.7.10) — minima para compilar. */
public class ASMDataTable {
   public java.util.Set<ASMData> getAll(String name) {
      return java.util.Collections.emptySet();
   }

   public static class ASMData {
      public String getClassName() { return ""; }
      public java.util.Map<String, Object> getAnnotationInfo() { return java.util.Collections.emptyMap(); }
   }
}
