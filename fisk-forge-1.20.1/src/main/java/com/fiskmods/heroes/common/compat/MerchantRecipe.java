package com.fiskmods.heroes.common.compat;

import net.minecraft.world.item.ItemStack;

/** Stub fiel de net.minecraft.village.MerchantRecipe (1.7.10). */
public class MerchantRecipe {
   private final ItemStack first;
   private final ItemStack second;
   private final ItemStack third;
   private int toolUses;
   private int maxTradeUses = 7;
   public MerchantRecipe(ItemStack first, ItemStack second, ItemStack third) { this.first = first; this.second = second; this.third = third; }
   public MerchantRecipe(ItemStack first, ItemStack third) { this(first, null, third); }
   public ItemStack getItemToBuy() { return this.first; }
   public ItemStack getSecondItemToBuy() { return this.second; }
   public ItemStack getItemToSell() { return this.third; }
   public boolean hasSecondItemToBuy() { return this.second != null; }
   public boolean isRecipeDisabled() { return this.toolUses >= this.maxTradeUses; }
   public void incrementToolUses() { this.toolUses++; }
   public int getToolUses() { return this.toolUses; }
   public int getMaxTradeUses() { return this.maxTradeUses; }
   public void increaseMaxTradeUses(int amount) { this.maxTradeUses += amount; }
}
