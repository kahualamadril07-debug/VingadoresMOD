package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockAlloySmeltery;
import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockContainer;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

public class BlockAlloySmeltery extends BlockContainer {
   private final boolean isBurning;
   private static boolean updatingState;
   @SideOnly(Side.CLIENT)
   private IIcon topIcon;
   @SideOnly(Side.CLIENT)
   private IIcon frontIcon;

   protected BlockAlloySmeltery(boolean burning) {
      super(Material.rock);
      this.setStepSound(Block.soundTypeMetal);
      this.setHarvestLevel("pickaxe", 2);
      this.setHardness(5.0F);
      this.setResistance(10.0F);
      this.isBurning = burning;
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote && player.canPlayerEdit(x, y, z, side, player.getHeldItem()) && world.getTileEntity(x, y, z) instanceof TileEntityAlloySmeltery
         )
       {
         player.openGui("fiskheroes", 7, world, x, y, z);
      }

      return true;
   }

   public void onBlockAdded(Level world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
      this.setDefaultFacing(world, x, y, z);
   }

   private void setDefaultFacing(Level world, int x, int y, int z) {
      if (!world.isRemote) {
         Block block = world.getBlock(x, y, z - 1);
         Block block1 = world.getBlock(x, y, z + 1);
         Block block2 = world.getBlock(x - 1, y, z);
         Block block3 = world.getBlock(x + 1, y, z);
         byte b = 3;
         if (block.isFullBlock() && !block1.isFullBlock()) {
            b = 3;
         }

         if (block1.isFullBlock() && !block.isFullBlock()) {
            b = 2;
         }

         if (block2.isFullBlock() && !block3.isFullBlock()) {
            b = 5;
         }

         if (block3.isFullBlock() && !block2.isFullBlock()) {
            b = 4;
         }

         world.setBlockMetadataWithNotify(x, y, z, b, 2);
      }
   }

   public static void setState(boolean state, Level world, int x, int y, int z) {
      int i = world.getBlockMetadata(x, y, z);
      BlockEntity tile = world.getTileEntity(x, y, z);
      updatingState = true;
      if (state) {
         world.setBlock(x, y, z, ModBlocks.alloySmelteryLit);
      } else {
         world.setBlock(x, y, z, ModBlocks.alloySmeltery);
      }

      updatingState = false;
      world.setBlockMetadataWithNotify(x, y, z, i, 2);
      if (tile != null) {
         tile.validate();
         world.setTileEntity(x, y, z, tile);
         tile.updateContainingBlockInfo();
      }
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      int l = Mth.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (l == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }

      if (l == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (l == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (l == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }
   }

   public int getRenderType() {
      return RenderBlockAlloySmeltery.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(Level world, int x, int y, int z, Random rand) {
      if (this.isBurning) {
         int l = world.getBlockMetadata(x, y, z);
         float f = x + 0.5F;
         float f1 = y + 0.0F + rand.nextFloat() * 6.0F / 16.0F;
         float f2 = z + 0.5F;
         float f3 = 0.52F;
         float f4 = rand.nextFloat() * 0.6F - 0.3F;
         if (l == 4) {
            world.spawnParticle("smoke", f - f3, f1, f2 + f4, 0.0, 0.0, 0.0);
            world.spawnParticle("flame", f - f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         } else if (l == 5) {
            world.spawnParticle("smoke", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
            world.spawnParticle("flame", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         } else if (l == 2) {
            world.spawnParticle("smoke", f + f4, f1, f2 - f3, 0.0, 0.0, 0.0);
            world.spawnParticle("flame", f + f4, f1, f2 - f3, 0.0, 0.0, 0.0);
         } else if (l == 3) {
            world.spawnParticle("smoke", f + f4, f1, f2 + f3, 0.0, 0.0, 0.0);
            world.spawnParticle("flame", f + f4, f1, f2 + f3, 0.0, 0.0, 0.0);
         }
      }
   }

   public Item getItemDropped(int metadata, Random rand, int fortune) {
      return Item.getItemFromBlock(ModBlocks.alloySmeltery);
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(ModBlocks.alloySmeltery);
   }

   public void breakBlock(Level world, int x, int y, int z, Block block, int metadata) {
      if (!updatingState) {
         FiskServerUtils.dropItems(world, x, y, z);
         world.updateNeighborsAboutBlockChange(x, y, z, block);
      }

      super.breakBlock(world, x, y, z, block, metadata);
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityAlloySmeltery();
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(Level world, int x, int y, int z, int metadata) {
      return AbstractContainerMenu.calcRedstoneFromInventory((Container)world.getTileEntity(x, y, z));
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 1 ? this.topIcon : (side == 0 ? this.topIcon : (side != metadata ? this.blockIcon : this.frontIcon));
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("fiskheroes:alloy_smeltery_side");
      this.frontIcon = iconRegister.registerIcon("fiskheroes:alloy_smeltery_front_" + (this.isBurning ? "on" : "off"));
      this.topIcon = iconRegister.registerIcon("fiskheroes:alloy_smeltery_top");
   }
}
