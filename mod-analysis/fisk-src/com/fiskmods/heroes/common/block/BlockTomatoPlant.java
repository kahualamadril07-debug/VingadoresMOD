package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTomatoPlant extends BlockCropsSH {
   @SideOnly(Side.CLIENT)
   private IIcon[] bottomIcons;
   @SideOnly(Side.CLIENT)
   private IIcon[] topIcons;

   public BlockTomatoPlant() {
      this.growthDelay = 50.0F;
   }

   @Override
   public int getStage(int metadata) {
      return metadata & 7;
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      int metadata = world.func_72805_g(x, y, z);
      if (isBottom(metadata)) {
         if (this.getStage(metadata) >= 7) {
            this.func_149697_b(world, x, y, z, metadata, 0);
            world.func_72921_c(x, y, z, 3, 2);
            world.func_72921_c(x, y + 1, z, 11, 2);
            return true;
         }
      } else if (world.func_147439_a(x, y - 1, z) == this) {
         return this.func_149727_a(world, x, y - 1, z, player, side, hitX, hitY, hitZ);
      }

      return false;
   }

   @Override
   public boolean canGrow(World world, int x, int y, int z, int metadata, Random rand) {
      return isBottom(metadata) && super.canGrow(world, x, y, z, metadata, rand);
   }

   @Override
   public void grow(World world, int x, int y, int z, int metadata, Random rand) {
      this.growTo(world, x, y, z, this.getStage(metadata) + 1, rand);
   }

   protected void growTo(World world, int x, int y, int z, int stage, Random rand) {
      if (stage > 7) {
         stage = 7;
      }

      if (stage > 2) {
         if (world.func_147439_a(x, y + 1, z) == this) {
            world.func_72921_c(x, y + 1, z, stage | 8, 2);
         } else if (world.func_147437_c(x, y + 1, z)) {
            world.func_147465_d(x, y + 1, z, this, stage | 8, 2);
         } else {
            stage = 2;
         }
      }

      world.func_72921_c(x, y, z, stage, 2);
   }

   public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
      return this.getStage(world.func_72805_g(x, y, z)) < 7;
   }

   public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
      return true;
   }

   public void func_149853_b(World world, Random rand, int x, int y, int z) {
      int metadata = world.func_72805_g(x, y, z);
      if (isBottom(metadata)) {
         int stage = this.getStage(metadata);
         if (stage < 2) {
            stage = 2;
         } else {
            stage = Math.min(stage + MathHelper.func_76136_a(world.field_73012_v, 1, 3), 7);
         }

         this.grow(world, x, y, z, stage, rand);
      } else if (world.func_147439_a(x, y - 1, z) == this) {
         this.func_149853_b(world, rand, x, y - 1, z);
      }
   }

   public void func_149863_m(World world, int x, int y, int z) {
   }

   protected Item func_149866_i() {
      return ModItems.tomatoSeeds;
   }

   protected Item func_149865_P() {
      return ModItems.tomato;
   }

   public int func_149645_b() {
      return 1;
   }

   public void func_149719_a(IBlockAccess world, int x, int y, int z) {
      int metadata = world.func_72805_g(x, y, z);
      int stage = this.getStage(metadata);
      float f = 0.0625F;
      float f1 = (isBottom(metadata) ? (stage == 0 ? 4 : (stage == 1 ? 8 : 16)) : 12) * f;
      float f2 = (stage == 0 ? 4 : (stage == 1 ? 3 : 1)) * f;
      this.func_149676_a(f2, 0.0F, f2, 1.0F - f2, f1, 1.0F - f2);
   }

   protected void func_149855_e(World world, int x, int y, int z) {
      if (!this.func_149718_j(world, x, y, z)) {
         int metadata = world.func_72805_g(x, y, z);
         if (isBottom(metadata) && world.func_147439_a(x, y + 1, z) == this) {
            world.func_147465_d(x, y + 1, z, Blocks.field_150350_a, 0, 2);
         }

         world.func_147465_d(x, y, z, Blocks.field_150350_a, 0, 2);
      }
   }

   public boolean func_149718_j(World world, int x, int y, int z) {
      if (world.func_147439_a(x, y, z) != this) {
         return super.func_149718_j(world, x, y, z);
      }

      int metadata = world.func_72805_g(x, y, z);
      return isBottom(metadata)
         ? (world.func_147439_a(x, y + 1, z) == this || this.getStage(metadata) < 3) && super.func_149718_j(world, x, y, z)
         : world.func_147439_a(x, y - 1, z) == this;
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return this.getStage(metadata) >= 7 ? this.func_149865_P() : this.func_149866_i();
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return this.getStage(meta) >= 7 ? 1 + random.nextInt(3) : 1;
   }

   public void func_149681_a(World world, int x, int y, int z, int metadata, EntityPlayer player) {
      if (isBottom(metadata)) {
         if (world.func_147439_a(x, y + 1, z) == this) {
            world.func_147465_d(x, y + 1, z, Blocks.field_150350_a, 0, 2);
         }
      } else if (player.field_71075_bZ.field_75098_d && world.func_147439_a(x, y - 1, z) == this) {
         world.func_147465_d(x, y - 1, z, Blocks.field_150350_a, 0, 2);
      }

      super.func_149681_a(world, x, y, z, metadata, player);
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      if (this.getStage(metadata) < 7) {
         ret.add(new ItemStack(this.func_149866_i()));
      } else {
         int count = 1 + world.field_73012_v.nextInt(3);

         for (int i = 0; i < count; i++) {
            ret.add(new ItemStack(world.field_73012_v.nextInt(20) == 0 ? ModItems.rottenTomato : this.func_149865_P()));
         }
      }

      return ret;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      int stage = this.getStage(metadata);
      return isBottom(metadata) ? this.bottomIcons[stage] : this.topIcons[stage];
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.bottomIcons = new IIcon[8];
      this.topIcons = new IIcon[8];

      for (int i = 0; i < 8; i++) {
         if (i > 2) {
            this.bottomIcons[i] = iconRegister.func_94245_a(this.func_149641_N() + "_stage_" + i + "_bottom");
            this.topIcons[i] = iconRegister.func_94245_a(this.func_149641_N() + "_stage_" + i + "_top");
         } else {
            this.bottomIcons[i] = iconRegister.func_94245_a(this.func_149641_N() + "_stage_" + i);
         }
      }
   }

   public static boolean isBottom(int metadata) {
      return (metadata & 8) == 0;
   }
}
