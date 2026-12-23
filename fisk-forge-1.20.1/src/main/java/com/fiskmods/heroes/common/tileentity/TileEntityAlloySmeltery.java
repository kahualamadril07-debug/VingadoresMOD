package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockAlloySmeltery;
import com.fiskmods.heroes.common.recipe.AlloyRecipes;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.ISidedInventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public class TileEntityAlloySmeltery extends TileEntityContainer implements TileEntityContainer.ITileContainerListener, ISidedInventory {
   private static final int[] SLOTS_TOP = new int[]{3};
   private static final int[] SLOTS_BOTTOM = new int[]{2, 3};
   private static final int[] SLOTS_SIDES = new int[]{0, 1};
   public int fuelAmount;
   public int burnTime;
   public static final int MAX_FUEL_AMOUNT = 8;
   public static final int MAX_BURN_TIME = 200;

   public TileEntityAlloySmeltery() {
   }

   public int getSizeInventory() {
      return 4;
   }

   public String getInventoryName() {
      return "gui.alloy_smeltery";
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ItemStack input1 = this.getStackInSlot(0);
         ItemStack input2 = this.getStackInSlot(1);
         ItemStack fuel = this.getStackInSlot(3);
         if (this.fuelAmount == 0 && fuel != null && fuel.getItem() == Items.blaze_powder) {
            fuel = this.shrink(fuel, 3, 1);
            this.fuelAmount = 8;
         }

         boolean prevBurning = this.isBurning();
         boolean dirty = false;
         if (this.burnTime >= 200) {
            this.burnTime = 0;
         }

         if (this.fuelAmount > 0 && input1 != null && input2 != null) {
            AlloyRecipes.AlloyRecipe alloy = AlloyRecipes.INSTANCE.getAlloy(input1, input2);
            if (alloy != null) {
               ItemStack output = this.getStackInSlot(2);
               if ((
                     output == null
                        || output.isItemEqual(alloy.output)
                           && ItemStack.areItemStackTagsEqual(output, alloy.output)
                           && output.stackSize + alloy.output.stackSize < Math.min(this.getInventoryStackLimit(), output.getMaxStackSize())
                  )
                  && ++this.burnTime >= 200) {
                  if (input1.isItemEqual(alloy.input1)) {
                     input1 = this.shrink(input1, 0, alloy.input1.stackSize);
                     input2 = this.shrink(input2, 1, alloy.input2.stackSize);
                  } else {
                     input1 = this.shrink(input1, 0, alloy.input2.stackSize);
                     input2 = this.shrink(input2, 1, alloy.input1.stackSize);
                  }

                  if (output == null) {
                     this.setInventorySlotContents(2, alloy.output.copy());
                  } else {
                     output.stackSize = output.stackSize + alloy.output.stackSize;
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
            BlockAlloySmeltery.setState(this.isBurning(), this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         }

         if (dirty) {
            this.markDirty();
         }
      }
   }

   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
   }

   @Override
   public void readCustomNBT(CompoundTag compound) {
      super.readCustomNBT(compound);
      this.fuelAmount = compound.getInteger("FuelAmount");
      this.burnTime = compound.getInteger("BurnTime");
   }

   @Override
   public void writeCustomNBT(CompoundTag compound) {
      super.writeCustomNBT(compound);
      compound.setInteger("FuelAmount", (short)this.fuelAmount);
      compound.setInteger("BurnTime", (short)this.burnTime);
   }

   public boolean isBurning() {
      return this.burnTime > 0;
   }

   public int[] getSlotsForFace(int side) {
      return side == 0 ? SLOTS_BOTTOM : (side == 1 ? SLOTS_TOP : SLOTS_SIDES);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot != 2;
   }

   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      return this.isItemValidForSlot(slot, stack);
   }

   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return side != 0 || slot != 3;
   }
}
