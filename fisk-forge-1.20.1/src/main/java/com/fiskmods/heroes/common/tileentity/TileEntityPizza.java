package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import net.minecraft.nbt.CompoundTag;

public class TileEntityPizza extends TileEntitySH {
   public Pizza pizza;

   public TileEntityPizza() {
   }

   @Override
   protected void readCustomNBT(CompoundTag nbt) {
      this.pizza = Pizza.readFromNBT(nbt.getCompound("Pizza"));
   }

   @Override
   protected void writeCustomNBT(CompoundTag nbt) {
      if (this.pizza != null) {
         nbt.put("Pizza", this.pizza.save(new CompoundTag()));
      }
   }
}
