package com.fiskmods.heroes.common.compat;

/** Port fiel da I18n (net.minecraft.client.resources, 1.7.10) — formato identico. */
public class I18n {
   public static String format(String key, Object... args) {
      return net.minecraft.client.resources.language.I18n.get(key, args);
   }
}
