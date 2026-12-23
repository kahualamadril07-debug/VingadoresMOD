package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityPizza extends TileEntitySH {
   public Pizza pizza;

   public TileEntityPizza() {
   }

   @Override
   protected void readCustomNBT(NBTTagCompound nbt) {
      this.pizza = Pizza.readFromNBT(nbt.func_74775_l("Pizza"));
   }

   @Override
   protected void writeCustomNBT(NBTTagCompound nbt) {
      if (this.pizza != null) {
         nbt.func_74782_a("Pizza", this.pizza.writeToNBT(new NBTTagCompound()));
      }
   }
}
