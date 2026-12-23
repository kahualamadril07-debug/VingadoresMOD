package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWood;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BlockDisplayStandWood extends BlockDisplayStand {
   public BlockDisplayStandWood(boolean top) {
      super(Material.field_151575_d, top);
      this.func_149711_c(0.5F);
      this.setHarvestLevel("axe", 0);
      this.func_149672_a(Block.field_149766_f);
   }

   @Override
   public Block getBaseHalf() {
      return ModBlocks.woodDisplayStand;
   }

   @Override
   public Block getTopHalf() {
      return ModBlocks.woodDisplayStandTop;
   }

   @Override
   public boolean isDyable() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public void func_149666_a(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < BlockWood.field_150096_a.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
