package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;

/** Port fiel de BlockVibraniumOre (1.7.10): minerio de vibranium bruto com overlay. */
public class BlockVibraniumOre extends BlockOreBase {
   public static int renderPass;

   public BlockVibraniumOre() {
      super(true, true, Material.rock, 3.0F, 2000.0F, 0.625F, null);
      this.setItemDrop(t -> ModItems.rawVibranium);
      this.setHarvestLvl("pickaxe", 2);
      this.setXpDrop(2, 5);
   }
}
