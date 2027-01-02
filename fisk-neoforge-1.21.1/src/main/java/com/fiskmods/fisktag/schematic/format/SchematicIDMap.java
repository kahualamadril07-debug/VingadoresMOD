package com.fiskmods.fisktag.schematic.format;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;

/** Port fiel de SchematicIDMap (fisktag 1.7.10): mapa id numérico → bloco de um formato de schematic. */
public interface SchematicIDMap {
   Block get(int var1);

   void readFromNBT(CompoundTag var1);

   void writeToNBT(CompoundTag var1);
}
