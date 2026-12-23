package com.fiskmods.fisktag.schematic.format;

import java.util.function.Function;
import net.minecraft.nbt.NBTTagCompound;

public enum SchematicFormat {
   UNKNOWN(null, t -> new EmptySchematicIDMap()),
   MCEDIT2("BlockIDs", MCEdit2SchematicIDMap::new),
   SCHEMATICA("SchematicaMapping", SchematicaSchematicIDMap::new);

   public final String tagName;
   private final Function<SchematicFormat, SchematicIDMap> idMapFactory;

   SchematicFormat(String tagName, Function<SchematicFormat, SchematicIDMap> idMapFactory) {
      this.tagName = tagName;
      this.idMapFactory = idMapFactory;
   }

   public SchematicIDMap createIDMap() {
      return this.idMapFactory.apply(this);
   }

   public static SchematicFormat find(NBTTagCompound nbt) {
      for (SchematicFormat format : values()) {
         if (format.tagName != null && nbt.func_150297_b(format.tagName, 10)) {
            return format;
         }
      }

      return UNKNOWN;
   }
}
