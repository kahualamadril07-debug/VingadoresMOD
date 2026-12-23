package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHTileHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSuitFabricator extends BlockContainer implements ITileEntityProvider {
   public static final int[][] DIRECTIONS = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};

   public BlockSuitFabricator() {
      super(Material.field_151573_f);
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.func_82247_a(x, y, z, side, player.func_70694_bm())) {
         int metadata = world.func_72805_g(x, y, z);
         if (isFront(metadata)) {
            if (isVertical(metadata)) {
               y--;
            } else {
               int dir = BlockDirectional.func_149895_l(metadata);
               x -= DIRECTIONS[dir][0];
               z -= DIRECTIONS[dir][1];
            }
         }

         TileEntity tileentity = world.func_147438_o(x, y, z);
         if (tileentity instanceof TileEntitySuitFabricator) {
            TileEntitySuitFabricator tile = (TileEntitySuitFabricator)tileentity;

            for (int i = 0; i < 4; i++) {
               ItemStack stack = tile.func_70301_a(12 + i);
               if (stack != null) {
                  if (!player.field_71071_by.func_70441_a(stack)) {
                     player.func_71019_a(stack, false);
                  }

                  tile.func_70299_a(12 + i, null);
                  tile.markBlockForUpdate();
                  world.func_147459_d(x, y, z, this);
                  return true;
               }
            }

            if (!world.field_72995_K) {
               player.openGui("fiskheroes", 3, world, tile.field_145851_c, tile.field_145848_d, tile.field_145849_e);
            }
         }
      }

      return true;
   }

   public boolean func_149686_d() {
      return false;
   }

   public int func_149645_b() {
      return -1;
   }

   public boolean func_149662_c() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB func_149633_g(World world, int x, int y, int z) {
      this.func_149719_a(world, x, y, z);
      return super.func_149633_g(world, x, y, z);
   }

   public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
      this.func_149719_a(world, x, y, z);
      return super.func_149668_a(world, x, y, z);
   }

   public void func_149719_a(IBlockAccess world, int x, int y, int z) {
      int metadata = world.func_72805_g(x, y, z);
      int dir = BlockDirectional.func_149895_l(metadata);
      float f = 0.0625F;
      float f1 = f * 14.0F;
      if (isVertical(metadata)) {
         if (dir == 0) {
            this.func_149676_a(0.0F, 0.0F, 1.0F - f1, 1.0F, 1.0F, 1.0F);
         } else if (dir == 1) {
            this.func_149676_a(0.0F, 0.0F, 0.0F, f1, 1.0F, 1.0F);
         } else if (dir == 2) {
            this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f1);
         } else {
            this.func_149676_a(1.0F - f1, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         }
      } else {
         this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, f1, 1.0F);
      }
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      int metadata = world.func_72805_g(x, y, z);
      int dir = BlockDirectional.func_149895_l(metadata);
      boolean flag = isVertical(metadata);
      if (isFront(metadata)) {
         if ((flag ? world.func_147439_a(x, y - 1, z) : world.func_147439_a(x - DIRECTIONS[dir][0], y, z - DIRECTIONS[dir][1])) != this) {
            world.func_147468_f(x, y, z);
         }
      } else if ((flag ? world.func_147439_a(x, y + 1, z) : world.func_147439_a(x + DIRECTIONS[dir][0], y, z + DIRECTIONS[dir][1])) != this) {
         world.func_147468_f(x, y, z);
         if (!world.field_72995_K) {
            this.func_149697_b(world, x, y, z, metadata, 0);
         }
      }

      this.onReceiveUpdate(world, x, y, z);
   }

   public void func_149726_b(World world, int x, int y, int z) {
      super.func_149726_b(world, x, y, z);
      this.onReceiveUpdate(world, x, y, z);
   }

   public void onReceiveUpdate(World world, int x, int y, int z) {
      if (!world.field_72995_K) {
         TileEntity tileentity = world.func_147438_o(x, y, z);
         if (tileentity instanceof TileEntitySuitFabricator && SHTileHelper.getTileBase(tileentity) == tileentity) {
            TileEntitySuitFabricator tile = (TileEntitySuitFabricator)tileentity;
            int i = world.func_94572_D(tile.field_145851_c, tile.field_145848_d, tile.field_145849_e);
            if (tile.redstonePower != i) {
               if (i > 1 && tile.redstonePower <= 1) {
                  tile.startPrint();
                  tile.markBlockForUpdate();
               } else if (i == 1) {
                  tile.cycleIndex();
                  world.func_72926_e(1000, x, y, z, 0);
               }

               tile.redstonePower = i;
            }
         }
      }
   }

   public boolean func_149740_M() {
      return true;
   }

   public int func_149736_g(World world, int x, int y, int z, int direction) {
      int metadata = world.func_72805_g(x, y, z);
      if (isFront(metadata)) {
         int dir = BlockDirectional.func_149895_l(metadata);
         TileEntity tile = isVertical(metadata) ? world.func_147438_o(x, y - 1, z) : world.func_147438_o(x - DIRECTIONS[dir][0], y, z - DIRECTIONS[dir][1]);
         return tile instanceof TileEntitySuitFabricator ? TileEntitySuitFabricator.calcRedstoneFromProgress(((TileEntitySuitFabricator)tile).printTime) : 0;
      } else {
         return Container.func_94526_b((IInventory)world.func_147438_o(x, y, z));
      }
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return isFront(metadata) ? Item.func_150899_d(0) : super.func_149650_a(metadata, rand, fortune);
   }

   public void func_149690_a(World world, int x, int y, int z, int metadata, float dropChance, int fortune) {
      if (!isFront(metadata)) {
         super.func_149690_a(world, x, y, z, metadata, dropChance, 0);
      }
   }

   public int func_149656_h() {
      return 1;
   }

   public void func_149681_a(World world, int x, int y, int z, int metadata, EntityPlayer player) {
      if (player.field_71075_bZ.field_75098_d && isFront(metadata)) {
         if (isVertical(metadata)) {
            y--;
         } else {
            int dir = BlockDirectional.func_149895_l(metadata);
            x -= DIRECTIONS[dir][0];
            z -= DIRECTIONS[dir][1];
         }

         if (world.func_147439_a(x, y, z) == this) {
            world.func_147468_f(x, y, z);
         }
      }
   }

   public void func_149749_a(World world, int x, int y, int z, Block block, int metadata) {
      FiskServerUtils.dropItems(world, x, y, z);
      world.func_147453_f(x, y, z, block);
      super.func_149749_a(world, x, y, z, block, metadata);
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return isFront(metadata) ? null : new TileEntitySuitFabricator();
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return (this == ModBlocks.cosmicFabricator ? ModBlocks.tutridiumBlock : Blocks.field_150339_S).func_149691_a(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
   }

   public static boolean isVertical(int metadata) {
      return (metadata & 4) != 0;
   }

   public static boolean isFront(int metadata) {
      return (metadata & 8) != 0;
   }
}
