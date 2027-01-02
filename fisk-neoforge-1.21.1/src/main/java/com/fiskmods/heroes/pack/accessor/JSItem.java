package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IProjectileWeapon;
import com.fiskmods.heroes.common.item.weapon.ItemChronosRifle;
import com.fiskmods.heroes.common.item.weapon.ItemRipHuntersGun;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Port fiel de JSItem (1.7.10): accessor JS de item.
 *  NOTA (1.21.1): sem metadata — damage() e o valor de durabilidade; getEnchantmentLevel(int)
 *  resolve o id numerico 1.7 via registro de encantamento; ramos fisktag de isRifle/isLaserGun
 *  omitidos (ItemFTWeapon nao portado); nbt() le o componente CUSTOM_DATA (molde BlockCreetleJar). */
@Accessor
public class JSItem {
   public static final JSItem EMPTY = new JSItem.Empty();
   final ItemStack stack;

   private JSItem(ItemStack itemstack) {
      this.stack = itemstack;
   }

   public static JSItem wrap(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? new JSItem(stack) : EMPTY;
   }

   @Accessor.ParamNames("item")
   @Accessor.Desc("Checks if this item is the same type, metadata, and NBT data as the specified item.")
   public boolean matches(JSItem t) {
      return t.stack != null && ItemStack.matches(this.stack, t.stack);
   }

   @Accessor.Desc("Checks if this item is an empty slot.")
   public boolean isEmpty() {
      return false;
   }

   @Accessor.Desc("Gets the registry name of this item.")
   public String name() {
      return BuiltInRegistries.ITEM.getKey(this.stack.getItem()).toString();
   }

   @Accessor.Desc("Gets the number of items that are in this stack of items.")
   public int stackSize() {
      return this.stack.getCount();
   }

   @Accessor.Desc("Gets the number of items that can be stacked in a single slot for this item type.")
   public int maxStackSize() {
      return this.stack.getMaxStackSize();
   }

   @Accessor.Desc("Gets the damage (durability removed) of this item. Alternatively, its metadata if it has any.")
   public int damage() {
      return this.stack.getDamageValue();
   }

   @Accessor.Desc("Gets the max durability of this item, i.e. how much damage it can take before breaking.")
   public int maxDamage() {
      return this.stack.getMaxDamage();
   }

   @Accessor.Desc("Gets the display name of this item.")
   public String displayName() {
      return this.stack.getHoverName().getString();
   }

   @Accessor.Desc("Checks if this item has an added Attack Damage value greater than 0.")
   public boolean isWeapon() {
      return FiskServerUtils.isWeapon(this.stack);
   }

   @Accessor.Desc("Checks if this item is a two-handed rifle weapon, like Chronos' for example.")
   public boolean isRifle() {
      // NOTA (1.21.1): ramo ItemFTWeapon/HoldingPose.DOUBLE do original omitido (fisktag nao portado)
      return this.stack.getItem() instanceof ItemChronosRifle;
   }

   @Accessor.Desc("Checks if this item is a traditional gun weapon, i.e. one that shoots bullets.")
   public boolean isGun() {
      return this.stack.getItem() instanceof IProjectileWeapon;
   }

   @Accessor.Desc("Checks if this item is a laser gun weapon, i.e. one that shoots energy bolts.")
   public boolean isLaserGun() {
      // NOTA (1.21.1): ramo ItemFTWeapon do original omitido (fisktag nao portado)
      return this.stack.getItem() instanceof ItemRipHuntersGun || this.stack.getItem() instanceof ItemChronosRifle;
   }

   @Accessor.Desc("Checks if this item needs two hands to be held, either by dual wielding or by holding it in both hands.")
   public boolean doesNeedTwoHands() {
      return IDualItem.test(this.stack) || this.isRifle();
   }

   @Accessor.Desc("Checks if this item has been renamed in an anvil.")
   public boolean isRenamed() {
      return this.stack.has(DataComponents.CUSTOM_NAME);
   }

   @Accessor.Desc("Checks if this item has any enchantments.")
   public boolean isEnchanted() {
      return this.stack.isEnchanted();
   }

   @Accessor.ParamNames("id")
   @Accessor.ParamDescs("The id of the enchantment")
   @Accessor.Desc("Gets the level of the specified enchantment on this item, or 0 if the enchantment is not present.")
   @SuppressWarnings("unchecked")
   public int getEnchantmentLevel(int id) {
      // NOTA (1.21.1): id numerico 1.7 resolvido via registro de encantamentos (byId);
      // registro data-driven acessado via BuiltInRegistries.REGISTRY (sem campo ENCHANTMENT);
      // invalido retorna 0
      // NOTA (1.21.1): meta-registry por ResourceLocation (get(ResourceKey) nao resolve genericos)
      @SuppressWarnings("unchecked")
      var registry = (net.minecraft.core.Registry<net.minecraft.world.item.enchantment.Enchantment>) BuiltInRegistries.REGISTRY
         .get(Registries.ENCHANTMENT.location());
      if (registry == null) {
         return 0;
      }
      return registry.getHolder(id).map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, this.stack)).orElse(0);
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
      var data = this.stack.get(DataComponents.CUSTOM_DATA);
      return JSNBT.wrap(data != null ? data.copyTag() : null, this.stack);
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
