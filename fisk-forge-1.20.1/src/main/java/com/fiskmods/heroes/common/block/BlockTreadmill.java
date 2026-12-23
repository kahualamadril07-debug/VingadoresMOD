package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.fiskmods.heroes.util.SHTileHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.material.Material;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.client.Options;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockTreadmill extends HorizontalDirectionalBlock implements EntityBlock {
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

   public int getRenderShape() {
      return -1;
   }

   public boolean canOcclude() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public AABB getShape(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getShape(world, x, y, z);
   }

   public AABB getCollisionShape(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getCollisionShape(world, x, y, z);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.32F, 1.0F);
   }

   public void neighborChanged(Level world, int x, int y, int z, Block block) {
      int metadata = world.getBlockMetadata(x, y, z);
      int direction = getDirection(metadata);
      if (isBlockFrontOfTreadmill(metadata)) {
         if (world.getBlockState(x - directions[direction][0], y, z - directions[direction][1]) != this) {
            world.removeBlock(x, y, z);
         }
      } else if (world.getBlockState(x + directions[direction][0], y, z + directions[direction][1]) != this) {
         world.removeBlock(x, y, z);
         if (!world.isClientSide) {
            this.destroy(world, x, y, z, metadata, 0);
         }
      }
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (world.getBlockEntity(x, y, z) instanceof TileEntityTreadmill) {
         TileEntityTreadmill tile = SHTileHelper.getTileBase((TileEntityTreadmill)world.getBlockEntity(x, y, z));
         if (tile.playerId == -1 && SHPredicates.CAN_USE_TREADMILL.test(player)) {
            tile.sendToServer(buf -> {});
            if (world.isClientSide) {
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

   public Item getCloneItemStack(int metadata, Random rand, int fortune) {
      return isBlockFrontOfTreadmill(metadata) ? Item.getItemById(0) : super.getCloneItemStack(metadata, rand, fortune);
   }

   public static boolean isBlockFrontOfTreadmill(int metadata) {
      return (metadata & 8) != 0;
   }

   public void dropResources(Level world, int x, int y, int z, int metadata, float dropChance, int fortune) {
      if (!isBlockFrontOfTreadmill(metadata)) {
         super.dropResources(world, x, y, z, metadata, dropChance, 0);
      }
   }

   public int getMobilityFlag() {
      return 1;
   }

   public void onBlockHarvested(Level world, int x, int y, int z, int metadata, Player player) {
      if (player.getAbilities.instabuild && isBlockFrontOfTreadmill(metadata)) {
         int dir = getDirection(metadata);
         x -= directions[dir][0];
         z -= directions[dir][1];
         if (world.getBlockState(x, y, z) == this) {
            world.removeBlock(x, y, z);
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
