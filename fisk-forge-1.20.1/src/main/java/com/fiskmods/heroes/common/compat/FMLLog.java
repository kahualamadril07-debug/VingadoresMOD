package com.fiskmods.heroes.common.compat;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Stub fiel de cpw.mods.fml.common.FMLLog (1.7.10). */
public class FMLLog {
   public static final Logger log = LogManager.getLogger("FML");
   public static void fine(String format, Object... data) { log.info(format, data); }
   public static void info(String format, Object... data) { log.info(format, data); }
   public static void warn(String format, Object... data) { log.warn(format, data); }
   public static void warning(String format, Object... data) { log.warn(format, data); }
   public static void severe(String format, Object... data) { log.error(format, data); }
   public static void severeThrowable(String format, Throwable t, Object... data) { log.error(format, data); }
   public static void log(int level, String format, Object... data) { log.info(format, data); }
}
