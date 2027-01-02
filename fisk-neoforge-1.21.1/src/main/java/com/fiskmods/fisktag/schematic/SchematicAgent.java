package com.fiskmods.fisktag.schematic;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Port fiel de SchematicAgent (fisktag 1.7.10): acesso ao mundo ancorado numa origem.
 *
 * <p>NOTA (1.21.1): não há metadata de bloco no 1.21.1 — setBlock com metadata e
 * setBlockMetadataWithNotify aplicam o defaultBlockState (a conversão metadata→blockstate
 * é dos executors, adiados com o lote do servidor); getBlockMetadata devolve 0.
 * addTileEntityFromTag usa BlockEntity.loadStatic com o estado atual da posição.</p>
 */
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

   public BlockPos getWorldPos(int x, int y, int z) {
      return new BlockPos(this.x + x, this.y + y, this.z + z);
   }

   public void execute(SchematicExecutor executor, SchematicOperation op) {
      executor.execute(this, op);
   }

   public void setBlock(int x, int y, int z, Block block, int metadata, int flags) {
      // NOTA (1.21.1): metadata sem equivalente — ver javadoc da classe
      this.world.setBlock(new BlockPos(this.x + x, this.y + y, this.z + z), block.defaultBlockState(), flags);
   }

   public void setBlock(int x, int y, int z, Block block) {
      this.world.setBlock(new BlockPos(this.x + x, this.y + y, this.z + z), block.defaultBlockState(), 3);
   }

   public void setBlockMetadataWithNotify(int x, int y, int z, int metadata, int flags) {
      // NOTA (1.21.1): sem metadata no 1.21.1 — conversão é dos executors adiados
   }

   public void addTileEntity(BlockEntity tile) {
      BlockPos pos = tile.getBlockPos();
      if (this.world.getBlockEntity(pos) != null) {
         this.world.setBlockEntity(tile);
      }
   }

   public void addTileEntityFromTag(CompoundTag tag) {
      CompoundTag copy = tag.copy();
      copy.putInt("x", copy.getInt("x") + this.x);
      copy.putInt("y", copy.getInt("y") + this.y);
      copy.putInt("z", copy.getInt("z") + this.z);
      BlockPos pos = new BlockPos(copy.getInt("x"), copy.getInt("y"), copy.getInt("z"));
      BlockEntity tile = BlockEntity.loadStatic(pos, this.world.getBlockState(pos), copy, this.world.registryAccess());
      if (tile != null) {
         this.world.setBlockEntity(tile);
      }
   }

   public Block getBlock(int x, int y, int z) {
      return this.world.getBlockState(new BlockPos(this.x + x, this.y + y, this.z + z)).getBlock();
   }

   public int getBlockMetadata(int x, int y, int z) {
      // NOTA (1.21.1): sem metadata no 1.21.1 — ver javadoc da classe
      return 0;
   }
}
