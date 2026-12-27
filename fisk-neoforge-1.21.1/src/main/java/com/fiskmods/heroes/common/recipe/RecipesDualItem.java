package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IDualOptionalItem;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesDualItem (1.7.10): combinar dois itens duais — lógica original integral. NOTA: a cláusula de dano != 0 (meta 1.7) não tem equivalente no 1.21.1 e foi omitida. */
public class RecipesDualItem extends SHRecipe {
   public RecipesDualItem() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      Item type = null;
      int count = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            // fiel: (type != null && type != item) — type nunca atribuido no original (bug preservado)
            if (type != null && type != stack.getItem()
               || !(stack.getItem() instanceof IDualOptionalItem)
               || ((IDualOptionalItem)stack.getItem()).isDual(stack)) {
               return false;
            }

            count++;
         }
      }

      return count == 2;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            return IDualOptionalItem.setDual(new ItemStack(stack.getItem()));
         }
      }

      return null;
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return new ItemStack(ModItems.katana);
   }
}
