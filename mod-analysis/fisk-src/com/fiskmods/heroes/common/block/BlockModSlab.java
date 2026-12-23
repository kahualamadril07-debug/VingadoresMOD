package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockModSlab extends BlockSlab {
   private final Block blockType;
   private final Supplier<Block> singleSlab;

   public BlockModSlab(boolean flag, Material material, Block block, Supplier<Block> slab) {
      super(flag, material);
      this.field_149783_u = true;
      this.blockType = block;
      this.singleSlab = slab;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      if (this.field_150004_a && (metadata & 8) != 0) {
         side = 1;
      }

      return this.blockType.func_149733_h(side);
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return Item.func_150898_a(this.singleSlab.get());
   }

   protected ItemStack func_149644_j(int metadata) {
      return new ItemStack(Item.func_150898_a(this.singleSlab.get()), 2, metadata & 7);
   }

   public String func_150002_b(int metadata) {
      return super.func_149739_a();
   }

   @SideOnly(Side.CLIENT)
   public void func_149666_a(Item item, CreativeTabs tab, List list) {
      if (!this.field_150004_a) {
         list.add(new ItemStack(item));
      }
   }

   @SideOnly(Side.CLIENT)
   public Item func_149694_d(World world, int x, int y, int z) {
      return Item.func_150898_a(this.singleSlab.get());
   }

   @SideOnly(Side.CLIENT)
   public boolean func_149646_a(IBlockAccess world, int x, int y, int z, int side) {
      if (this.field_150004_a) {
         return super.func_149646_a(world, x, y, z, side);
      }

      if (side != 1 && side != 0 && !super.func_149646_a(world, x, y, z, side)) {
         return false;
      }

      int x1 = x + Facing.field_71586_b[Facing.field_71588_a[side]];
      int y1 = y + Facing.field_71587_c[Facing.field_71588_a[side]];
      int z1 = z + Facing.field_71585_d[Facing.field_71588_a[side]];
      boolean flag = (world.func_72805_g(x1, y1, z1) & 8) != 0;
      return flag
         ? (
            side == 0
               ? true
               : (
                  side == 1 && super.func_149646_a(world, x, y, z, side)
                     ? true
                     : !this.func_150003_a(world.func_147439_a(x, y, z)) || (world.func_72805_g(x, y, z) & 8) == 0
               )
         )
         : (
            side == 1
               ? true
               : (
                  side == 0 && super.func_149646_a(world, x, y, z, side)
                     ? true
                     : !this.func_150003_a(world.func_147439_a(x, y, z)) || (world.func_72805_g(x, y, z) & 8) != 0
               )
         );
   }

   @SideOnly(Side.CLIENT)
   private boolean func_150003_a(Block block) {
      return block == this.singleSlab.get();
   }

   public void func_149651_a(IIconRegister iconRegister) {
   }

   public static class MoonBricks extends BlockModSlab {
      public MoonBricks(boolean flag) {
         super(flag, Material.field_151576_e, ModBlocks.lunarRockBricks, () -> ModBlocks.lunarRockBrickSlab);
      }
   }

   public static class MoonCobble extends BlockModSlab {
      public MoonCobble(boolean flag) {
         super(flag, Material.field_151576_e, ModBlocks.cobbledLunarRock, () -> ModBlocks.cobbledLunarRockSlab);
      }
   }

   public static class MoonshroomBricks extends BlockModSlab {
      public MoonshroomBricks(boolean flag) {
         super(flag, Material.field_151575_d, ModBlocks.moonshroomBricks, () -> ModBlocks.moonshroomBrickSlab);
      }
   }

   public static class NexusBricks extends BlockModSlab {
      public NexusBricks(boolean flag) {
         super(flag, Material.field_151576_e, ModBlocks.nexusBricks, () -> ModBlocks.nexusBrickSlab);
      }
   }

   public static class QMBricks extends BlockModSlab {
      public QMBricks(boolean flag) {
         super(flag, Material.field_151576_e, ModBlocks.quantumMatterBricks, () -> ModBlocks.quantumMatterBrickSlab);
      }
   }
}
