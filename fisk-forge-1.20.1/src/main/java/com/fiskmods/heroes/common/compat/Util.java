package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.Util (1.7.10) com OperatingSystem. */
public class Util {
   public enum OperatingSystem { LINUX, SOLARIS, WINDOWS, OSX, UNKNOWN }

   public static OperatingSystem getOperatingSystem() { return OperatingSystem.UNKNOWN; }
   public static OperatingSystem func_110647_a() { return OperatingSystem.UNKNOWN; }
   public static long getMillis() { return System.currentTimeMillis(); }
   public static String getPlatform() { return "unknown"; }
}
