package com.fiskmods.heroes.common.block;

/** Port fiel de BlockSCEternium (1.7.10): supercharged eternium, luz 1.0, beacon base. */
public class BlockSCEternium extends BlockSH {
   public BlockSCEternium() {
      super(Material.rock, 20.0F, 6000.0F, 1.0F);
      this.setHarvestLvl("pickaxe", 3);
   }

   public boolean isBeaconBase() {
      return true;
   }
}
