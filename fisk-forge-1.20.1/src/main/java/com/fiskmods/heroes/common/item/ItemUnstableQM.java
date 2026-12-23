package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import com.fiskmods.heroes.common.compat.IIcon;

public class ItemUnstableQM extends BlockItem {
   public ItemUnstableQM(Block block) {
      super(block);
      this.setMaxDurability(0);
      this.setHasSubtypes(true);
   }

   public int getDamageValue(int damage) {
      return damage;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int damage) {
      return this.blockInstance.getItemIcon(2, damage);
   }
}
