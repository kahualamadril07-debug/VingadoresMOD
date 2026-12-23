package com.fiskmods.fisktag.schematic;

import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.level.level.Level;

public class SchematicAgent {
   public final Schematic schematic;
   public final Level world;
   private final int x;
   private final int y;
   private final int z;

   public SchematicAgent(Schematic schematic, Level world, int x, int y, int z) {
      this.schematic = schematic;
      this.world = world;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public SchematicAgent centered() {
      return new SchematicAgent(this.schematic, this.world, this.x - this.schematic.width / 2, this.y, this.z - this.schematic.length / 2);
   }

   public void execute(SchematicExecutor executor, SchematicOperation op) {
      executor.execute(this, op);
   }

   public void setBlock(int x, int y, int z, Block block, int metadata, int flags) {
      this.world.setBlock(this.x + x, this.y + y, this.z + z, block, metadata, flags);
   }

   public void setBlock(int x, int y, int z, Block block) {
      this.world.setBlock(this.x + x, this.y + y, this.z + z, block);
   }

   public void setBlockMetadataWithNotify(int x, int y, int z, int metadata, int flags) {
      this.world.setBlockMetadataWithNotify(this.x + x, this.y + y, this.z + z, metadata, flags);
   }

   public void addTileEntity(BlockEntity tile) {
      this.world.getChunkFromBlockCoords(tile.xCoord, tile.zCoord).addTileEntity(tile);
   }

   public void addTileEntityFromTag(CompoundTag tag) {
      BlockEntity tile = BlockEntity.createAndLoadEntity(tag);
      if (tile != null) {
         tile.xCoord = tile.xCoord + this.x;
         tile.yCoord = tile.yCoord + this.y;
         tile.zCoord = tile.zCoord + this.z;
         tile.validate();
         this.world.setTileEntity(tile.xCoord, tile.yCoord, tile.zCoord, tile);
      }
   }

   public Block getBlock(int x, int y, int z) {
      return this.world.getBlock(this.x + x, this.y + y, this.z + z);
   }

   public int getBlockMetadata(int x, int y, int z) {
      return this.world.getBlockMetadata(this.x + x, this.y + y, this.z + z);
   }
}
