package com.fiskmods.heroes.common.villager;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructureBoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureComponent;
import net.minecraft.world.level.levelgen.structure.structures.VillageStructure;
import net.minecraft.world.level.levelgen.structure.StructureVillagePieces.Village;
import net.minecraftforge.common.ChestGenHooks;

public class StructurePizzeria extends Village {
   private boolean hasMadeChest;
   private boolean hasMadePizza;

   public StructurePizzeria() {
   }

   public StructurePizzeria(Start start, int type, Random random, StructureBoundingBox bb, int dir) {
      super(start, type);
      this.coordBaseMode = dir;
      this.boundingBox = bb;
   }

   public static StructurePizzeria func_74915_a(Start start, List pieces, Random random, int minX, int minY, int minZ, int dir, int type) {
      StructureBoundingBox bb = StructureBoundingBox.getComponentToAddBoundingBox(minX, minY, minZ, 0, 0, 0, 11, 7, 12, dir);
      return canVillageGoDeeper(bb) && StructureComponent.findIntersecting(pieces, bb) == null ? new StructurePizzeria(start, type, random, bb, dir) : null;
   }

   protected void writeStructureToNBT(CompoundTag nbt) {
      super.writeStructureToNBT(nbt);
      nbt.putBoolean("Chest", this.hasMadeChest);
      nbt.putBoolean("Pizza", this.hasMadePizza);
   }

   protected void readStructureFromNBT(CompoundTag nbt) {
      super.readStructureFromNBT(nbt);
      this.hasMadeChest = nbt.getBoolean("Chest");
      this.hasMadePizza = nbt.getBoolean("Pizza");
   }

