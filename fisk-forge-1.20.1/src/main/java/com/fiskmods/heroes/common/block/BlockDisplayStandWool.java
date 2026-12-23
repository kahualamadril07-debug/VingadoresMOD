package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

public class BlockDisplayStandWool extends BlockDisplayStand {
   public BlockDisplayStandWool(boolean top) {
      super(Material.cloth, top);
      this.setHardness(0.5F);
      this.setStepSound(Block.soundTypeCloth);
   }

   @Override
   public Block getBaseHalf() {
      return ModBlocks.displayStand;
   }

   @Override
   public Block getTopHalf() {
      return ModBlocks.displayStandTop;
   }

   @Override
   public boolean isDyable() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeModeTab tab, List list) {
      for (int i = 0; i < ItemDye.dyeIcons.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
