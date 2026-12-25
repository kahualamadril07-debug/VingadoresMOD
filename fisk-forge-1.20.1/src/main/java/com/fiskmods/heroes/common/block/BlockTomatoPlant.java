package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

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

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (isBottom(metadata)) {
         if (this.getStage(metadata) >= 7) {
            this.destroy(world, x, y, z, metadata, 0);
            world.setBlockMetadataWithNotify(x, y, z, 3, 2);
            world.setBlockMetadataWithNotify(x, y + 1, z, 11, 2);
            return true;
         }
      } else if (world.getBlockState(x, y - 1, z) == this) {
         return this.use(world, x, y - 1, z, player, side, hitX, hitY, hitZ);
      }

      return false;
   }

   @Override
   public boolean canGrow(Level world, int x, int y, int z, int metadata, Random random) {
      return isBottom(metadata) && super.canGrow(world, x, y, z, metadata, random);
   }

   @Override
   public void grow(Level world, int x, int y, int z, int metadata, Random random) {
      this.growTo(world, x, y, z, this.getStage(metadata) + 1, random);
   }

   protected void growTo(Level world, int x, int y, int z, int stage, Random random) {
      if (stage > 7) {
         stage = 7;
      }

      if (stage > 2) {
         if (world.getBlockState(x, y + 1, z) == this) {
            world.setBlockMetadataWithNotify(x, y + 1, z, stage | 8, 2);
         } else if (world.isEmptyBlock(x, y + 1, z)) {
            world.setBlock(x, y + 1, z, this, stage | 8, 2);
         } else {
            stage = 2;
         }
      }

      world.setBlockMetadataWithNotify(x, y, z, stage, 2);
   }

   public boolean canFertilize(Level world, int x, int y, int z, boolean isClient) {
      return this.getStage(world.getBlockMetadata(x, y, z)) < 7;
   }

   public boolean shouldFertilize(Level world, Random random, int x, int y, int z) {
      return true;
   }

   public void fertilize(Level world, Random random, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (isBottom(metadata)) {
         int stage = this.getStage(metadata);
         if (stage < 2) {
            stage = 2;
         } else {
            stage = Math.min(stage + Mth.getRandomIntegerInRange(world.random, 1, 3), 7);
         }

         this.grow(world, x, y, z, stage, random);
      } else if (world.getBlockState(x, y - 1, z) == this) {
         this.fertilize(world, random, x, y - 1, z);
      }
   }

   public void fertilize(Level world, int x, int y, int z) {
   }

   protected Item getSeed() {
      return ModItems.tomatoSeeds;
   }

   protected Item getCrop() {
      return ModItems.tomato;
   }

   public int getRenderShape() {
      return 1;
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      int stage = this.getStage(metadata);
      float f = 0.0625F;
      float f1 = (isBottom(metadata) ? (stage == 0 ? 4 : (stage == 1 ? 8 : 16)) : 12) * f;
      float f2 = (stage == 0 ? 4 : (stage == 1 ? 3 : 1)) * f;
      this.setBlockBounds(f2, 0.0F, f2, 1.0F - f2, f1, 1.0F - f2);
   }

   protected void checkAndDropBlock(Level world, int x, int y, int z) {
      if (!this.canBlockStay(world, x, y, z)) {
         int metadata = world.getBlockMetadata(x, y, z);
         if (isBottom(metadata) && world.getBlockState(x, y + 1, z) == this) {
            world.setBlock(x, y + 1, z, Blocks.air, 0, 2);
         }

         world.setBlock(x, y, z, Blocks.air, 0, 2);
      }
   }

   public boolean canBlockStay(Level world, int x, int y, int z) {
      if (world.getBlockState(x, y, z) != this) {
         return super.canBlockStay(world, x, y, z);
      }

      int metadata = world.getBlockMetadata(x, y, z);
      return isBottom(metadata)
         ? (world.getBlockState(x, y + 1, z) == this || this.getStage(metadata) < 3) && super.canBlockStay(world, x, y, z)
         : world.getBlockState(x, y - 1, z) == this;
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return this.getStage(metadata) >= 7 ? this.getCrop() : this.getSeed();
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return this.getStage(meta) >= 7 ? 1 + random.nextInt(3) : 1;
   }

   public void onBlockHarvested(Level world, int x, int y, int z, int metadata, Player player) {
      if (isBottom(metadata)) {
         if (world.getBlockState(x, y + 1, z) == this) {
            world.setBlock(x, y + 1, z, Blocks.air, 0, 2);
         }
      } else if (player.getAbilities.instabuild && world.getBlockState(x, y - 1, z) == this) {
         world.setBlock(x, y - 1, z, Blocks.air, 0, 2);
      }

      super.onBlockHarvested(world, x, y, z, metadata, player);
   }

   public ArrayList<ItemStack> getDrops(Level world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      if (this.getStage(metadata) < 7) {
         ret.add(new ItemStack(this.getSeed()));
      } else {
         int count = 1 + world.random.nextInt(3);

         for (int i = 0; i < count; i++) {
            ret.add(new ItemStack(world.random.nextInt(20) == 0 ? ModItems.rottenTomato : this.getCrop()));
         }
      }

      return ret;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      int stage = this.getStage(metadata);
      return isBottom(metadata) ? this.bottomIcons[stage] : this.topIcons[stage];
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.bottomIcons = new IIcon[8];
      this.topIcons = new IIcon[8];

      for (int i = 0; i < 8; i++) {
         if (i > 2) {
            this.bottomIcons[i] = iconRegister.registerIcon(this.getTextureName() + "_stage_" + i + "_bottom");
            this.topIcons[i] = iconRegister.registerIcon(this.getTextureName() + "_stage_" + i + "_top");
         } else {
            this.bottomIcons[i] = iconRegister.registerIcon(this.getTextureName() + "_stage_" + i);
         }
      }
   }

   public static boolean isBottom(int metadata) {
      return (metadata & 8) == 0;
   }
}
