package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.WorldAccessContainer (1.7.10). */
public interface WorldAccessContainer {
   Object getInjectData(Object world, Object info);
   void readData(Object world, Object info, java.util.Map<String, Object> data);
   void writeData(Object world, Object info, java.util.Map<String, Object> data);
}
