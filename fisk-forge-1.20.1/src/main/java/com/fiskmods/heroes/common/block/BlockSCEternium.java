package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.render.block.RenderBlockSCEternium;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockSCEternium extends Block {
   public BlockSCEternium() {
      super(Material.rock);
      this.setHarvestLevel("pickaxe", 3);
      this.setHardness(20.0F);
      this.setResistance(6000.0F);
      this.setLightLevel(1.0F);
   }

   public boolean isBeaconBase(BlockGetter worldObj, int x, int y, int z, int beaconX, int beaconY, int beaconZ) {
      return true;
   }

   public int getRenderType() {
      return RenderBlockSCEternium.RENDER_ID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void randomDisplayTick(Level world, int x, int y, int z, Random rand) {
      for (int i = 0; i < 10; i++) {
         SHParticleType.ETERNIUM_AURA
            .spawn(
               x + 0.5 + (rand.nextFloat() * 2.0F - 1.0F) * 0.1,
               y + 0.5 + (rand.nextFloat() * 2.0F - 1.0F) * 0.1,
               z + 0.5 + (rand.nextFloat() * 2.0F - 1.0F) * 0.1,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return ModBlocks.eterniumBlock.getIcon(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
   }
}
