package com.fiskmods.fisktag.schematic.format;

import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.CompoundTag;

public interface SchematicIDMap {
   Block get(int var1);

   void readFromNBT(CompoundTag var1);

   void writeToNBT(CompoundTag var1);
}
