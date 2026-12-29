package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// fiel: TileEntityPizza original (1.7.10) integral — carrega a Pizza colocada (ItemPizza.get/set),
// persistida na tag "Pizza" via readCustomNBT/writeCustomNBT originais
public class TileEntityPizza extends TileEntitySH {
   public Pizza pizza;

   public TileEntityPizza(BlockPos pos, BlockState state) {
      this(RegistryBuilder.getTileType("TileEntityPizza"), pos, state);
   }

   protected TileEntityPizza(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.loadAdditional(nbt, registries);
      this.pizza = Pizza.readFromNBT(nbt.getCompound("Pizza"));
   }

   @Override
   protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.saveAdditional(nbt, registries);
      if (this.pizza != null) {
         CompoundTag pizzaTag = new CompoundTag();
         this.pizza.writeToNBT(pizzaTag);
         nbt.put("Pizza", pizzaTag);
      }
   }
}
