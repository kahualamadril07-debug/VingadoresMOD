package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.event.FMLMissingMappingsEvent (1.7.10). */
public class FMLMissingMappingsEvent {
   public java.util.List<MissingMapping> get() { return new java.util.ArrayList<>(); }

   public static class MissingMapping {
      public enum Action { IGNORE, WARN, FAIL, DEFAULT }
      public Object get() { return null; }
      public void warn() { }
      public void ignore() { }
      public void fail() { }
      public String getName() { return ""; }
      public Object type; public Object action;
   }
}
