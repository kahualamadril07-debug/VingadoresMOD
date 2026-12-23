package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.render.block.RenderBlockSCEternium;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSCEternium extends Block {
   public BlockSCEternium() {
      super(Material.field_151576_e);
      this.setHarvestLevel("pickaxe", 3);
      this.func_149711_c(20.0F);
      this.func_149752_b(6000.0F);
      this.func_149715_a(1.0F);
   }

   public boolean isBeaconBase(IBlockAccess worldObj, int x, int y, int z, int beaconX, int beaconY, int beaconZ) {
      return true;
   }

   public int func_149645_b() {
      return RenderBlockSCEternium.RENDER_ID;
   }

   public boolean func_149662_c() {
      return false;
   }

   public boolean func_149686_d() {
      return false;
   }

   public void func_149734_b(World world, int x, int y, int z, Random rand) {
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
   public IIcon func_149691_a(int side, int metadata) {
      return ModBlocks.eterniumBlock.func_149691_a(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
   }
}
