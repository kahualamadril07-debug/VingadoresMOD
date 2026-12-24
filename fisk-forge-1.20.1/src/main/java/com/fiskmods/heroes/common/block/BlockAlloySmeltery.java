package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockAlloySmeltery;
import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseEntityBlock;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class BlockAlloySmeltery extends BaseEntityBlock {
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

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isClientSide && player.mayBuild(x, y, z, side, player.getMainHandItem()) && world.getBlockEntity(x, y, z) instanceof TileEntityAlloySmeltery
         )
       {
         player.openGui("fiskheroes", 7, world, x, y, z);
      }

      return true;
   }

   public void onPlace(Level world, int x, int y, int z) {
      super.onPlace(world, x, y, z);
      this.setDefaultFacing(world, x, y, z);
   }

   private void setDefaultFacing(Level world, int x, int y, int z) {
      if (!world.isClientSide) {
         Block block = world.getBlockState(x, y, z - 1);
         Block block1 = world.getBlockState(x, y, z + 1);
         Block block2 = world.getBlockState(x - 1, y, z);
         Block block3 = world.getBlockState(x + 1, y, z);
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
      BlockEntity tile = world.getBlockEntity(x, y, z);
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
         world.setBlockEntity(x, y, z, tile);
         tile.updateContainingBlockInfo();
      }
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      int l = Mth.floor(entity.yRot * 4.0F / 360.0F + 0.5) & 3;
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

   public int getRenderShape() {
      return RenderBlockAlloySmeltery.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public void animateTick(Level world, int x, int y, int z, Random random) {
      if (this.isBurning) {
         int l = world.getBlockMetadata(x, y, z);
         float f = x + 0.5F;
         float f1 = y + 0.0F + random.nextFloat() * 6.0F / 16.0F;
         float f2 = z + 0.5F;
         float f3 = 0.52F;
         float f4 = random.nextFloat() * 0.6F - 0.3F;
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

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return Item.getItemFromBlock(ModBlocks.alloySmeltery);
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(ModBlocks.alloySmeltery);
   }

   public void onRemove(Level world, int x, int y, int z, Block block, int metadata) {
      if (!updatingState) {
         FiskServerUtils.dropItems(world, x, y, z);
         world.updateNeighborsAboutBlockChange(x, y, z, block);
      }

      super.onRemove(world, x, y, z, block, metadata);
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityAlloySmeltery();
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(Level world, int x, int y, int z, int metadata) {
      return AbstractContainerMenu.calcRedstoneFromInventory((Container)world.getBlockEntity(x, y, z));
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
