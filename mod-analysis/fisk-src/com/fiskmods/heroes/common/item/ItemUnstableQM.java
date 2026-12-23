package com.fiskmods.heroes.common.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.IIcon;

public class ItemUnstableQM extends ItemBlock {
   public ItemUnstableQM(Block block) {
      super(block);
      this.func_77656_e(0);
      this.func_77627_a(true);
   }

   public int func_77647_b(int damage) {
      return damage;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77617_a(int damage) {
      return this.field_150939_a.func_149735_b(2, damage);
   }
}
