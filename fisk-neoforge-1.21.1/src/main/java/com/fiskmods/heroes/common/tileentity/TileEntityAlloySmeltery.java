package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockAlloySmeltery;
import com.fiskmods.heroes.common.recipe.AlloyRecipes;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// fiel: TileEntityAlloySmeltery original (1.7.10) integral — 4 slots (0/1 entradas, 2 saída, 3 combustível);
// 1 carvão = MAX_FUEL_AMOUNT (8) cargas; cada liga consome 1 carga após MAX_BURN_TIME (200) ticks de
// progresso com receita válida e saída cabível (complete a receita lendo o par em qualquer ordem)
// NOTA (1.21.1): func_145825_b (nome "gui.alloy_smeltery") fica p/ a GUI F7 — a base não expõe nome aqui.
public class TileEntityAlloySmeltery extends TileEntityContainer implements TileEntityContainer.ITileContainerListener, WorldlyContainer {
   private static final int[] SLOTS_TOP = new int[]{3};
   private static final int[] SLOTS_BOTTOM = new int[]{2, 3};
   private static final int[] SLOTS_SIDES = new int[]{0, 1};
   public int fuelAmount;
   public int burnTime;
   public static final int MAX_FUEL_AMOUNT = 8;
   public static final int MAX_BURN_TIME = 200;

   public TileEntityAlloySmeltery(BlockPos pos, BlockState state) {
      super(RegistryBuilder.getTileType("TileEntityAlloySmeltery"), pos, state);
   }

   @Override
   public int getSizeInventory() {
      return 4;
   }

   // fiel: func_145845_h (updateEntity) original — só no servidor, via ticker do bloco
   public void tick() {
      Level level = this.level;
      if (level == null) {
         return;
      }

      if (!level.isClientSide()) {
         ItemStack input1 = this.getItemStack(0);
         ItemStack input2 = this.getItemStack(1);
         ItemStack fuel = this.getItemStack(3);
         if (this.fuelAmount == 0 && !fuel.isEmpty() && fuel.is(Items.COAL)) {
            fuel = this.shrink(fuel, 3, 1);
            this.fuelAmount = 8;
         }

         boolean prevBurning = this.isBurning();
         boolean dirty = false;
         if (this.burnTime >= 200) {
            this.burnTime = 0;
         }

         if (this.fuelAmount > 0 && !input1.isEmpty() && !input2.isEmpty()) {
            AlloyRecipes.AlloyRecipe alloy = AlloyRecipes.INSTANCE.getAlloy(input1, input2);
            if (alloy != null) {
               ItemStack output = this.getItemStack(2);
               if ((output.isEmpty()
                        // fiel: a soma usa < (estrito) no original — mantido
                        || output.is(alloy.output.getItem())
                           && ItemStack.isSameItemSameComponents(output, alloy.output)
                           && output.getCount() + alloy.output.getCount() < Math.min(this.getMaxStackSize(), output.getMaxStackSize()))
                  && ++this.burnTime >= 200) {
                  if (input1.is(alloy.input1.getItem())) {
                     input1 = this.shrink(input1, 0, alloy.input1.getCount());
                     input2 = this.shrink(input2, 1, alloy.input2.getCount());
                  } else {
                     input1 = this.shrink(input1, 0, alloy.input2.getCount());
                     input2 = this.shrink(input2, 1, alloy.input1.getCount());
                  }

                  if (output.isEmpty()) {
                     this.setItem(2, alloy.output.copy());
                  } else {
                     output.setCount(output.getCount() + alloy.output.getCount());
                  }

                  this.fuelAmount--;
                  dirty = true;
               }
            } else {
               this.burnTime = 0;
            }
         } else {
            this.burnTime = 0;
         }

         if (prevBurning != this.isBurning()) {
            dirty = true;
            BlockAlloySmeltery.setState(this.isBurning(), level, this.worldPosition);
         }

         if (dirty) {
            this.setChanged();
         }
      }
   }

   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
   }

   @Override
   protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
      super.saveAdditional(compound, registries);
      compound.putShort("FuelAmount", (short)this.fuelAmount);
      compound.putShort("BurnTime", (short)this.burnTime);
   }

   @Override
   protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
      super.loadAdditional(compound, registries);
      this.fuelAmount = compound.getShort("FuelAmount");
      this.burnTime = compound.getShort("BurnTime");
   }

   public boolean isBurning() {
      return this.burnTime > 0;
   }

   // fiel: func_94128_d (getSlotsForFace) original — baixo {2,3}, cima {3}, lados {0,1}
   @Override
   public int[] getSlotsForFace(Direction side) {
      return side == Direction.DOWN ? SLOTS_BOTTOM : (side == Direction.UP ? SLOTS_TOP : SLOTS_SIDES);
   }

   // fiel: func_94041_b (canInsertItem) original — saída (slot 2) nunca recebe
   @Override
   public boolean canPlaceItem(int slot, ItemStack stack) {
      return slot != 2;
   }

   @Override
   public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
      return this.canPlaceItem(slot, stack);
   }

   // fiel: func_102008_b (canExtractItem) original — por baixo não extrai o combustível (slot 3)
   @Override
   public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
      return side != Direction.DOWN || slot != 3;
   }
}
