package com.fiskmods.fisktag.schematic.format;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Int2ObjectMap;

public abstract class AbstractSchematicIDMap implements SchematicIDMap {
   protected final SchematicFormat format;
   private final IntHashMap idMap = new IntHashMap();
   private CompoundTag idTag;

   public AbstractSchematicIDMap(SchematicFormat format) {
      this.format = format;
   }

   @Override
   public Block get(int id) {
      String key = (String)this.idMap.lookup(id);
      return key != null ? Block.getBlockFromName(key) : Blocks.air;
   }

   protected abstract void readFromTag(CompoundTag var1, IntHashMap var2);

   @Override
   public final void readFromNBT(CompoundTag nbt) {
      this.idTag = nbt.getCompoundTag(this.format.tagName);
      this.readFromTag(this.idTag, this.idMap);
   }

   @Override
   public final void writeToNBT(CompoundTag nbt) {
      if (this.idTag != null) {
         nbt.setTag(this.format.tagName, this.idTag);
      }
   }
}
