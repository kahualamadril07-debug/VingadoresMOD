package com.fiskmods.heroes.common.dispenser;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

public class BehaviorTrickArrowDispense implements IBehaviorDispenseItem {
   public BehaviorTrickArrowDispense() {
   }

   public final ItemStack func_82482_a(IBlockSource source, ItemStack stack) {
      ItemStack stack1 = this.dispenseStack(source, stack);
      this.playDispenseSound(source, stack);
      this.spawnDispenseParticles(source, BlockDispenser.func_149937_b(source.func_82620_h()));
      return stack1;
   }

   protected void spawnDispenseParticles(IBlockSource source, EnumFacing facing) {
      source.func_82618_k().func_72926_e(2000, source.func_82623_d(), source.func_82622_e(), source.func_82621_f(), this.func_82488_a(facing));
   }

   private int func_82488_a(EnumFacing facing) {
      return facing.func_82601_c() + 1 + (facing.func_82599_e() + 1) * 3;
   }

   public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
      ArrowType type = ArrowType.getArrowById(stack.func_77960_j());
      IPosition pos = BlockDispenser.func_149939_a(source);
      if (type.canDispense(source, stack)) {
         type.shoot(source.func_82618_k(), null, source, null, stack.func_77979_a(1), 0.0F);
         return stack;
      } else {
         EnumFacing facing = BlockDispenser.func_149937_b(source.func_82620_h());
         BehaviorDefaultDispenseItem.func_82486_a(source.func_82618_k(), stack.func_77979_a(1), 6, facing, pos);
         return stack;
      }
   }

   protected void playDispenseSound(IBlockSource source, ItemStack stack) {
      ArrowType type = ArrowType.getArrowById(stack.func_77960_j());
      if (type.canDispense(source, stack)) {
         source.func_82618_k().func_72926_e(1002, source.func_82623_d(), source.func_82622_e(), source.func_82621_f(), 0);
      } else {
         source.func_82618_k().func_72926_e(1000, source.func_82623_d(), source.func_82622_e(), source.func_82621_f(), 0);
      }
   }
}
