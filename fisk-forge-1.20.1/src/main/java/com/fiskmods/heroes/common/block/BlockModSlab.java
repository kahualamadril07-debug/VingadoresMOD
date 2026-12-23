package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockSlab;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Facing;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public abstract class BlockModSlab extends BlockSlab {
   private final Block blockType;
   private final Supplier<Block> singleSlab;

   public BlockModSlab(boolean flag, Material material, Block block, Supplier<Block> slab) {
      super(flag, material);
      this.useNeighborBrightness = true;
      this.blockType = block;
      this.singleSlab = slab;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      if (this.isFullBlock && (metadata & 8) != 0) {
         side = 1;
      }

      return this.blockType.getBlockTextureFromSide(side);
   }

   public Item getItemDropped(int metadata, Random rand, int fortune) {
      return Item.getItemFromBlock(this.singleSlab.get());
   }

   protected ItemStack createStackedBlock(int metadata) {
      return new ItemStack(Item.getItemFromBlock(this.singleSlab.get()), 2, metadata & 7);
   }

   public String getFullSlabName(int metadata) {
      return super.getUnlocalizedName();
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeModeTab tab, List list) {
      if (!this.isFullBlock) {
         list.add(new ItemStack(item));
      }
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(this.singleSlab.get());
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(BlockGetter world, int x, int y, int z, int side) {
      if (this.isFullBlock) {
         return super.shouldSideBeRendered(world, x, y, z, side);
      }

      if (side != 1 && side != 0 && !super.shouldSideBeRendered(world, x, y, z, side)) {
         return false;
      }

      int x1 = x + Facing.offsetsXForSide[Facing.oppositeSide[side]];
      int y1 = y + Facing.offsetsYForSide[Facing.oppositeSide[side]];
      int z1 = z + Facing.offsetsZForSide[Facing.oppositeSide[side]];
      boolean flag = (world.getBlockMetadata(x1, y1, z1) & 8) != 0;
      return flag
         ? (
            side == 0
               ? true
               : (
                  side == 1 && super.shouldSideBeRendered(world, x, y, z, side)
                     ? true
                     : !this.func_150003_a(world.getBlock(x, y, z)) || (world.getBlockMetadata(x, y, z) & 8) == 0
               )
         )
         : (
            side == 1
               ? true
               : (
                  side == 0 && super.shouldSideBeRendered(world, x, y, z, side)
                     ? true
                     : !this.func_150003_a(world.getBlock(x, y, z)) || (world.getBlockMetadata(x, y, z) & 8) != 0
               )
         );
   }

   @SideOnly(Side.CLIENT)
   private boolean func_150003_a(Block block) {
      return block == this.singleSlab.get();
   }

   public void registerIcons(IIconRegister iconRegister) {
   }

   public static class MoonBricks extends BlockModSlab {
      public MoonBricks(boolean flag) {
         super(flag, Material.rock, ModBlocks.lunarRockBricks, () -> ModBlocks.lunarRockBrickSlab);
      }
   }

   public static class MoonCobble extends BlockModSlab {
      public MoonCobble(boolean flag) {
         super(flag, Material.rock, ModBlocks.cobbledLunarRock, () -> ModBlocks.cobbledLunarRockSlab);
      }
   }

   public static class MoonshroomBricks extends BlockModSlab {
      public MoonshroomBricks(boolean flag) {
         super(flag, Material.wood, ModBlocks.moonshroomBricks, () -> ModBlocks.moonshroomBrickSlab);
      }
   }

   public static class NexusBricks extends BlockModSlab {
      public NexusBricks(boolean flag) {
         super(flag, Material.rock, ModBlocks.nexusBricks, () -> ModBlocks.nexusBrickSlab);
      }
   }

   public static class QMBricks extends BlockModSlab {
      public QMBricks(boolean flag) {
         super(flag, Material.rock, ModBlocks.quantumMatterBricks, () -> ModBlocks.quantumMatterBrickSlab);
      }
   }
}
