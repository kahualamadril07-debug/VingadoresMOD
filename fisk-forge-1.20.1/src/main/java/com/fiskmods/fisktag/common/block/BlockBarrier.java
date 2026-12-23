package com.fiskmods.fisktag.common.block;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.EnumCreatureType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class BlockBarrier extends Block {
   public BlockBarrier() {
      super(Material.rock);
      this.setLightOpacity(0);
      this.setBlockUnbreakable();
      this.setResistance(6000000.0F);
      this.disableStats();
   }

   public boolean isSideSolid(BlockGetter world, int x, int y, int z, ForgeDirection side) {
      return true;
   }

   public boolean canCreatureSpawn(EnumCreatureType type, BlockGetter world, int x, int y, int z) {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public int getMobilityFlag() {
      return 2;
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(Level world, int x, int y, int z, Random rand) {
      ItemStack stack = Minecraft.getMinecraft().thePlayer.getHeldItem();
      if (stack != null && stack.getItem() == Item.getItemFromBlock(this)) {
         SHParticleType.BARRIER.spawn(x + 0.5, y + 0.5, z + 0.5, 0.0, 0.0, 0.0);
      }
   }
}
