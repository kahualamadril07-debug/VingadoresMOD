package com.fiskmods.fisktag.common.block;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class BlockBarrier extends Block {
   public BlockBarrier() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.rock));
      this.setLightOpacity(0);
      this.setBlockUnbreakable();
      this.setResistance(6000000.0F);
      this.disableStats();
   }

   public boolean isSideSolid(BlockGetter world, int x, int y, int z, ForgeDirection side) {
      return true;
   }

   public boolean canCreatureSpawn(MobCategory type, BlockGetter world, int x, int y, int z) {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderShape() {
      return -1;
   }

   public boolean canOcclude() {
      return false;
   }

   public int getMobilityFlag() {
      return 2;
   }

   @SideOnly(Side.CLIENT)
   public void animateTick(Level world, int x, int y, int z, Random random) {
      ItemStack stack = Minecraft.getInstance().player.getMainHandItem();
      if (stack != null && stack.getItem() == Item.getItemFromBlock(this)) {
         SHParticleType.BARRIER.spawn(x + 0.5, y + 0.5, z + 0.5, 0.0, 0.0, 0.0);
      }
   }
}
