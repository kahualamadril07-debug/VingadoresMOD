package com.fiskmods.fisktag.schematic.format;

import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Port fiel de SchematicFormat (fisktag 1.7.10): formatos de arquivo de schematic reconhecidos pela tag de mapeamento. */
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

   public static SchematicFormat find(CompoundTag nbt) {
      for (SchematicFormat format : values()) {
         if (format.tagName != null && nbt.contains(format.tagName, Tag.TAG_COMPOUND)) {
            return format;
         }
      }

      return UNKNOWN;
   }
}
