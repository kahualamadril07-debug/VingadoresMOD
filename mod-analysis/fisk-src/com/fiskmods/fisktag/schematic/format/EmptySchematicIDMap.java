package com.fiskmods.fisktag.schematic.format;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

public class EmptySchematicIDMap implements SchematicIDMap {
   public EmptySchematicIDMap() {
   }

   @Override
   public Block get(int id) {
      return Block.func_149729_e(id);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
   }
}
