package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.HoldingPose;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IProjectileWeapon;
import com.fiskmods.heroes.common.item.weapon.ItemChronosRifle;
import com.fiskmods.heroes.common.item.weapon.ItemRipHuntersGun;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Accessor
public class JSItem {
   public static final JSItem EMPTY = new JSItem.Empty();
   final ItemStack stack;

   private JSItem(ItemStack itemstack) {
      this.stack = itemstack;
   }

   public static JSItem wrap(ItemStack stack) {
      return stack != null ? new JSItem(stack) : EMPTY;
   }

   @Accessor.ParamNames("item")
   @Accessor.Desc("Checks if this item is the same type, metadata, and NBT data as the specified item.")
   public boolean matches(JSItem t) {
      return ItemStack.areItemStacksEqual(this.stack, t.stack);
   }

   @Accessor.Desc("Checks if this item is an empty slot.")
   public boolean isEmpty() {
      return false;
   }

   @Accessor.Desc("Gets the registry name of this item.")
   public String name() {
      return Item.itemRegistry.getNameForObject(this.stack.getItem());
   }

   @Accessor.Desc("Gets the number of items that are in this stack of items.")
   public int stackSize() {
      return this.stack.stackSize;
   }

   @Accessor.Desc("Gets the number of items that can be stacked in a single slot for this item type.")
   public int maxStackSize() {
      return this.stack.getMaxStackSize();
   }

   @Accessor.Desc("Gets the damage (durability removed) of this item. Alternatively, its metadata if it has any.")
   public int damage() {
      return this.stack.getMetadata();
   }

   @Accessor.Desc("Gets the max durability of this item, i.e. how much damage it can take before breaking.")
   public int maxDamage() {
      return this.stack.getMaxDurability();
   }

   @Accessor.Desc("Gets the display name of this item.")
   public String displayName() {
      return this.stack.getDisplayName();
   }

   @Accessor.Desc("Checks if this item has an added Attack Damage value greater than 0.")
   public boolean isWeapon() {
      return FiskServerUtils.isWeapon(this.stack);
   }

   @Accessor.Desc("Checks if this item is a two-handed rifle weapon, like Chronos' for example.")
   public boolean isRifle() {
      return this.stack.getItem() instanceof ItemFTWeapon
         ? FiskTagWeapon.get(this.stack).map(t -> t.holdingPose == HoldingPose.DOUBLE).orElse(true)
         : this.stack.getItem() instanceof ItemChronosRifle;
   }

   @Accessor.Desc("Checks if this item is a traditional gun weapon, i.e. one that shoots bullets.")
   public boolean isGun() {
      return this.stack.getItem() instanceof IProjectileWeapon;
   }

   @Accessor.Desc("Checks if this item is a laser gun weapon, i.e. one that shoots energy bolts.")
   public boolean isLaserGun() {
      return this.stack.getItem() instanceof ItemRipHuntersGun
         || this.stack.getItem() instanceof ItemChronosRifle
         || this.stack.getItem() instanceof ItemFTWeapon;
   }

   @Accessor.Desc("Checks if this item needs two hands to be held, either by dual wielding or by holding it in both hands.")
   public boolean doesNeedTwoHands() {
      return IDualItem.test(this.stack) || this.isRifle();
   }

   @Accessor.Desc("Checks if this item has been renamed in an anvil.")
   public boolean isRenamed() {
      return this.stack.hasDisplayName();
   }

   @Accessor.Desc("Checks if this item has any enchantments.")
   public boolean isEnchanted() {
      return this.stack.isItemEnchanted();
   }

   @Accessor.ParamNames("id")
   @Accessor.ParamDescs("The id of the enchantment")
   @Accessor.Desc("Gets the level of the specified enchantment on this item, or 0 if the enchantment is not present.")
   public int getEnchantmentLevel(int id) {
      return EnchantmentHelper.getEnchantmentLevel(id, this.stack);
   }

   @Accessor.ParamNames("id")
   @Accessor.ParamDescs("The id of the enchantment")
   @Accessor.Desc("Checks if this item has the specified enchantment.")
   public boolean hasEnchantment(int id) {
      return this.getEnchantmentLevel(id) > 0;
   }

   @Accessor.Desc("Gets the suit type of this item, if it is a piece of superhero armor.")
   public String suitType() {
      return String.valueOf(HeroIteration.getName(HeroTracker.getHeroIterFromArmor(this.stack)));
   }

   @Accessor.Desc("Gets the NBT compound tag of this item.")
   public JSNBT nbt() {
      return JSNBT.wrap(this.stack.getTagCompound(), this.stack);
   }

   @Override
   public String toString() {
      return this.name() + "@" + this.damage();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof String && this.name().equals(obj) ? true : this.toString().equals(String.valueOf(obj));
      }
   }

   private static class Empty extends JSItem {
      public Empty() {
         super(null);
      }

      @Override
      public boolean matches(JSItem t) {
         return t == EMPTY;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public String name() {
         return "minecraft:air";
      }

      @Override
      public int stackSize() {
         return 0;
      }

      @Override
      public int maxStackSize() {
         return 0;
      }

      @Override
      public int damage() {
         return 0;
      }

      @Override
      public int maxDamage() {
         return 0;
      }

      @Override
      public String displayName() {
         return "null";
      }

      @Override
      public boolean isWeapon() {
         return false;
      }

      @Override
      public boolean isRifle() {
         return false;
      }

      @Override
      public boolean isGun() {
         return false;
      }

      @Override
      public boolean isLaserGun() {
         return false;
      }

      @Override
      public boolean doesNeedTwoHands() {
         return false;
      }

      @Override
      public boolean isRenamed() {
         return false;
      }

      @Override
      public boolean isEnchanted() {
         return false;
      }

      @Override
      public int getEnchantmentLevel(int id) {
         return 0;
      }

      @Override
      public boolean hasEnchantment(int id) {
         return false;
      }

      @Override
      public String suitType() {
         return "null";
      }

      @Override
      public JSNBT nbt() {
         return JSNBT.EMPTY;
      }
   }
}
