package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockContainer;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatStyle;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockDisplayHologram extends BlockContainer {
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;
   @SideOnly(Side.CLIENT)
   private IIcon iconPowered;

   public BlockDisplayHologram() {
      super(Material.iron);
      this.setHarvestLevel("pickaxe", 2);
      this.setHardness(3.0F);
      this.setResistance(5.0F);
      this.setStepSound(Block.soundTypeMetal);
      this.setBlockBoundsForItemRender();
   }

   public void setBlockBoundsForItemRender() {
      float f = 0.125F;
      this.setBlockBounds(f, 0.0F, f, 1.0F - f, 0.0625F, 1.0F - f);
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!player.canPlayerEdit(x, y, z, side, player.getHeldItem())) {
         return false;
      }

      BlockEntity tileentity;
      if ((tileentity = world.getTileEntity(x, y, z)) instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram tile = (TileEntityDisplayHologram)tileentity;
         if (!player.isSneaking()) {
            player.openGui("fiskheroes", 12, world, x, y, z);
         } else {
            tile.swapArmor(player);
         }
      }

      return true;
   }

   public void onBlockClicked(Level world, int x, int y, int z, Player player) {
      super.onBlockClicked(world, x, y, z, player);
      BlockEntity tileentity;
      if (!world.isRemote && player.isSneaking() && (tileentity = world.getTileEntity(x, y, z)) instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram tile = (TileEntityDisplayHologram)tileentity;
         if (player.canPlayerEdit(x, y, z, 0, player.getHeldItem())) {
            if (!tile.isOwner(player)) {
               player.addChatMessage(
                  new ChatComponentTranslation("message.displayStand.notOwner", new Object[0])
                     .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
               );
               return;
            }

            tile.swapItem(player, 5, 4);
         }
      }
   }

   public void breakBlock(Level world, int x, int y, int z, Block block, int metadata) {
      FiskServerUtils.dropItems(world, x, y, z);
      world.updateNeighborsAboutBlockChange(x, y, z, block);
      super.breakBlock(world, x, y, z, block, metadata);
   }

   public void onNeighborBlockChange(Level world, int x, int y, int z, Block block) {
      this.onReceiveUpdate(world, x, y, z);
   }

   public void onBlockAdded(Level world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
      this.onReceiveUpdate(world, x, y, z);
   }

   public void onReceiveUpdate(Level world, int x, int y, int z) {
      BlockEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram hologram = (TileEntityDisplayHologram)tile;
         hologram.updateMarkers |= 1;
         hologram.updateRedstonePower();
      }
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      BlockEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram hologram = (TileEntityDisplayHologram)tile;
         hologram.setOwner(entity);
         if (entity.isSneaking()) {
            hologram.setRotation(180.0F + entity.rotationYaw);
         } else {
            int rot = Mth.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
            hologram.setRotation(180 + rot * 90);
         }
      }
   }

   public ItemStack getPickBlock(MovingObjectPosition target, Level world, int x, int y, int z, Player player) {
      return player.capabilities.isCreativeMode && player.isSneaking() ? null : super.getPickBlock(target, world, x, y, z, player);
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityDisplayHologram();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(BlockGetter world, int x, int y, int z, int side) {
      BlockEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram hologram = (TileEntityDisplayHologram)tile;
         return side == 0 ? this.iconBottom : (hologram.isRedstonePowered() ? this.iconPowered : this.blockIcon);
      } else {
         return super.getIcon(world, x, y, z, side);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 0 ? this.iconBottom : this.blockIcon;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.iconBottom = iconRegister.registerIcon(this.getTextureName() + "_bottom");
      this.iconPowered = iconRegister.registerIcon(this.getTextureName() + "_powered");
   }
}
