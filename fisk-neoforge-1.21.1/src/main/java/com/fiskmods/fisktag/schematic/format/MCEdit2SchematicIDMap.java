package com.fiskmods.fisktag.schematic.format;

import java.util.Map;
import net.minecraft.nbt.CompoundTag;

/** Port fiel de MCEdit2SchematicIDMap (fisktag 1.7.10): mapa "BlockIDs" do MCEdit 2. */
public class MCEdit2SchematicIDMap extends AbstractSchematicIDMap {
   public MCEdit2SchematicIDMap(SchematicFormat format) {
      super(format);
   }

   @Override
   protected void readFromTag(CompoundTag tag, Map<Integer, String> idMap) {
      for (String key : tag.getAllKeys()) {
         try {
            int id = Integer.valueOf(key);
            idMap.put(id, tag.getString(key));
         } catch (NumberFormatException var6) {
         }
      }
   }
}
