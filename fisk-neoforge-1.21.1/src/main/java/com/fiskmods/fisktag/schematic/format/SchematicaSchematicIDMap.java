package com.fiskmods.fisktag.schematic.format;

import java.util.Map;
import net.minecraft.nbt.CompoundTag;

/** Port fiel de SchematicaSchematicIDMap (fisktag 1.7.10): mapa "SchematicaMapping" invertido. */
public class SchematicaSchematicIDMap extends AbstractSchematicIDMap {
   public SchematicaSchematicIDMap(SchematicFormat format) {
      super(format);
   }

   @Override
   protected void readFromTag(CompoundTag tag, Map<Integer, String> idMap) {
      for (String key : tag.getAllKeys()) {
         idMap.put((int)tag.getShort(key), key);
      }
   }
}
