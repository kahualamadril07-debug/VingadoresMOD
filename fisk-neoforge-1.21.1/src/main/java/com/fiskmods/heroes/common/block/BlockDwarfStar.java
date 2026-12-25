package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;

/** Port fiel de BlockDwarfStar (1.7.10). BlockRotatedPillar -> RotatedPillarBlock 1.21.1. */
public class BlockDwarfStar extends RotatedPillarBlock {
   private String harvestToolClass;
   private int harvestLevel;

   public BlockDwarfStar() {
      super(Material.props(Material.ground, 17.5F, 4000.0F, -1.0F, SoundType.STONE));
      this.setHarvestLvl("pickaxe", 3);
   }

   public BlockDwarfStar setHarvestLvl(String toolClass, int level) {
      this.harvestToolClass = toolClass;
      this.harvestLevel = level;
      return this;
   }

   public boolean isBeaconBase() {
      return true;
   }
}
