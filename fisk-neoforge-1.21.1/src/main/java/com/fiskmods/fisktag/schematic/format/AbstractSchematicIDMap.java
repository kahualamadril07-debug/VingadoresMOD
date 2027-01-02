package com.fiskmods.fisktag.schematic.format;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Port fiel de AbstractSchematicIDMap (fisktag 1.7.10).
 * NOTA (1.21.1): IntHashMap vira HashMap; Block.func_149684_b (getBlockFromName) vira
 * BuiltInRegistries.BLOCK.get(ResourceLocation) (AIR quando ausente, como o fallback original).
 */
public abstract class AbstractSchematicIDMap implements SchematicIDMap {
   protected final SchematicFormat format;
   private final Map<Integer, String> idMap = new HashMap<>();
   private CompoundTag idTag;

   public AbstractSchematicIDMap(SchematicFormat format) {
      this.format = format;
   }

   @Override
   public Block get(int id) {
      String key = this.idMap.get(id);
      ResourceLocation parsed = key != null ? ResourceLocation.tryParse(key) : null;
      return parsed != null ? BuiltInRegistries.BLOCK.get(parsed) : Blocks.AIR;
   }

   protected abstract void readFromTag(CompoundTag var1, Map<Integer, String> var2);

   @Override
   public final void readFromNBT(CompoundTag nbt) {
      this.idTag = nbt.getCompound(this.format.tagName);
      this.readFromTag(this.idTag, this.idMap);
   }

   @Override
   public final void writeToNBT(CompoundTag nbt) {
      if (this.idTag != null) {
         nbt.put(this.format.tagName, this.idTag);
      }
   }
}
