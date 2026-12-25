package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.util.FiskServerUtils;
import com.google.common.base.Objects;
import com.fiskmods.heroes.common.compat.FMLLog;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.item.ItemStack;

public enum AlloyRecipes {
   INSTANCE;

   private final Map<AlloyRecipes.AlloyRecipe, ItemStack> alloyList = new HashMap<>();
   private final Map<ItemStack, Float> alloyExperience = new HashMap<>();

   AlloyRecipes() {
   }

   public void addAlloyRecipe(Object input1, Object input2, ItemStack stack, float experience) {
      ItemStack ingred1 = FiskServerUtils.getStackFrom(input1);
      ItemStack ingred2 = FiskServerUtils.getStackFrom(input2);
      if (this.getSmeltingResult(ingred1, ingred2) != null) {
         FMLLog.info("Ignored alloying recipe with conflicting input: {},{} = {}", new Object[]{ingred1, ingred2, stack});
      } else {
         this.alloyList.put(new AlloyRecipes.AlloyRecipe(ingred1, ingred2, stack), stack);
         this.alloyExperience.put(stack, experience);
      }
   }

   public AlloyRecipes.AlloyRecipe getAlloy(ItemStack input1, ItemStack input2) {
      for (Entry<AlloyRecipes.AlloyRecipe, ItemStack> entry : this.alloyList.entrySet()) {
         if (this.compareItemStacks(input1, input2, entry.getKey()) || this.compareItemStacks(input2, input1, entry.getKey())) {
            return entry.getKey();
         }
      }

      return null;
   }

   public ItemStack getSmeltingResult(ItemStack input1, ItemStack input2) {
      AlloyRecipes.AlloyRecipe alloy = this.getAlloy(input1, input2);
      return alloy != null ? alloy.output : null;
   }

   public float getSmeltingExperience(ItemStack stack) {
      float ret = stack.getItem().getSmeltingExperience(stack);
      if (ret != -1.0F) {
         return ret;
      }

      for (Entry<ItemStack, Float> entry : this.alloyExperience.entrySet()) {
         if (this.compareItemStacks(stack, entry.getKey())) {
            return entry.getValue();
         }
      }

      return 0.0F;
   }

   private boolean compareItemStacks(ItemStack input1, ItemStack input2, AlloyRecipes.AlloyRecipe alloy) {
      return this.compareItemStacks(input1, alloy.input1) && this.compareItemStacks(input2, alloy.input2);
   }

   private boolean compareItemStacks(ItemStack stack1, ItemStack stack2) {
      return stack1 == stack2
         || stack1 != null
            && stack2 != null
            && stack2.getItem() == stack1.getItem()
            && (stack2.getDamageValue() == 32767 || stack2.getDamageValue() == stack1.getDamageValue())
            && stack1.stackSize >= stack2.stackSize;
   }

   public Map<AlloyRecipes.AlloyRecipe, ItemStack> getSmeltingList() {
      return this.alloyList;
   }

   public class AlloyRecipe {
      public final ItemStack input1;
      public final ItemStack input2;
      public final ItemStack output;

      public AlloyRecipe(ItemStack ingredient1, ItemStack ingredient2, ItemStack result) {
         this.input1 = ingredient1;
         this.input2 = ingredient2;
         this.output = result;
      }

      @Override
      public int hashCode() {
         return Objects.hashCode(new Object[]{this.input1, this.input2});
      }

      @Override
      public String toString() {
         return String.format("Alloy[%s + %s = %s]", this.input1, this.input2, this.output);
      }
   }
}
