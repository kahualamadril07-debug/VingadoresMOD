package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockDirectional;
import net.minecraft.world.level.block.ITileEntityProvider;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockBulletPress extends BlockDirectional implements ITileEntityProvider {
   public BlockBulletPress() {
      super(Material.iron);
      this.setHarvestLevel("pickaxe", 2);
      this.setHardness(10.0F);
      this.setResistance(100.0F);
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public int getRenderType() {
      return -1;
   }

   @SideOnly(Side.CLIENT)
   public AABB getSelectedBoundingBoxFromPool(Level world, int x, int y, int z) {
      this.setBounds(world.getBlockMetadata(x, y, z));
      return super.getSelectedBoundingBoxFromPool(world, x, y, z);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      this.setBounds(world.getBlockMetadata(x, y, z));
   }

   public void setBounds(int metadata) {
      if (isBottom(metadata)) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void addCollisionBoxesToList(Level world, int x, int y, int z, AABB aabb, List list, Entity entity) {
      int metadata = world.getBlockMetadata(x, y, z);
      int dir = getDirection(metadata);
      TileEntityBulletPress tile = null;
      boolean bottom = isBottom(metadata);
      float f = 0.0625F;
      float f1 = 0.0F;
      if (isBottom(metadata)) {
         tile = (TileEntityBulletPress)world.getTileEntity(x, y, z);
      } else if (world.getTileEntity(x, y - 1, z) instanceof TileEntityBulletPress) {
         tile = (TileEntityBulletPress)world.getTileEntity(x, y - 1, z);
      }

      if (tile != null) {
         f1 = tile.pressAmount * 4.5F;
      }

      this.addBox(0.0, 0.0, 0.0, 1.0, f * 12.0F, 1.0, x, y, z, dir, bottom, aabb, list);
      this.addBox(f / 2.0F, f * 12.0F, f * 2.0F, 1.0F - f / 2.0F, f * 13.0F, 1.0F - f * 6.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 2.25F, f * 13.0F, f * 2.5F, f * 4.25F, f * 17.0F, f * 9.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 4.25F, f * 13.0F, f * 2.5F, 1.0F - f * 2.25F, f * 17.0F, f * 9.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 5.5F, f * 13.0F, f * 2.5F, 1.0F - f * 5.5F, f * 17.0F, f * 9.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 2.0F, f * 17.0F, f * 2.0F, 1.0F - f * 2.0F, f * 18.0F, f * 10.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 5.0F, f * 18.0F, f * 5.0F, 1.0F - f * 5.0F, f * 19.0F, f * 7.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 6.5F, f * 18.0F, f * 3.5F, 1.0F - f * 6.5F, f * 20.0F, f * 8.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 1.5F, f * 12.0F, 1.0F - f * 4.5F, f * 5.5F, f * 19.0F, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 5.5F, f * 12.0F, 1.0F - f * 4.5F, 1.0F - f * 1.5F, f * 19.0F, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 2.0F, f * 19.0F - f1, 1.0F - f * 4.0F, f * 5.0F, f * 25.0F - f1, 1.0F - f, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 5.0F, f * 19.0F - f1, 1.0F - f * 4.0F, 1.0F - f * 2.0F, f * 25.0F - f1, 1.0F - f, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 1.5F, f * 25.0F - f1, 1.0F - f * 4.5F, f * 5.5F, f * 27.0F - f1, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 5.5F, f * 25.0F - f1, 1.0F - f * 4.5F, 1.0F - f * 1.5F, f * 27.0F - f1, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f, 2.0F - f * 5.0F - f1, f, 1.0F - f, 2.0, 1.0, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 1.5F, 2.0F - f * 6.0F - f1, f * 2.0F, 1.0F - f * 1.5F, 2.0F - f * 5.0F - f1, f * 10.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 3.0F, 2.0F - f * 8.0F - f1, f * 2.5F, 1.0F - f * 3.0F, 2.0F - f * 6.0F - f1, f * 9.5F, x, y, z, dir, bottom, aabb, list);
   }

   public void addBox(
      double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int x, int y, int z, int dir, boolean bottom, AABB aabb, List list
   ) {
      if (!bottom) {
         minY--;
         if (--maxY <= 0.0) {
            return;
         }

         if (minY < 0.0) {
            minY = 0.0;
         }
      } else {
         if (minY >= 1.0) {
            return;
         }

         if (maxY > 1.0) {
            maxY = 1.0;
         }
      }

      AABB aabb1;
      switch (dir) {
         case 1:
            aabb1 = AABB.getBoundingBox(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX);
            break;
         case 2:
            aabb1 = AABB.getBoundingBox(1.0 - maxX, minY, 1.0 - maxZ, 1.0 - minX, maxY, 1.0 - minZ);
            break;
         case 3:
            aabb1 = AABB.getBoundingBox(minZ, minY, 1.0 - maxX, maxZ, maxY, 1.0 - minX);
            break;
         default:
            aabb1 = AABB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
      }

      aabb1.offset(x, y, z);
      if (aabb1.intersectsWith(aabb)) {
         list.add(aabb1);
      }
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote && player.canPlayerEdit(x, y, z, side, player.getHeldItem())) {
         if (!isBottom(world.getBlockMetadata(x, y, z))) {
            y--;
         }

         if (world.getTileEntity(x, y, z) instanceof TileEntityBulletPress) {
            player.openGui("fiskheroes", 11, world, x, y, z);
         }
      }

      return true;
   }

   public void onNeighborBlockChange(Level world, int x, int y, int z, Block block) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (!isBottom(metadata)) {
         if (world.getBlock(x, y - 1, z) != this) {
            world.setBlockToAir(x, y, z);
         }
      } else if (world.getBlock(x, y + 1, z) != this) {
         world.setBlockToAir(x, y, z);
      }
   }

   public boolean canPlaceBlockAt(Level world, int x, int y, int z) {
      return y < world.getHeight() - 1 && super.canPlaceBlockAt(world, x, y, z) && super.canPlaceBlockAt(world, x, y + 1, z);
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      int rotation = Mth.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      world.setBlock(x, y, z, this, rotation, 2);
      world.setBlock(x, y + 1, z, this, rotation | 4, 2);
   }

   public int getMobilityFlag() {
      return 1;
   }

   public void onBlockHarvested(Level world, int x, int y, int z, int metadata, Player player) {
      if (player.capabilities.isCreativeMode && !isBottom(metadata) && world.getBlock(x, y - 1, z) == this) {
         world.setBlockToAir(x, y, z);
      }
   }

   @SubscribeEvent
   public boolean onBlockEventReceived(Level world, int x, int y, int z, int key, int value) {
      BlockEntity tile = world.getTileEntity(x, y, z);
      return tile != null && tile.receiveClientEvent(key, value);
   }

   public static boolean isBottom(int metadata) {
      return (metadata & 4) == 0;
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return isBottom(metadata) ? new TileEntityBulletPress() : null;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return ModBlocks.titaniumBlock.getIcon(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
   }
}
