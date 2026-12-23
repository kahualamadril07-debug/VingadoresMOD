package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockHeartShapedHerb;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockHeartShapedHerb extends BlockCropsSH {
   public static int renderPass;
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;
   @SideOnly(Side.CLIENT)
   private IIcon[] rootsIcons;
   @SideOnly(Side.CLIENT)
   private IIcon[] foliageIcons;

   public BlockHeartShapedHerb() {
      this.growthDelay = 60.0F;
   }

   @SideOnly(Side.CLIENT)
   public int func_149720_d(IBlockAccess world, int x, int y, int z) {
      if (renderPass == 2) {
         int i = world.func_72807_a(x, z).func_150558_b(x, y, z);
         if (this.getStage(world.func_72805_g(x, y, z)) == 6) {
            int g = i >> 8 & 0xFF;
            int b = i & 0xFF;
            g = Math.round(g * 0.8F);
            b = Math.min(Math.round(b * 1.2F), 255);
            return i & 0xFF0000 | g << 8 | b;
         } else {
            return i;
         }
      } else {
         return 16777215;
      }
   }

   @SideOnly(Side.CLIENT)
   public int func_149677_c(IBlockAccess world, int x, int y, int z) {
      return renderPass == 0 && this.getStage(world.func_72805_g(x, y, z)) < 5 ? 15728880 : super.func_149677_c(world, x, y, z);
   }

   public int func_149645_b() {
      return RenderBlockHeartShapedHerb.RENDER_ID;
   }

   @Override
   public int getStage(int metadata) {
      return metadata & 7;
   }

   @Override
   public boolean canGrow(World world, int x, int y, int z, int metadata, Random rand) {
      return this.getStage(metadata) < 4 && world.func_72957_l(x, y + 1, z) >= 9;
   }

   @Override
   public void grow(World world, int x, int y, int z, int metadata, Random rand) {
      this.grow(world, x, y, z, metadata, rand, 0.1F);
   }

   protected void grow(World world, int x, int y, int z, int metadata, Random rand, float impotency) {
      int impotent = metadata & 8;
      metadata = Math.min(this.getStage(metadata) + 1, 4);
      if (metadata == 4 && impotent == 8) {
         metadata = 5;
      } else if (impotent == 0 && impotency > 0.0F && rand.nextFloat() < impotency) {
         impotent = 8;
      }

      world.func_72921_c(x, y, z, metadata | impotent, 2);
   }

   public void func_149853_b(World world, Random rand, int x, int y, int z) {
      this.grow(world, x, y, z, world.func_72805_g(x, y, z), rand, 0.4F);
   }

   public void func_149863_m(World world, int x, int y, int z) {
   }

   public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
      return this.getStage(world.func_72805_g(x, y, z)) < 4;
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return this.getStage(metadata) == 4 ? this.func_149865_P() : this.func_149866_i();
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return this.getStage(meta) == 6 && random.nextInt(8) != 0 ? 0 : super.quantityDropped(meta, fortune, random);
   }

   protected Item func_149866_i() {
      return ModItems.heartShapedHerbRoot;
   }

   protected Item func_149865_P() {
      return ModItems.heartShapedHerb;
   }

   public boolean func_149718_j(World world, int x, int y, int z) {
      Block block;
      return this.getStage(world.func_72805_g(x, y, z)) == 6
         ? (block = world.func_147439_a(x, y - 1, z)) == Blocks.field_150349_c || block == Blocks.field_150346_d
         : super.func_149718_j(world, x, y, z);
   }

   protected boolean func_149854_a(Block block) {
      return block == Blocks.field_150458_ak;
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      int count = this.quantityDropped(metadata, fortune, world.field_73012_v);

      for (int i = 0; i < count; i++) {
         Item item = this.func_149650_a(metadata, world.field_73012_v, fortune);
         if (item != null) {
            ret.add(new ItemStack(item, 1, this.func_149692_a(metadata)));
         }
      }

      int stage = this.getStage(metadata);
      if (stage == 4) {
         for (int i = 0; i < 3 + fortune; i++) {
            if (world.field_73012_v.nextInt(15) <= stage) {
               ret.add(new ItemStack(this.func_149866_i(), 1, 0));
            }
         }
      }

      return ret;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      int stage = this.getStage(metadata);
      return renderPass == 0
         ? this.icons[MathHelper.func_76125_a(stage, 0, 5)]
         : (renderPass == 1 ? this.rootsIcons : this.foliageIcons)[MathHelper.func_76125_a(stage, 0, 3)];
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.icons = new IIcon[6];
      this.rootsIcons = new IIcon[4];
      this.foliageIcons = new IIcon[4];
      String s = "fiskheroes:heart_shaped_herb";

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.func_94245_a(s + "_leaf_" + i);
         if (i < 4) {
            this.rootsIcons[i] = iconRegister.func_94245_a(s + "_roots_" + i);
            this.foliageIcons[i] = iconRegister.func_94245_a(s + "_foliage_" + i);
         }
      }
   }

   public static boolean isImpotent(int metadata) {
      return (metadata & 8) == 8;
   }
}
