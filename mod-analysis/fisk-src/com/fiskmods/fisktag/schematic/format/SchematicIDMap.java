package com.fiskmods.fisktag.schematic.format;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

public interface SchematicIDMap {
   Block get(int var1);

   void readFromNBT(NBTTagCompound var1);

   void writeToNBT(NBTTagCompound var1);
}
