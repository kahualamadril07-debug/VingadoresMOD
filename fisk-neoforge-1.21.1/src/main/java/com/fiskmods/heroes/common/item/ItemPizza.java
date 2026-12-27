package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Port fiel de ItemPizza (1.7.10): sabor/ingredientes fiéis na fase 3. Assinatura (Block, boolean) preservada. */
public class ItemPizza extends BlockItem {
   public final boolean boxed; // fiel: flag boxed do original

   public ItemPizza(Block block, boolean boxed) {
      super(block, new Item.Properties());
      this.boxed = boxed;
   }

   // fiel: ItemPizza.get original — leitura da tag "Pizza" (CUSTOM_DATA no 1.21.1)
   public static com.fiskmods.heroes.common.recipe.pizza.Pizza get(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
      return data != null ? com.fiskmods.heroes.common.recipe.pizza.Pizza.readFromNBT(data.copyTag().getCompound("Pizza")) : null;
   }

   
   public static net.minecraft.world.item.ItemStack set(net.minecraft.world.item.ItemStack stack, com.fiskmods.heroes.common.recipe.pizza.Pizza pizza) {
      if (pizza != null) {
         net.minecraft.world.item.component.CustomData data = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
         net.minecraft.nbt.CompoundTag nbt = data.copyTag();
         net.minecraft.nbt.CompoundTag pizzaTag = new net.minecraft.nbt.CompoundTag();
         pizza.writeToNBT(pizzaTag);
         nbt.put("Pizza", pizzaTag);
         stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(nbt));
      }

      return stack;
   }

}
