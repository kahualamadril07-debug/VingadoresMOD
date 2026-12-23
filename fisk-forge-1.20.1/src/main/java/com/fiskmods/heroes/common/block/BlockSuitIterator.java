package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.Level;

public class BlockSuitIterator extends Block {
   private IIcon iconTop;
   private IIcon iconBottom;
   private IIcon iconPowered;

   public BlockSuitIterator() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.iron));
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isClientSide && player.mayBuild(x, y, z, side, player.getMainHandItem())) {
         player.openGui("fiskheroes", 6, world, x, y, z);
      }

      return true;
   }

   public int getTickSpeed(Level world) {
      return 1;
   }

   public void neighborChanged(Level world, int x, int y, int z, Block block) {
      boolean powered = world.hasNeighborSignal(x, y, z) || world.hasNeighborSignal(x, y + 1, z);
      boolean prevPowered = world.getBlockMetadata(x, y, z) > 0;
      if (powered && !prevPowered) {
         world.setBlockMetadataWithNotify(x, y, z, 1, 2);
         if (!world.isClientSide) {
            BlockEntity tileentity = world.getBlockEntity(x, y + 1, z);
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

                     world.levelEvent(1000, x, y, z, 0);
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
