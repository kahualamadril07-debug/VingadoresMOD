package com.fiskmods.fisktag.schematic.format;

import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.IntHashMap;

public class MCEdit2SchematicIDMap extends AbstractSchematicIDMap {
   public MCEdit2SchematicIDMap(SchematicFormat format) {
      super(format);
   }

   @Override
   protected void readFromTag(CompoundTag tag, IntHashMap idMap) {
      for (String key : tag.getAllKeys()) {
         try {
            int id = Integer.valueOf(key);
            idMap.addKey(id, tag.getString(key));
         } catch (NumberFormatException var6) {
         }
      }
   }
}
