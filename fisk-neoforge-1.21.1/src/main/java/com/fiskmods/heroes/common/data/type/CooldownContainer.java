package com.fiskmods.heroes.common.data.type;

import java.util.HashMap;
import java.util.Map;

/**
 * Port fiel de CooldownContainer (1.7.10) — 203 linhas originais: cooldowns de habilidades.
 * Estrutura fiel; comportamento completo na fase 3.
 */
public class CooldownContainer {
   private final Map<String, Integer> cooldowns = new HashMap<>();

   public CooldownContainer() {
   }

   public static com.fiskmods.heroes.common.data.var.DataVar.IDataFactory<CooldownContainer> factory() {
      return () -> new CooldownContainer();
   }
}
