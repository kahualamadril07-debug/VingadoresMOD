package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.fiskmods.heroes.util.SHTileHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTreadmill extends BlockDirectional implements ITileEntityProvider {
   public static final int[][] directions = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};

   public BlockTreadmill() {
      super(Material.field_151573_f);
      this.setHarvestLevel(null, 0);
      this.func_149672_a(field_149777_j);
   }

   public boolean canHarvestBlock(EntityPlayer player, int meta) {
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
      this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 0.32F, 1.0F);
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      int metadata = world.func_72805_g(x, y, z);
      int direction = func_149895_l(metadata);
      if (isBlockFrontOfTreadmill(metadata)) {
         if (world.func_147439_a(x - directions[direction][0], y, z - directions[direction][1]) != this) {
            world.func_147468_f(x, y, z);
         }
      } else if (world.func_147439_a(x + directions[direction][0], y, z + directions[direction][1]) != this) {
         world.func_147468_f(x, y, z);
         if (!world.field_72995_K) {
            this.func_149697_b(world, x, y, z, metadata, 0);
         }
      }
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.func_147438_o(x, y, z) instanceof TileEntityTreadmill) {
         TileEntityTreadmill tile = SHTileHelper.getTileBase((TileEntityTreadmill)world.func_147438_o(x, y, z));
         if (tile.playerId == -1 && SHPredicates.CAN_USE_TREADMILL.test(player)) {
            tile.sendToServer(buf -> {});
            if (world.field_72995_K) {
               this.sendDismountMessageTo(player);
            }

            return true;
         }
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   public void sendDismountMessageTo(EntityPlayer player) {
      Minecraft mc = Minecraft.func_71410_x();
      if (mc.field_71439_g == player) {
         mc.field_71456_v
            .func_110326_a(I18n.func_135052_a("mount.onboard", new Object[]{GameSettings.func_74298_c(mc.field_71474_y.field_74311_E.func_151463_i())}), false);
      }
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return isBlockFrontOfTreadmill(metadata) ? Item.func_150899_d(0) : super.func_149650_a(metadata, rand, fortune);
   }

   public static boolean isBlockFrontOfTreadmill(int metadata) {
      return (metadata & 8) != 0;
   }

   public void func_149690_a(World world, int x, int y, int z, int metadata, float dropChance, int fortune) {
      if (!isBlockFrontOfTreadmill(metadata)) {
         super.func_149690_a(world, x, y, z, metadata, dropChance, 0);
      }
   }

   public int func_149656_h() {
      return 1;
   }

   public void func_149681_a(World world, int x, int y, int z, int metadata, EntityPlayer player) {
      if (player.field_71075_bZ.field_75098_d && isBlockFrontOfTreadmill(metadata)) {
         int dir = func_149895_l(metadata);
         x -= directions[dir][0];
         z -= directions[dir][1];
         if (world.func_147439_a(x, y, z) == this) {
            world.func_147468_f(x, y, z);
         }
      }
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityTreadmill();
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a("iron_block");
   }
}
