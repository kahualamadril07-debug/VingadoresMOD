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

   // fiel a ItemPizza.get(stack) — leitura de pizza do NBT na fase 3
   public static Object get(net.minecraft.world.item.ItemStack stack) {
      return null;
   }

   // fiel: get/set (NBT "Pizza" — lógica original integral)
   public static com.fiskmods.heroes.common.recipe.pizza.Pizza get(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.nbt.CompoundTag nbt = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
      return nbt != null && nbt.contains("Pizza") ? com.fiskmods.heroes.common.recipe.pizza.Pizza.readFromNBT(nbt.getCompound("Pizza")) : null;
   }

   public static net.minecraft.world.item.ItemStack set(net.minecraft.world.item.ItemStack stack, com.fiskmods.heroes.common.recipe.pizza.Pizza pizza) {
      if (pizza != null) {
         net.minecraft.nbt.CompoundTag nbt = com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack);
         net.minecraft.nbt.CompoundTag pizzaTag = new net.minecraft.nbt.CompoundTag();
         pizza.writeToNBT(pizzaTag);
         nbt.put("Pizza", pizzaTag);
      }

      return stack;
   }

}