   public boolean addComponentParts(Level world, Random random, StructureBoundingBox bb) {
      if (this.field_143015_k < 0) {
         this.field_143015_k = this.getAverageGroundLevel(world, bb);
         if (this.field_143015_k < 0) {
            return true;
         }

         this.getBoundingBox().offset(0, this.field_143015_k - this.getBoundingBox().maxY + 7 - 1, 0);
      }

      this.fillWithBlocks(world, bb, 0, 1, 0, 10, 5, 11, Blocks.air, Blocks.air, false);
      this.fillWithBlocks(world, bb, 0, 0, 4, 10, 0, 11, Blocks.cobblestone, Blocks.cobblestone, false);
      this.fillWithBlocks(world, bb, 1, 0, 0, 6, 0, 4, Blocks.cobblestone, Blocks.cobblestone, false);
      this.fillWithBlocks(world, bb, 7, -1, 0, 9, -1, 2, Blocks.gravel, Blocks.gravel, false);
      this.fillWithBlocks(world, bb, 7, 0, 0, 9, 0, 2, Blocks.air, Blocks.air, false);
      int i = this.getMetadataWithOffset(Blocks.stone_stairs, 3);
      this.fillWithMetadataBlocks(world, bb, 8, 0, 3, 9, 0, 3, Blocks.stone_stairs, i, Blocks.stone_stairs, i, false);
      i = this.getMetadataWithOffset(Blocks.stone_stairs, 1);
      this.fillWithMetadataBlocks(world, bb, 6, 0, 1, 6, 0, 2, Blocks.stone_stairs, i, Blocks.stone_stairs, i, false);
      this.placeBlockAtCurrentPosition(world, Blocks.cobblestone, 0, 7, 0, 3, bb);
      this.fillWithBlocks(world, bb, 0, 6, 3, 10, 6, 11, Blocks.stone_slab, Blocks.stone_slab, false);
      this.fillWithBlocks(world, bb, 1, 6, 4, 9, 6, 10, Blocks.air, Blocks.air, false);
      this.fillWithBlocks(world, bb, 0, 5, 4, 10, 5, 11, Blocks.log, Blocks.log, false);
      this.fillWithBlocks(world, bb, 1, 5, 4, 9, 5, 10, Blocks.double_stone_slab, Blocks.double_stone_slab, false);
      this.fillWithBlocks(world, bb, 0, 4, 4, 10, 4, 11, Blocks.cobblestone, Blocks.cobblestone, false);
      this.fillWithBlocks(world, bb, 1, 4, 6, 9, 4, 10, Blocks.air, Blocks.air, false);
      i = this.getMetadataWithOffset(Blocks.oak_stairs, 7);
      this.fillWithMetadataBlocks(world, bb, 0, 5, 3, 10, 5, 3, Blocks.oak_stairs, i, Blocks.oak_stairs, i, false);
      this.fillWithBlocks(world, bb, 0, 1, 4, 0, 4, 4, Blocks.log, Blocks.log, false);
      this.fillWithBlocks(world, bb, 0, 1, 11, 0, 4, 11, Blocks.log, Blocks.log, false);
      this.fillWithBlocks(world, bb, 10, 1, 4, 10, 4, 4, Blocks.log, Blocks.log, false);
      this.fillWithBlocks(world, bb, 10, 1, 11, 10, 4, 11, Blocks.log, Blocks.log, false);
      this.fillWithBlocks(world, bb, 7, 1, 4, 7, 3, 5, Blocks.cobblestone, Blocks.cobblestone, false);
      this.fillWithBlocks(world, bb, 1, 1, 5, 6, 3, 5, Blocks.log, Blocks.log, false);
      this.fillWithBlocks(world, bb, 1, 2, 5, 6, 3, 5, Blocks.glass_pane, Blocks.glass_pane, false);
      this.fillWithBlocks(world, bb, 2, 2, 5, 2, 3, 5, Blocks.planks, Blocks.planks, false);
      this.fillWithBlocks(world, bb, 5, 2, 5, 5, 3, 5, Blocks.planks, Blocks.planks, false);
      this.fillWithBlocks(world, bb, 8, 3, 4, 9, 3, 4, Blocks.planks, Blocks.planks, false);
      this.fillWithBlocks(world, bb, 1, 1, 11, 9, 4, 11, Blocks.cobblestone, Blocks.cobblestone, false);
      this.fillWithBlocks(world, bb, 6, 1, 11, 9, 3, 11, Blocks.planks, Blocks.planks, false);
      this.placeBlockAtCurrentPosition(world, Blocks.glass_pane, 0, 8, 2, 11, bb);
      this.fillWithBlocks(world, bb, 0, 1, 5, 0, 3, 10, Blocks.planks, Blocks.planks, false);
      this.placeBlockAtCurrentPosition(world, Blocks.glass_pane, 0, 0, 2, 7, bb);
      this.fillWithBlocks(world, bb, 10, 1, 5, 10, 3, 10, Blocks.planks, Blocks.planks, false);
      this.placeBlockAtCurrentPosition(world, Blocks.glass_pane, 0, 10, 2, 9, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.glass_pane, 0, 10, 2, 6, bb);
      if (!this.hasMadeChest) {
         i = this.getYWithOffset(1);
         int j = this.getXWithOffset(1, 6);
         int k = this.getZWithOffset(1, 6);
         if (bb.isVecInside(j, i, k)) {
            this.hasMadeChest = true;
            this.generateStructureChestContents(
               world, bb, random, 1, 1, 6, ChestGenHooks.getItems("fiskheroes.pizzeriaChest", random), ChestGenHooks.getCount("fiskheroes.pizzeriaChest", random)
            );
         }
      }

      if (!this.hasMadePizza) {
         i = this.getYWithOffset(2);
         int j = this.getXWithOffset(1, 8);
         int k = this.getZWithOffset(1, 8);
         if (bb.isVecInside(j, i, k)) {
            if (world.getBlockState(j, i, k) != ModBlocks.pizza) {
               world.setBlock(j, i, k, ModBlocks.pizza, 0, 2);
               TileEntityPizza tile = (TileEntityPizza)world.getBlockEntity(j, i, k);
               if (tile != null) {
                  tile.pizza = Pizza.generate(random, 1 + random.nextInt(3));
               }
            }

            this.hasMadePizza = true;
         }
      }

      this.fillWithBlocks(world, bb, 1, 1, 9, 3, 4, 10, Blocks.brick_block, Blocks.brick_block, false);
      this.fillWithBlocks(world, bb, 2, 5, 9, 2, 6, 9, Blocks.brick_block, Blocks.brick_block, false);
      this.placeBlockAtCurrentPosition(world, Blocks.cobblestone_wall, 0, 2, 7, 9, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.brick_stairs, this.getMetadataWithOffset(Blocks.brick_stairs, 5), 4, 4, 9, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.brick_stairs, this.getMetadataWithOffset(Blocks.brick_stairs, 5), 4, 4, 10, bb);
      i = this.getMetadataWithOffset(Blocks.brick_stairs, 7);
      this.fillWithMetadataBlocks(world, bb, 1, 4, 8, 4, 4, 8, Blocks.brick_stairs, i, Blocks.brick_stairs, i, false);
      this.placeBlockAtCurrentPosition(world, ModBlocks.pizzaOven, this.getMetadataWithOffset(ModBlocks.pizzaOven, 0), 2, 2, 9, bb);
      this.fillWithMetadataBlocks(world, bb, 1, 1, 8, 3, 1, 8, Blocks.stone_slab, 8, Blocks.stone_slab, 8, false);
      this.fillWithBlocks(world, bb, 5, 1, 7, 5, 1, 10, Blocks.double_stone_slab, Blocks.double_stone_slab, false);
      this.placeBlockAtCurrentPosition(world, Blocks.planks, 0, 9, 1, 10, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 3), 8, 1, 10, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 0), 9, 1, 9, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 8, 1, 9, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, 8, 2, 9, bb);
      this.fillWithBlocks(world, bb, 1, 1, 0, 1, 2, 0, Blocks.fence, Blocks.fence, false);
      this.fillWithBlocks(world, bb, 6, 1, 0, 6, 2, 0, Blocks.fence, Blocks.fence, false);
      this.fillWithMetadataBlocks(world, bb, 1, 3, 0, 6, 3, 1, Blocks.wool, 13, Blocks.wool, 13, false);
      this.fillWithMetadataBlocks(world, bb, 1, 4, 2, 6, 4, 3, Blocks.wool, 13, Blocks.wool, 13, false);
      this.placeDoorAtCurrentPosition(world, bb, random, 9, 1, 4, this.getMetadataWithOffset(Blocks.wooden_door, 3));
      this.placeDoorAtCurrentPosition(world, bb, random, 8, 1, 4, this.getMetadataWithOffset(Blocks.wooden_door, 3));

      for (int var13 = 0; var13 < 2; var13++) {
         int j = var13 * 2;
         this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 2 + j, 1, 2 + j, bb);
         this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, 2 + j, 2, 2 + j, bb);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 1), 1 + j, 1, 2 + j, bb);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 0), 3 + j, 1, 2 + j, bb);
      }

      this.fillWithBlocks(world, bb, 8, 3, 5, 9, 3, 5, Blocks.torch, Blocks.torch, false);
      this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 5, 3, 10, bb);
      this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 3, 7, bb);

      for (int var14 = 0; var14 <= 11; var14++) {
         for (int j = 0; j <= 12; j++) {
            if (j == 2 && var14 == 9) {
               this.clearCurrentPositionBlocksUpwards(world, j, 8, var14, bb);
            } else {
               this.clearCurrentPositionBlocksUpwards(world, j, 7, var14, bb);
            }

            if (var14 > 3 || j > 0 && j < 11) {
               this.func_151554_b(world, Blocks.cobblestone, 0, j, -1, var14, bb);
            }
         }
      }

      this.spawnVillagers(world, bb, 2, 1, 7, 1);
      return true;
   }

   protected int getVillagerType(int num) {
      return SHVillagers.PIZZA_CHEF_ID;
   }

   protected int getMetadataWithOffset(Block block, int metadata) {
      if (StairBlock.isBlockStairs(block)) {
         int[][] m = new int[][]{{0, 1, 3, 2}, {2, 3, 0, 1}, {0, 1, 2, 3}, {2, 3, 1, 0}};
         return m[this.coordBaseMode & 3][metadata & 3] | metadata & 4;
      } else {
         return super.getMetadataWithOffset(block, metadata);
      }
   }
}
