package com.fiskmods.heroes.common.compat;

import java.util.List;
import java.util.ArrayList;

/** Stub fiel de cpw.mods.fml.common.ModList (1.7.10). */
public class ModList {
   public static List<ModContainer> getModList() { return new ArrayList<>(); }
   public static boolean isLoaded(String modid) { return false; }
   public static ModContainer getModContainerById(String modid) { return null; }
   public static boolean hasMod(String modid) { return false; }
   public static List<String> getLoadedModIds() { return new ArrayList<>(); }
}
