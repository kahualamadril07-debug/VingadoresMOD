package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHTileHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockSuitFabricator extends BaseEntityBlock implements EntityBlock {
   public static final int[][] DIRECTIONS = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};

   public BlockSuitFabricator() {
      super(Material.iron);
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (player.mayBuild(x, y, z, side, player.getMainHandItem())) {
         int metadata = world.getBlockMetadata(x, y, z);
         if (isFront(metadata)) {
            if (isVertical(metadata)) {
               y--;
            } else {
               int dir = HorizontalDirectionalBlock.getDirection(metadata);
               x -= DIRECTIONS[dir][0];
               z -= DIRECTIONS[dir][1];
            }
         }

         BlockEntity tileentity = world.getBlockEntity(x, y, z);
         if (tileentity instanceof TileEntitySuitFabricator) {
            TileEntitySuitFabricator tile = (TileEntitySuitFabricator)tileentity;

            for (int i = 0; i < 4; i++) {
               ItemStack stack = tile.getStackInSlot(12 + i);
               if (stack != null) {
                  if (!player.inventory.addItemStackToInventory(stack)) {
                     player.dropPlayerItemWithRandomChoice(stack, false);
                  }

                  tile.setInventorySlotContents(12 + i, null);
                  tile.sendBlockUpdated();
                  world.updateNeighborsAt(x, y, z, this);
                  return true;
               }
            }

            if (!world.isClientSide) {
               player.openGui("fiskheroes", 3, world, tile.x, tile.y, tile.z);
            }
         }
      }

      return true;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderShape() {
      return -1;
   }

   public boolean canOcclude() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public AABB getShape(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getShape(world, x, y, z);
   }

   public AABB getCollisionShape(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getCollisionShape(world, x, y, z);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      int dir = HorizontalDirectionalBlock.getDirection(metadata);
      float f = 0.0625F;
      float f1 = f * 14.0F;
      if (isVertical(metadata)) {
         if (dir == 0) {
            this.setBlockBounds(0.0F, 0.0F, 1.0F - f1, 1.0F, 1.0F, 1.0F);
         } else if (dir == 1) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, f1, 1.0F, 1.0F);
         } else if (dir == 2) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f1);
         } else {
            this.setBlockBounds(1.0F - f1, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         }
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, f1, 1.0F);
      }
   }

   public void neighborChanged(Level world, int x, int y, int z, Block block) {
      int metadata = world.getBlockMetadata(x, y, z);
      int dir = HorizontalDirectionalBlock.getDirection(metadata);
      boolean flag = isVertical(metadata);
      if (isFront(metadata)) {
         if ((flag ? world.getBlockState(x, y - 1, z) : world.getBlockState(x - DIRECTIONS[dir][0], y, z - DIRECTIONS[dir][1])) != this) {
            world.removeBlock(x, y, z);
         }
      } else if ((flag ? world.getBlockState(x, y + 1, z) : world.getBlockState(x + DIRECTIONS[dir][0], y, z + DIRECTIONS[dir][1])) != this) {
         world.removeBlock(x, y, z);
         if (!world.isClientSide) {
            this.destroy(world, x, y, z, metadata, 0);
         }
      }

      this.onReceiveUpdate(world, x, y, z);
   }

   public void onPlace(Level world, int x, int y, int z) {
      super.onPlace(world, x, y, z);
      this.onReceiveUpdate(world, x, y, z);
   }

   public void onReceiveUpdate(Level world, int x, int y, int z) {
      if (!world.isClientSide) {
         BlockEntity tileentity = world.getBlockEntity(x, y, z);
         if (tileentity instanceof TileEntitySuitFabricator && SHTileHelper.getTileBase(tileentity) == tileentity) {
            TileEntitySuitFabricator tile = (TileEntitySuitFabricator)tileentity;
            int i = world.getBestNeighborSignal(tile.x, tile.y, tile.z);
            if (tile.redstonePower != i) {
               if (i > 1 && tile.redstonePower <= 1) {
                  tile.startPrint();
                  tile.sendBlockUpdated();
               } else if (i == 1) {
                  tile.cycleIndex();
                  world.levelEvent(1000, x, y, z, 0);
               }

               tile.redstonePower = i;
            }
         }
      }
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(Level world, int x, int y, int z, int direction) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (isFront(metadata)) {
         int dir = HorizontalDirectionalBlock.getDirection(metadata);
         BlockEntity tile = isVertical(metadata) ? world.getBlockEntity(x, y - 1, z) : world.getBlockEntity(x - DIRECTIONS[dir][0], y, z - DIRECTIONS[dir][1]);
         return tile instanceof TileEntitySuitFabricator ? TileEntitySuitFabricator.calcRedstoneFromProgress(((TileEntitySuitFabricator)tile).printTime) : 0;
      } else {
         return AbstractContainerMenu.calcRedstoneFromInventory((Container)world.getBlockEntity(x, y, z));
      }
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return isFront(metadata) ? Item.getItemById(0) : super.getCloneItemStack(metadata, random, fortune);
   }

   public void dropResources(Level world, int x, int y, int z, int metadata, float dropChance, int fortune) {
      if (!isFront(metadata)) {
         super.dropResources(world, x, y, z, metadata, dropChance, 0);
      }
   }

   public int getMobilityFlag() {
      return 1;
   }

   public void onBlockHarvested(Level world, int x, int y, int z, int metadata, Player player) {
      if (player.getAbilities.instabuild && isFront(metadata)) {
         if (isVertical(metadata)) {
            y--;
         } else {
            int dir = HorizontalDirectionalBlock.getDirection(metadata);
            x -= DIRECTIONS[dir][0];
            z -= DIRECTIONS[dir][1];
         }

         if (world.getBlockState(x, y, z) == this) {
            world.removeBlock(x, y, z);
         }
      }
   }

   public void onRemove(Level world, int x, int y, int z, Block block, int metadata) {
      FiskServerUtils.dropItems(world, x, y, z);
      world.updateNeighborsAboutBlockChange(x, y, z, block);
      super.onRemove(world, x, y, z, block, metadata);
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return isFront(metadata) ? null : new TileEntitySuitFabricator();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return (this == ModBlocks.cosmicFabricator ? ModBlocks.tutridiumBlock : Blocks.iron_block).getIcon(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
   }

   public static boolean isVertical(int metadata) {
      return (metadata & 4) != 0;
   }

   public static boolean isFront(int metadata) {
      return (metadata & 8) != 0;
   }
}
