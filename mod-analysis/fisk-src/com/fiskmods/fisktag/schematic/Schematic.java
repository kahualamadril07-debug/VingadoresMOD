package com.fiskmods.fisktag.schematic;

import com.fiskmods.fisktag.schematic.format.SchematicFormat;
import com.fiskmods.fisktag.schematic.format.SchematicIDMap;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

public class Schematic {
   public final int width;
   public final int length;
   public final int height;
   private final byte[] blocks;
   private final byte[] data;
   private byte[] addBlocks;
   public final NBTTagList tileEntities;
   public final SchematicFormat format;
   private final SchematicIDMap idMap;

   public Schematic(NBTTagCompound nbt) {
      this.width = nbt.func_74765_d("Width");
      this.length = nbt.func_74765_d("Length");
      this.height = nbt.func_74765_d("Height");
      this.blocks = nbt.func_74770_j("Blocks");
      this.data = nbt.func_74770_j("Data");
      this.tileEntities = nbt.func_150295_c("TileEntities", 10);
      if (nbt.func_150297_b("AddBlocks", 7)) {
         this.addBlocks = nbt.func_74770_j("AddBlocks");
      }

      this.format = SchematicFormat.find(nbt);
      this.idMap = this.format.createIDMap();
      this.idMap.readFromNBT(nbt);
   }

   public static Schematic read(InputStream in) throws IOException {
      return new Schematic(CompressedStreamTools.func_74796_a(in));
   }

   public static Schematic read(File file) throws IOException {
      try (InputStream in = new FileInputStream(file)) {
         return read(in);
      }
   }

   public NBTTagCompound writeToNBT() {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.func_74777_a("Width", (short)this.width);
      nbt.func_74777_a("Length", (short)this.length);
      nbt.func_74777_a("Height", (short)this.height);
      nbt.func_74773_a("Blocks", this.blocks);
      nbt.func_74773_a("Data", this.data);
      nbt.func_74782_a("TileEntities", this.tileEntities);
      this.idMap.writeToNBT(nbt);
      if (this.addBlocks != null) {
         nbt.func_74773_a("AddBlocks", this.addBlocks);
      }

      return nbt;
   }

   public Block get(int id) {
      return id > 0 ? this.idMap.get(id) : Blocks.field_150350_a;
   }

   public int blockAt(int index) {
      return this.addBlocks == null ? this.blocks[index] & 0xFF : this.blocks[index] & 0xFF | this.addBlocks[index / 2] << ((index & 1) == 0 ? 4 : 8) & 3840;
   }

   public int metadataAt(int index) {
      return this.data[index] & 15;
   }

   public int indexOf(int x, int y, int z) {
      return (y * this.length + z) * this.width + x;
   }

   public int blockAt(int x, int y, int z) {
      return this.blockAt(this.indexOf(x, y, z));
   }

   public int metadataAt(int x, int y, int z) {
      return this.metadataAt(this.indexOf(x, y, z));
   }

   public SchematicAgent agent(World world, int x, int y, int z) {
      return new SchematicAgent(this, world, x, y, z);
   }

   public SchematicAgent agent(World world, ChunkCoordinates coords) {
      return this.agent(world, coords.field_71574_a, coords.field_71572_b, coords.field_71573_c);
   }
}
