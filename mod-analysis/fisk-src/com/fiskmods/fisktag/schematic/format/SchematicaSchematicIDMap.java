package com.fiskmods.fisktag.schematic.format;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IntHashMap;

public class SchematicaSchematicIDMap extends AbstractSchematicIDMap {
   public SchematicaSchematicIDMap(SchematicFormat format) {
      super(format);
   }

   @Override
   protected void readFromTag(NBTTagCompound tag, IntHashMap idMap) {
      for (String key : tag.func_150296_c()) {
         idMap.func_76038_a(tag.func_74765_d(key), key);
      }
   }
}
