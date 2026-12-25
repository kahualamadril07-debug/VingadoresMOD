package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntityContainer (1.7.10): base com inventário. Inventário completo na fase 3. */
public class TileEntityContainer extends BlockEntity implements Container {
   public TileEntityContainer(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityContainer"), pos, state);
   }

   @Override
   public int getContainerSize() {
      return 0;
   }

   @Override
   public boolean isEmpty() {
      return true;
   }

   @Override
   public ItemStack getItem(int slot) {
      return ItemStack.EMPTY;
   }

   @Override
   public ItemStack removeItem(int slot, int amount) {
      return ItemStack.EMPTY;
   }

   @Override
   public ItemStack removeItemNoUpdate(int slot) {
      return ItemStack.EMPTY;
   }

   @Override
   public void setItem(int slot, ItemStack stack) {
   }

   @Override
   public boolean stillValid(Player player) {
      return true;
   }

   @Override
   public void clearContent() {
   }
}
