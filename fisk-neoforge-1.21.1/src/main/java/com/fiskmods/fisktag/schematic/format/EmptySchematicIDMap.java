package com.fiskmods.fisktag.schematic.format;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;

/**
 * Port fiel de EmptySchematicIDMap (fisktag 1.7.10): formato sem mapa (ids numéricos diretos).
 * NOTA (1.21.1): Block.func_149729_e (getBlockById numérico do 1.7) vira
 * BuiltInRegistries.BLOCK.byId — os ids de registro modernos não são os ids alfa do formato.
 */
public class EmptySchematicIDMap implements SchematicIDMap {
   public EmptySchematicIDMap() {
   }

   @Override
   public Block get(int id) {
      return BuiltInRegistries.BLOCK.byId(id);
   }

   @Override
   public void readFromNBT(CompoundTag nbt) {
   }

   @Override
   public void writeToNBT(CompoundTag nbt) {
   }
}
