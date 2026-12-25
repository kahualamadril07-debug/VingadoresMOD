package com.fiskmods.heroes.common.dispenser;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import com.fiskmods.heroes.common.compat.IBehaviorDispenseItem;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Position;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class BehaviorTrickArrowDispense implements IBehaviorDispenseItem {
   public BehaviorTrickArrowDispense() {
   }

   public final ItemStack dispense(BlockSource source, ItemStack stack) {
      ItemStack stack1 = this.dispenseStack(source, stack);
      this.playDispenseSound(source, stack);
      this.spawnDispenseParticles(source, DispenserBlock.getFacingDirection(source.getBlockMetadata()));
      return stack1;
   }

   protected void spawnDispenseParticles(BlockSource source, Direction facing) {
      source.getWorld().levelEvent(2000, source.getXInt(), source.getYInt(), source.getZInt(), this.func_82488_a(facing));
   }

   private int func_82488_a(Direction facing) {
      return facing.getFrontOffsetX() + 1 + (facing.getFrontOffsetZ() + 1) * 3;
   }

   public ItemStack dispenseStack(BlockSource source, ItemStack stack) {
      ArrowType type = ArrowType.getArrowById(stack.getDamageValue());
      IPosition pos = DispenserBlock.getIPositionFromBlockSource(source);
      if (type.canDispense(source, stack)) {
         type.shoot(source.getWorld(), null, source, null, stack.splitStack(1), 0.0F);
         return stack;
      } else {
         Direction facing = DispenserBlock.getFacingDirection(source.getBlockMetadata());
         BehaviorDefaultDispenseItem.doDispense(source.getWorld(), stack.splitStack(1), 6, facing, pos);
         return stack;
      }
   }

   protected void playDispenseSound(BlockSource source, ItemStack stack) {
      ArrowType type = ArrowType.getArrowById(stack.getDamageValue());
      if (type.canDispense(source, stack)) {
         source.getWorld().levelEvent(1002, source.getXInt(), source.getYInt(), source.getZInt(), 0);
      } else {
         source.getWorld().levelEvent(1000, source.getXInt(), source.getYInt(), source.getZInt(), 0);
      }
   }
}
