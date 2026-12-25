package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.event.FMLPreInitializationEvent (1.7.10). */
import java.io.File;

public class FMLPreInitializationEvent extends Event {
   public File getModConfigurationDirectory() { return new File("."); }
   public File getSuggestedConfigurationFile() { return new File("config.cfg"); }
   public Object getModLog() { return null; }
   public String getModVersion() { return ""; }
   public File getSourceFile() { return new File("."); }
   public Object getAsmData() { return null; }
}
