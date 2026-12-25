package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.block.BlockRotatedPillar;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.BlockGetter;

public class BlockDwarfStar extends BlockRotatedPillar {
   public BlockDwarfStar() {
      super(Material.iron);
      this.setStepSound(Block.soundTypeMetal);
      this.setHarvestLevel("pickaxe", 3);
      this.setHardness(17.5F);
      this.setResistance(4000.0F);
   }

   public boolean isBeaconBase(BlockGetter world, int x, int y, int z, int beaconX, int beaconY, int beaconZ) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   protected IIcon getSideIcon(int side) {
      return this.blockIcon;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.field_150164_N = iconRegister.registerIcon(this.getTextureName() + "_top");
      this.blockIcon = iconRegister.registerIcon(this.getTextureName());
   }
}
