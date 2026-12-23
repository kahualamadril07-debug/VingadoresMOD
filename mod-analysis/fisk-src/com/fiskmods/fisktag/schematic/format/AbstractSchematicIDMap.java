package com.fiskmods.fisktag.schematic.format;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IntHashMap;

public abstract class AbstractSchematicIDMap implements SchematicIDMap {
   protected final SchematicFormat format;
   private final IntHashMap idMap = new IntHashMap();
   private NBTTagCompound idTag;

   public AbstractSchematicIDMap(SchematicFormat format) {
      this.format = format;
   }

   @Override
   public Block get(int id) {
      String key = (String)this.idMap.func_76041_a(id);
      return key != null ? Block.func_149684_b(key) : Blocks.field_150350_a;
   }

   protected abstract void readFromTag(NBTTagCompound var1, IntHashMap var2);

   @Override
   public final void readFromNBT(NBTTagCompound nbt) {
      this.idTag = nbt.func_74775_l(this.format.tagName);
      this.readFromTag(this.idTag, this.idMap);
   }

   @Override
   public final void writeToNBT(NBTTagCompound nbt) {
      if (this.idTag != null) {
         nbt.func_74782_a(this.format.tagName, this.idTag);
      }
   }
}
