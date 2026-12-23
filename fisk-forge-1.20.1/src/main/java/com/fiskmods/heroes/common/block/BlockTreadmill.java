package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.fiskmods.heroes.util.SHTileHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockDirectional;
import net.minecraft.world.level.block.ITileEntityProvider;
import net.minecraft.world.level.material.Material;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.client.Options;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockTreadmill extends BlockDirectional implements ITileEntityProvider {
   public static final int[][] directions = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};

   public BlockTreadmill() {
      super(Material.iron);
      this.setHarvestLevel(null, 0);
      this.setStepSound(soundTypeMetal);
   }

   public boolean canHarvestBlock(Player player, int meta) {
      return true;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public AABB getSelectedBoundingBoxFromPool(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getSelectedBoundingBoxFromPool(world, x, y, z);
   }

   public AABB getCollisionBoundingBoxFromPool(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getCollisionBoundingBoxFromPool(world, x, y, z);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.32F, 1.0F);
   }

   public void onNeighborBlockChange(Level world, int x, int y, int z, Block block) {
      int metadata = world.getBlockMetadata(x, y, z);
      int direction = getDirection(metadata);
      if (isBlockFrontOfTreadmill(metadata)) {
         if (world.getBlock(x - directions[direction][0], y, z - directions[direction][1]) != this) {
            world.setBlockToAir(x, y, z);
         }
      } else if (world.getBlock(x + directions[direction][0], y, z + directions[direction][1]) != this) {
         world.setBlockToAir(x, y, z);
         if (!world.isRemote) {
            this.dropBlockAsItem(world, x, y, z, metadata, 0);
         }
      }
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (world.getTileEntity(x, y, z) instanceof TileEntityTreadmill) {
         TileEntityTreadmill tile = SHTileHelper.getTileBase((TileEntityTreadmill)world.getTileEntity(x, y, z));
         if (tile.playerId == -1 && SHPredicates.CAN_USE_TREADMILL.test(player)) {
            tile.sendToServer(buf -> {});
            if (world.isRemote) {
               this.sendDismountMessageTo(player);
            }

            return true;
         }
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   public void sendDismountMessageTo(Player player) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer == player) {
         mc.ingameGUI
            .setRecordPlaying(I18n.format("mount.onboard", new Object[]{GameSettings.getKeyDisplayString(mc.gameSettings.keyBindSneak.getKeyCode())}), false);
      }
   }

   public Item getItemDropped(int metadata, Random rand, int fortune) {
      return isBlockFrontOfTreadmill(metadata) ? Item.getItemById(0) : super.getItemDropped(metadata, rand, fortune);
   }

   public static boolean isBlockFrontOfTreadmill(int metadata) {
      return (metadata & 8) != 0;
   }

   public void dropBlockAsItemWithChance(Level world, int x, int y, int z, int metadata, float dropChance, int fortune) {
      if (!isBlockFrontOfTreadmill(metadata)) {
         super.dropBlockAsItemWithChance(world, x, y, z, metadata, dropChance, 0);
      }
   }

   public int getMobilityFlag() {
      return 1;
   }

   public void onBlockHarvested(Level world, int x, int y, int z, int metadata, Player player) {
      if (player.capabilities.isCreativeMode && isBlockFrontOfTreadmill(metadata)) {
         int dir = getDirection(metadata);
         x -= directions[dir][0];
         z -= directions[dir][1];
         if (world.getBlock(x, y, z) == this) {
            world.setBlockToAir(x, y, z);
         }
      }
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityTreadmill();
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("iron_block");
   }
}
