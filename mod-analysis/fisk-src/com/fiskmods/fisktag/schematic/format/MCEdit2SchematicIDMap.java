package com.fiskmods.fisktag.schematic.format;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IntHashMap;

public class MCEdit2SchematicIDMap extends AbstractSchematicIDMap {
   public MCEdit2SchematicIDMap(SchematicFormat format) {
      super(format);
   }

   @Override
   protected void readFromTag(NBTTagCompound tag, IntHashMap idMap) {
      for (String key : tag.func_150296_c()) {
         try {
            int id = Integer.valueOf(key);
            idMap.func_76038_a(id, tag.func_74779_i(key));
         } catch (NumberFormatException var6) {
         }
      }
   }
}
