package com.fiskmods.heroes.common.compat.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** Stub fiel de net.minecraft.item.ItemFood (1.7.10) — removida no 1.20.1. */
public class ItemFood extends Item {
   public int itemUseDuration = 32;
   public int healAmount = 4;
   public float saturationModifier = 0.6F;
   public boolean alwaysEdible = false;
   public boolean isWolfsFavoriteMeat = false;
   public Object potionId = null;
   public float potionEffectProbability = 0.0F;

   public ItemFood(int healAmount, float saturation, boolean isWolfFood) {
      super(new Item.Properties());
      this.healAmount = healAmount;
      this.saturationModifier = saturation;
      this.isWolfsFavoriteMeat = isWolfFood;
   }

   public ItemFood setPotionEffect(int id, int duration, int amplifier, float probability) {
      this.potionId = id;
      this.potionEffectProbability = probability;
      return this;
   }

   public ItemFood setAlwaysEdible() { this.alwaysEdible = true; return this; }
   public ItemFood setWolfFood() { this.isWolfsFavoriteMeat = true; return this; }
   public int getHealAmount(ItemStack stack) { return this.healAmount; }
   public float getSaturationModifier(ItemStack stack) { return this.saturationModifier; }
   public boolean isWolfsFavoriteMeat() { return this.isWolfsFavoriteMeat; }
   public ItemStack onEaten(ItemStack stack, Object world, Object player) { return stack; }
   public int getMaxItemUseDuration(ItemStack stack) { return this.itemUseDuration; }
   public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.EAT; }
}
