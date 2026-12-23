package com.fiskmods.fisktag.schematic.format;

import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.CompoundTag;

public class EmptySchematicIDMap implements SchematicIDMap {
   public EmptySchematicIDMap() {
   }

   @Override
   public Block get(int id) {
      return Block.getBlockById(id);
   }

   @Override
   public void readFromNBT(CompoundTag nbt) {
   }

   @Override
   public void writeToNBT(CompoundTag nbt) {
   }
}
