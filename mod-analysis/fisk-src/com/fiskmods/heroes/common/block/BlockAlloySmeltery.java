package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockAlloySmeltery;
import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.util.FiskServerUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockAlloySmeltery extends BlockContainer {
   private final boolean isBurning;
   private static boolean updatingState;
   @SideOnly(Side.CLIENT)
   private IIcon topIcon;
   @SideOnly(Side.CLIENT)
   private IIcon frontIcon;

   protected BlockAlloySmeltery(boolean burning) {
      super(Material.field_151576_e);
      this.func_149672_a(Block.field_149777_j);
      this.setHarvestLevel("pickaxe", 2);
      this.func_149711_c(5.0F);
      this.func_149752_b(10.0F);
      this.isBurning = burning;
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.field_72995_K && player.func_82247_a(x, y, z, side, player.func_70694_bm()) && world.func_147438_o(x, y, z) instanceof TileEntityAlloySmeltery
         )
       {
         player.openGui("fiskheroes", 7, world, x, y, z);
      }

      return true;
   }

   public void func_149726_b(World world, int x, int y, int z) {
      super.func_149726_b(world, x, y, z);
      this.setDefaultFacing(world, x, y, z);
   }

   private void setDefaultFacing(World world, int x, int y, int z) {
      if (!world.field_72995_K) {
         Block block = world.func_147439_a(x, y, z - 1);
         Block block1 = world.func_147439_a(x, y, z + 1);
         Block block2 = world.func_147439_a(x - 1, y, z);
         Block block3 = world.func_147439_a(x + 1, y, z);
         byte b = 3;
         if (block.func_149730_j() && !block1.func_149730_j()) {
            b = 3;
         }

         if (block1.func_149730_j() && !block.func_149730_j()) {
            b = 2;
         }

         if (block2.func_149730_j() && !block3.func_149730_j()) {
            b = 5;
         }

         if (block3.func_149730_j() && !block2.func_149730_j()) {
            b = 4;
         }

         world.func_72921_c(x, y, z, b, 2);
      }
   }

   public static void setState(boolean state, World world, int x, int y, int z) {
      int i = world.func_72805_g(x, y, z);
      TileEntity tile = world.func_147438_o(x, y, z);
      updatingState = true;
      if (state) {
         world.func_147449_b(x, y, z, ModBlocks.alloySmelteryLit);
      } else {
         world.func_147449_b(x, y, z, ModBlocks.alloySmeltery);
      }

      updatingState = false;
      world.func_72921_c(x, y, z, i, 2);
      if (tile != null) {
         tile.func_145829_t();
         world.func_147455_a(x, y, z, tile);
         tile.func_145836_u();
      }
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      int l = MathHelper.func_76128_c(entity.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
      if (l == 0) {
         world.func_72921_c(x, y, z, 2, 2);
      }

      if (l == 1) {
         world.func_72921_c(x, y, z, 5, 2);
      }

      if (l == 2) {
         world.func_72921_c(x, y, z, 3, 2);
      }

      if (l == 3) {
         world.func_72921_c(x, y, z, 4, 2);
      }
   }

   public int func_149645_b() {
      return RenderBlockAlloySmeltery.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public void func_149734_b(World world, int x, int y, int z, Random rand) {
      if (this.isBurning) {
         int l = world.func_72805_g(x, y, z);
         float f = x + 0.5F;
         float f1 = y + 0.0F + rand.nextFloat() * 6.0F / 16.0F;
         float f2 = z + 0.5F;
         float f3 = 0.52F;
         float f4 = rand.nextFloat() * 0.6F - 0.3F;
         if (l == 4) {
            world.func_72869_a("smoke", f - f3, f1, f2 + f4, 0.0, 0.0, 0.0);
            world.func_72869_a("flame", f - f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         } else if (l == 5) {
            world.func_72869_a("smoke", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
            world.func_72869_a("flame", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         } else if (l == 2) {
            world.func_72869_a("smoke", f + f4, f1, f2 - f3, 0.0, 0.0, 0.0);
            world.func_72869_a("flame", f + f4, f1, f2 - f3, 0.0, 0.0, 0.0);
         } else if (l == 3) {
            world.func_72869_a("smoke", f + f4, f1, f2 + f3, 0.0, 0.0, 0.0);
            world.func_72869_a("flame", f + f4, f1, f2 + f3, 0.0, 0.0, 0.0);
         }
      }
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return Item.func_150898_a(ModBlocks.alloySmeltery);
   }

   @SideOnly(Side.CLIENT)
   public Item func_149694_d(World world, int x, int y, int z) {
      return Item.func_150898_a(ModBlocks.alloySmeltery);
   }

   public void func_149749_a(World world, int x, int y, int z, Block block, int metadata) {
      if (!updatingState) {
         FiskServerUtils.dropItems(world, x, y, z);
         world.func_147453_f(x, y, z, block);
      }

      super.func_149749_a(world, x, y, z, block, metadata);
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityAlloySmeltery();
   }

   public boolean func_149740_M() {
      return true;
   }

   public int func_149736_g(World world, int x, int y, int z, int metadata) {
      return Container.func_94526_b((IInventory)world.func_147438_o(x, y, z));
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return side == 1 ? this.topIcon : (side == 0 ? this.topIcon : (side != metadata ? this.field_149761_L : this.frontIcon));
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a("fiskheroes:alloy_smeltery_side");
      this.frontIcon = iconRegister.func_94245_a("fiskheroes:alloy_smeltery_front_" + (this.isBurning ? "on" : "off"));
      this.topIcon = iconRegister.func_94245_a("fiskheroes:alloy_smeltery_top");
   }
}
