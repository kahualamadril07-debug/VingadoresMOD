package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;

public class BlockDisplayStandClay extends BlockDisplayStand {
   public BlockDisplayStandClay(boolean top) {
      super(Material.field_151576_e, top);
      this.func_149711_c(0.5F);
      this.setHarvestLevel("pickaxe", 0);
      this.func_149672_a(Block.field_149769_e);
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
   public void func_149666_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, 16));

      for (int i = 0; i < ItemDye.field_150921_b.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
