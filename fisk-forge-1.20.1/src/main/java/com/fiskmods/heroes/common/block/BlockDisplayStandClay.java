package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

public class BlockDisplayStandClay extends BlockDisplayStand {
   public BlockDisplayStandClay(boolean top) {
      super(Material.rock, top);
      this.setHardness(0.5F);
      this.setHarvestLevel("pickaxe", 0);
      this.setStepSound(Block.soundTypeStone);
   }

   @Override
   public Block getBaseHalf() {
      return ModBlocks.clayDisplayStand;
   }

   @Override
   public Block getTopHalf() {
      return ModBlocks.clayDisplayStandTop;
   }

   @Override
   public boolean isDyable() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item, 1, 16));

      for (int i = 0; i < ItemDye.dyeIcons.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
