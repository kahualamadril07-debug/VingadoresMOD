package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockHeartShapedHerb;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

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
   public int colorMultiplier(BlockGetter world, int x, int y, int z) {
      if (renderPass == 2) {
         int i = world.getBiomeGenForCoords(x, z).getBiomeGrassColor(x, y, z);
         if (this.getStage(world.getBlockMetadata(x, y, z)) == 6) {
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
   public int getMixedBrightnessForBlock(BlockGetter world, int x, int y, int z) {
      return renderPass == 0 && this.getStage(world.getBlockMetadata(x, y, z)) < 5 ? 15728880 : super.getMixedBrightnessForBlock(world, x, y, z);
   }

   public int getRenderShape() {
      return RenderBlockHeartShapedHerb.RENDER_ID;
   }

   @Override
   public int getStage(int metadata) {
      return metadata & 7;
   }

   @Override
   public boolean canGrow(Level world, int x, int y, int z, int metadata, Random random) {
      return this.getStage(metadata) < 4 && world.getBlockLightValue(x, y + 1, z) >= 9;
   }

   @Override
   public void grow(Level world, int x, int y, int z, int metadata, Random random) {
      this.grow(world, x, y, z, metadata, random, 0.1F);
   }

   protected void grow(Level world, int x, int y, int z, int metadata, Random random, float impotency) {
      int impotent = metadata & 8;
      metadata = Math.min(this.getStage(metadata) + 1, 4);
      if (metadata == 4 && impotent == 8) {
         metadata = 5;
      } else if (impotent == 0 && impotency > 0.0F && random.nextFloat() < impotency) {
         impotent = 8;
      }

      world.setBlockMetadataWithNotify(x, y, z, metadata | impotent, 2);
   }

   public void fertilize(Level world, Random random, int x, int y, int z) {
      this.grow(world, x, y, z, world.getBlockMetadata(x, y, z), random, 0.4F);
   }

   public void fertilize(Level world, int x, int y, int z) {
   }

   public boolean canFertilize(Level world, int x, int y, int z, boolean isClient) {
      return this.getStage(world.getBlockMetadata(x, y, z)) < 4;
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return this.getStage(metadata) == 4 ? this.getCrop() : this.getSeed();
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return this.getStage(meta) == 6 && random.nextInt(8) != 0 ? 0 : super.quantityDropped(meta, fortune, random);
   }

   protected Item getSeed() {
      return ModItems.heartShapedHerbRoot;
   }

   protected Item getCrop() {
      return ModItems.heartShapedHerb;
   }

   public boolean canBlockStay(Level world, int x, int y, int z) {
      Block block;
      return this.getStage(world.getBlockMetadata(x, y, z)) == 6
         ? (block = world.getBlockState(x, y - 1, z)) == Blocks.grass || block == Blocks.dirt
         : super.canBlockStay(world, x, y, z);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block == Blocks.farmland;
   }

   public ArrayList<ItemStack> getDrops(Level world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      int count = this.quantityDropped(metadata, fortune, world.random);

      for (int i = 0; i < count; i++) {
         Item item = this.getCloneItemStack(metadata, world.random, fortune);
         if (item != null) {
            ret.add(new ItemStack(item, 1, this.damageDropped(metadata)));
         }
      }

      int stage = this.getStage(metadata);
      if (stage == 4) {
         for (int i = 0; i < 3 + fortune; i++) {
            if (world.random.nextInt(15) <= stage) {
               ret.add(new ItemStack(this.getSeed(), 1, 0));
            }
         }
      }

      return ret;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      int stage = this.getStage(metadata);
      return renderPass == 0
         ? this.icons[Mth.clamp(stage, 0, 5)]
         : (renderPass == 1 ? this.rootsIcons : this.foliageIcons)[Mth.clamp(stage, 0, 3)];
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new IIcon[6];
      this.rootsIcons = new IIcon[4];
      this.foliageIcons = new IIcon[4];
      String s = "fiskheroes:heart_shaped_herb";

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.registerIcon(s + "_leaf_" + i);
         if (i < 4) {
            this.rootsIcons[i] = iconRegister.registerIcon(s + "_roots_" + i);
            this.foliageIcons[i] = iconRegister.registerIcon(s + "_foliage_" + i);
         }
      }
   }

   public static boolean isImpotent(int metadata) {
      return (metadata & 8) == 8;
   }
}
