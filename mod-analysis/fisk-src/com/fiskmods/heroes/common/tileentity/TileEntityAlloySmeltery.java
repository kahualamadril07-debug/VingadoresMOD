package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockAlloySmeltery;
import com.fiskmods.heroes.common.recipe.AlloyRecipes;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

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

   public int func_70302_i_() {
      return 4;
   }

   public String func_145825_b() {
      return "gui.alloy_smeltery";
   }

   public void func_145845_h() {
      if (!this.field_145850_b.field_72995_K) {
         ItemStack input1 = this.func_70301_a(0);
         ItemStack input2 = this.func_70301_a(1);
         ItemStack fuel = this.func_70301_a(3);
         if (this.fuelAmount == 0 && fuel != null && fuel.func_77973_b() == Items.field_151065_br) {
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
               ItemStack output = this.func_70301_a(2);
               if ((
                     output == null
                        || output.func_77969_a(alloy.output)
                           && ItemStack.func_77970_a(output, alloy.output)
                           && output.field_77994_a + alloy.output.field_77994_a < Math.min(this.func_70297_j_(), output.func_77976_d())
                  )
                  && ++this.burnTime >= 200) {
                  if (input1.func_77969_a(alloy.input1)) {
                     input1 = this.shrink(input1, 0, alloy.input1.field_77994_a);
                     input2 = this.shrink(input2, 1, alloy.input2.field_77994_a);
                  } else {
                     input1 = this.shrink(input1, 0, alloy.input2.field_77994_a);
                     input2 = this.shrink(input2, 1, alloy.input1.field_77994_a);
                  }

                  if (output == null) {
                     this.func_70299_a(2, alloy.output.func_77946_l());
                  } else {
                     output.field_77994_a = output.field_77994_a + alloy.output.field_77994_a;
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
            BlockAlloySmeltery.setState(this.isBurning(), this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e);
         }

         if (dirty) {
            this.func_70296_d();
         }
      }
   }

   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
   }

   @Override
   public void readCustomNBT(NBTTagCompound compound) {
      super.readCustomNBT(compound);
      this.fuelAmount = compound.func_74762_e("FuelAmount");
      this.burnTime = compound.func_74762_e("BurnTime");
   }

   @Override
   public void writeCustomNBT(NBTTagCompound compound) {
      super.writeCustomNBT(compound);
      compound.func_74768_a("FuelAmount", (short)this.fuelAmount);
      compound.func_74768_a("BurnTime", (short)this.burnTime);
   }

   public boolean isBurning() {
      return this.burnTime > 0;
   }

   public int[] func_94128_d(int side) {
      return side == 0 ? SLOTS_BOTTOM : (side == 1 ? SLOTS_TOP : SLOTS_SIDES);
   }

   @Override
   public boolean func_94041_b(int slot, ItemStack stack) {
      return slot != 2;
   }

   public boolean func_102007_a(int slot, ItemStack stack, int side) {
      return this.func_94041_b(slot, stack);
   }

   public boolean func_102008_b(int slot, ItemStack stack, int side) {
      return side != 0 || slot != 3;
   }
}
