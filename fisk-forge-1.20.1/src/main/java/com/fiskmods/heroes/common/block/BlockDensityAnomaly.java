package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockDensityAnomaly;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockContainer;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockDensityAnomaly extends BlockContainer {
   public static int renderPass;
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public BlockDensityAnomaly() {
      super(Material.rock);
   }

   public int getMixedBrightnessForBlock(BlockGetter world, int x, int y, int z) {
      return renderPass == 0 ? 15728880 : super.getMixedBrightnessForBlock(world, x, y, z);
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public int getRenderType() {
      return RenderBlockDensityAnomaly.RENDER_ID;
   }

   public int getRenderColor(int metadata) {
      return -1;
   }

   public int colorMultiplier(BlockGetter world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (world.getTileEntity(x, y, z) instanceof TileEntityDensityAnomaly) {
         TileEntityDensityAnomaly tile = (TileEntityDensityAnomaly)world.getTileEntity(x, y, z);
         BlockDensityAnomaly.CoreType type = tile.getType();
         if (type == BlockDensityAnomaly.CoreType.WHITE) {
            if (renderPass == 0) {
               return 0;
            }

            return SHRenderHelper.getHex(SHRenderHelper.fade(-1, 0, tile.gravity / 2.0F));
         }

         if (type == BlockDensityAnomaly.CoreType.BLACK) {
            return 0;
         }

         if (renderPass == 0 && type == BlockDensityAnomaly.CoreType.NEGATIVE) {
            return SHRenderHelper.getHex(SHRenderHelper.fade(0, -1, -tile.gravity * 2.0F));
         }
      }

      return -1;
   }

   public AABB getCollisionBoundingBoxFromPool(Level world, int x, int y, int z) {
      return BlockDensityAnomaly.CoreType.get(world.getBlockMetadata(x, y, z)).isCollidable ? super.getCollisionBoundingBoxFromPool(world, x, y, z) : null;
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      BlockDensityAnomaly.CoreType type = BlockDensityAnomaly.CoreType.get(world.getBlockMetadata(x, y, z));
      if (world.getTileEntity(x, y, z) instanceof TileEntityDensityAnomaly) {
         TileEntityDensityAnomaly tile = (TileEntityDensityAnomaly)world.getTileEntity(x, y, z);
         ItemStack heldItem = player.getHeldItem();
         if (player.canPlayerEdit(x, y, z, side, heldItem) && tile.draining == tile.prevDraining && !world.isRemote) {
            ItemStack stack = tile.getStackInSlot(side);
            if (heldItem == null && stack != null || heldItem != null && tile.canInsertItem(side, heldItem, side)) {
               player.setCurrentItemOrArmor(0, stack);
               tile.setInventorySlotContents(side, heldItem);
               if (heldItem != null) {
                  tile.lastInteraction = player.getCommandSenderName();
               }

               tile.markBlockForUpdate();
               if (!world.isRemote) {
                  world.playSoundAtEntity(player, (heldItem == null ? SHSounds.ITEM_BATTERY_DETACH : SHSounds.ITEM_BATTERY_ATTACH).toString(), 1.0F, 1.0F);
               }

               return true;
            }
         }
      }

      return false;
   }

   public void onEntityCollidedWithBlock(Level world, int x, int y, int z, Entity entity) {
      BlockDensityAnomaly.CoreType type = BlockDensityAnomaly.CoreType.get(world.getBlockMetadata(x, y, z));
      if (type == BlockDensityAnomaly.CoreType.BLACK) {
         if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).attackEntityFrom(ModDamageSources.BLACK_HOLE, Float.MAX_VALUE);
         } else {
            entity.setDead();
         }
      } else if (type == BlockDensityAnomaly.CoreType.POSITIVE && entity instanceof ServerPlayer) {
         if (entity.dimension != ModDimensions.QUANTUM_REALM_ID) {
            world.setBlockToAir(x, y, z);
         }

         SHHelper.setInQuantumRealm((Player)entity);
      }
   }

   public void breakBlock(Level world, int x, int y, int z, Block block, int metadata) {
      FiskServerUtils.dropItems(world, x, y, z);
      world.updateNeighborsAboutBlockChange(x, y, z, block);
      super.breakBlock(world, x, y, z, block, metadata);
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityDensityAnomaly();
   }

   public IIcon getIcon(int side, int metadata) {
      return renderPass == 1 ? this.blockIcon : this.icons[metadata == 0 ? 0 : 1];
   }

   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.icons = new IIcon[2];
      this.icons[0] = iconRegister.registerIcon(this.getTextureName() + "_positive");
      this.icons[1] = iconRegister.registerIcon(this.getTextureName() + "_negative");
   }

   public enum CoreType {
      POSITIVE(false),
      NEGATIVE(true),
      BLACK(false),
      WHITE(true);

      public final boolean isCollidable;

      CoreType(boolean collidable) {
         this.isCollidable = collidable;
      }

      public static BlockDensityAnomaly.CoreType get(int metadata) {
         return metadata >= 0 && metadata < values().length ? values()[metadata] : POSITIVE;
      }
   }
}
