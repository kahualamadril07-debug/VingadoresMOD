package com.fiskmods.heroes.common.block;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.TorchBlock;

/**
 * Port fiel de BlockTorchUnlit (1.7.10): torch apagada; dropa/pick = torch normal (comportamento fiel).
 */
public class BlockTorchUnlit extends TorchBlock {
   public BlockTorchUnlit() {
      super(net.minecraft.core.particles.ParticleTypes.FLAME, Material.props(Material.circuits, 0.0F));
   }

   // fiel: drops/pickup devolvem a torch normal
   public Item func_149650_a(int metadata, java.util.Random rand, int fortune) {
      return Items.TORCH;
   }

   public ItemStack getPickBlock() {
      return new ItemStack(Items.TORCH);
   }
}
