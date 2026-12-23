package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.level.Level;

public class BlockSuitIterator extends Block {
   private IIcon iconTop;
   private IIcon iconBottom;
   private IIcon iconPowered;

   public BlockSuitIterator() {
      super(Material.iron);
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote && player.canPlayerEdit(x, y, z, side, player.getHeldItem())) {
         player.openGui("fiskheroes", 6, world, x, y, z);
      }

      return true;
   }

   public int tickRate(Level world) {
      return 1;
   }

   public void onNeighborBlockChange(Level world, int x, int y, int z, Block block) {
      boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z) || world.isBlockIndirectlyGettingPowered(x, y + 1, z);
      boolean prevPowered = world.getBlockMetadata(x, y, z) > 0;
      if (powered && !prevPowered) {
         world.setBlockMetadataWithNotify(x, y, z, 1, 2);
         if (!world.isRemote) {
            BlockEntity tileentity = world.getTileEntity(x, y + 1, z);
            if (tileentity instanceof TileEntityDisplayStandBase) {
               TileEntityDisplayStandBase tile = (TileEntityDisplayStandBase)tileentity;
               if (HeroTracker.getPartialHero(tile) != null) {
                  HeroIteration iter = HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(SHHelper.getEquipment(tile, 0)));
                  if (iter != null) {
                     do {
                        while ((iter = iter.hero.getIteration(iter.getId() + 1)) == null) {
                        }
                     } while (iter.isVanity());

                     for (int i = 0; i < 4; i++) {
                        ItemStack stack = tile.getStackInSlot(i);
                        if (stack != null) {
                           stack = ItemHeroArmor.set(stack, iter, false).copy();
                           tile.setInventorySlotContents(i, stack);
                        }
                     }

                     world.playAuxSFX(1000, x, y, z, 0);
                     tile.markDirty();
                  }
               }
            }
         }
      } else if (!powered && prevPowered) {
         world.setBlockMetadataWithNotify(x, y, z, 0, 2);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconBottom : (metadata == 0 ? this.blockIcon : this.iconPowered));
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon(this.getTextureName() + "_side");
      this.iconPowered = iconRegister.registerIcon(this.getTextureName() + "_side_powered");
      this.iconBottom = iconRegister.registerIcon(this.getTextureName() + "_bottom");
      this.iconTop = iconRegister.registerIcon(this.getTextureName() + "_top");
   }
}
