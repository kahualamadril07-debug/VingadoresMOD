package com.fiskmods.fisktag.schematic;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class SchematicAgent {
   public final Schematic schematic;
   public final World world;
   private final int x;
   private final int y;
   private final int z;

   public SchematicAgent(Schematic schematic, World world, int x, int y, int z) {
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
      this.world.func_147465_d(this.x + x, this.y + y, this.z + z, block, metadata, flags);
   }

   public void setBlock(int x, int y, int z, Block block) {
      this.world.func_147449_b(this.x + x, this.y + y, this.z + z, block);
   }

   public void setBlockMetadataWithNotify(int x, int y, int z, int metadata, int flags) {
      this.world.func_72921_c(this.x + x, this.y + y, this.z + z, metadata, flags);
   }

   public void addTileEntity(TileEntity tile) {
      this.world.func_72938_d(tile.field_145851_c, tile.field_145849_e).func_150813_a(tile);
   }

   public void addTileEntityFromTag(NBTTagCompound tag) {
      TileEntity tile = TileEntity.func_145827_c(tag);
      if (tile != null) {
         tile.field_145851_c = tile.field_145851_c + this.x;
         tile.field_145848_d = tile.field_145848_d + this.y;
         tile.field_145849_e = tile.field_145849_e + this.z;
         tile.func_145829_t();
         this.world.func_147455_a(tile.field_145851_c, tile.field_145848_d, tile.field_145849_e, tile);
      }
   }

   public Block getBlock(int x, int y, int z) {
      return this.world.func_147439_a(this.x + x, this.y + y, this.z + z);
   }

   public int getBlockMetadata(int x, int y, int z) {
      return this.world.func_72805_g(this.x + x, this.y + y, this.z + z);
   }
}
