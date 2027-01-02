package com.fiskmods.fisktag.schematic;

import com.fiskmods.fisktag.schematic.format.SchematicFormat;
import com.fiskmods.fisktag.schematic.format.SchematicIDMap;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Port fiel de Schematic (fisktag 1.7.10): dados de um schematic (blocos/data/AddBlocks + tile entities). */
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
      this.tileEntities = nbt.getList("TileEntities", Tag.TAG_COMPOUND);
      if (nbt.contains("AddBlocks", Tag.TAG_BYTE_ARRAY)) {
         this.addBlocks = nbt.getByteArray("AddBlocks");
      }

      this.format = SchematicFormat.find(nbt);
      this.idMap = this.format.createIDMap();
      this.idMap.readFromNBT(nbt);
   }

   public static Schematic read(InputStream in) throws IOException {
      return new Schematic(NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()));
   }

   public static Schematic read(File file) throws IOException {
      try (InputStream in = new FileInputStream(file)) {
         return read(in);
      }
   }

   public CompoundTag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.putShort("Width", (short)this.width);
      nbt.putShort("Length", (short)this.length);
      nbt.putShort("Height", (short)this.height);
      nbt.putByteArray("Blocks", this.blocks);
      nbt.putByteArray("Data", this.data);
      nbt.put("TileEntities", this.tileEntities);
      this.idMap.writeToNBT(nbt);
      if (this.addBlocks != null) {
         nbt.putByteArray("AddBlocks", this.addBlocks);
      }

      return nbt;
   }

   public Block get(int id) {
      return id > 0 ? this.idMap.get(id) : Blocks.AIR;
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

   public SchematicAgent agent(Level world, BlockPos coords) {
      return this.agent(world, coords.getX(), coords.getY(), coords.getZ());
   }
}
