package com.fiskmods.fisktag.schematic;

import com.fiskmods.fisktag.schematic.format.SchematicFormat;
import com.fiskmods.fisktag.schematic.format.SchematicIDMap;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.level.Level;

public class Schematic {
   public final int width;
   public final int length;
   public final int height;
   private final byte[] blocks;
   private final byte[] data;
   private byte[] addBlocks;
   public final ListTag tileEntities;
   public final SchematicFormat format;
   private final SchematicIDMap idMap;

   public Schematic(CompoundTag nbt) {
      this.width = nbt.getShort("Width");
      this.length = nbt.getShort("Length");
      this.height = nbt.getShort("Height");
      this.blocks = nbt.getByteArray("Blocks");
      this.data = nbt.getByteArray("Data");
      this.tileEntities = nbt.getTagList("TileEntities", 10);
      if (nbt.hasKey("AddBlocks", 7)) {
         this.addBlocks = nbt.getByteArray("AddBlocks");
      }

      this.format = SchematicFormat.find(nbt);
      this.idMap = this.format.createIDMap();
      this.idMap.readFromNBT(nbt);
   }

   public static Schematic read(InputStream in) throws IOException {
      return new Schematic(CompressedStreamTools.readCompressed(in));
   }

   public static Schematic read(File file) throws IOException {
      try (InputStream in = new FileInputStream(file)) {
         return read(in);
      }
   }

   public CompoundTag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.setShort("Width", (short)this.width);
      nbt.setShort("Length", (short)this.length);
      nbt.setShort("Height", (short)this.height);
      nbt.setByteArray("Blocks", this.blocks);
      nbt.setByteArray("Data", this.data);
      nbt.setTag("TileEntities", this.tileEntities);
      this.idMap.writeToNBT(nbt);
      if (this.addBlocks != null) {
         nbt.setByteArray("AddBlocks", this.addBlocks);
      }

      return nbt;
   }

   public Block get(int id) {
      return id > 0 ? this.idMap.get(id) : Blocks.air;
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

   public SchematicAgent agent(Level world, int x, int y, int z) {
      return new SchematicAgent(this, world, x, y, z);
   }

   public SchematicAgent agent(Level world, ChunkCoordinates coords) {
      return this.agent(world, coords.posX, coords.posY, coords.posZ);
   }
}
