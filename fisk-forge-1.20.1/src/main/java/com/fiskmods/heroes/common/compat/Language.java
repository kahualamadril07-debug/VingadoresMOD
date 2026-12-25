package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.util.Locale/Language (1.7.10). */
import java.util.HashMap;
import java.util.Map;

public class Language {
   private static final Language INSTANCE = new Language();
   private final Map properties = new HashMap();

   public static Language instance() { return INSTANCE; }
   public String getLocalName(String key) { return key; }
   public static String getLocalNameText(String key, Object... args) { return key; }
   public boolean isLanguageActive() { return true; }
   public Map getProperties() { return this.properties; }
}
