package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BlockDisplayStandWood extends BlockDisplayStand {
   public BlockDisplayStandWood(boolean top) {
      super(Material.wood, top);
      this.setHardness(0.5F);
      this.setHarvestLevel("axe", 0);
      this.setStepSound(Block.soundTypeWood);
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
   public void getSubBlocks(Item item, CreativeModeTab tab, List list) {
      for (int i = 0; i < RotatedPillarBlock.field_150096_a.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
