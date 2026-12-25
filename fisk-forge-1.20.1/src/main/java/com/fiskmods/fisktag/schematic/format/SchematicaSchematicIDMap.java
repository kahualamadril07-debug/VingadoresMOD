package com.fiskmods.fisktag.schematic.format;

import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.IntHashMap;

public class SchematicaSchematicIDMap extends AbstractSchematicIDMap {
   public SchematicaSchematicIDMap(SchematicFormat format) {
      super(format);
   }

   @Override
   protected void readFromTag(CompoundTag tag, IntHashMap idMap) {
      for (String key : tag.getAllKeys()) {
         idMap.addKey(tag.getShort(key), key);
      }
   }
}
