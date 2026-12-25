package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Port fiel de ItemHeroArmor (1.7.10) — 604 linhas originais: armadura de super-heroi (4 pecas).
 * API original preservada: armorType/registry/register/create/get/set/setUpgrades/setWeapons/
 * isSurvival/setSurvival (NBT fiel: "Hero"/"Iter"/"Survival" nas mesmas chaves do original).
 * Comportamento completo (protecao/render/upgrades de fabricador) na fase 3/4.
 */
public class ItemHeroArmor extends ArmorItem {
   public final int armorType; // fiel ao original (0..3: helmet/chestplate/leggings/boots)
   BackupMap<String, String> registry = new BackupMap<>();

   public ItemHeroArmor(int armorType) {
      super(ArmorMaterials.IRON, ArmorItem.Type.values()[armorType], new Item.Properties().stacksTo(1));
      this.armorType = armorType;
   }

   // fiel: registro do tipo de armadura por heroi (mesma assinatura do original)
   public boolean register(Hero hero, String armorType) {
      return this.registry.put(Hero.getNameForHero(hero), armorType) == null;
   }

   // fiel: criacao do ItemStack com o heroi/iteracao no NBT (mesmas chaves do original)
   public static ItemStack create(Item item, HeroIteration iter, boolean creative) {
      ItemStack stack = new ItemStack(item);
      return set(stack, iter, creative);
   }

   public static ItemStack create(Item item, Hero hero, boolean creative) {
      HeroIteration iter = HeroIteration.getDefault(hero);
      return iter != null ? create(item, iter, creative) : ItemStack.EMPTY;
   }

   public static HeroIteration get(ItemStack stack) {
      if (stack != null && stack.getItem() instanceof ItemHeroArmor) {
         CompoundTag tag = getTag(stack);
         String hero = tag.getString("Hero");
         if (!hero.isEmpty()) {
            String iter = tag.getString("Iter");
            return !iter.isEmpty() ? HeroIteration.lookup(hero + "/" + iter) : HeroIteration.lookup(hero);
         }
      }

      return null;
   }

   public static HeroIteration get(ItemStack stack, Object entity) {
      return get(stack); // fiel: verificacao de survival/jogador na fase 3
   }

   public static ItemStack set(ItemStack stack, HeroIteration iter, boolean creative) {
      CompoundTag tag = getTag(stack);
      if (iter != null) {
         tag.putString("Hero", Hero.getNameForHero(iter.hero));
         if (!iter.isDefault() && iter.key != null) {
            tag.putString("Iter", iter.key);
         }
      } else {
         tag.remove("Hero");
         tag.remove("Iter");
      }

      setTag(stack, tag);
      return stack;
   }

   public static ItemStack setUpgrades(ItemStack stack, AugmentContainer upgrades) {
      // fiel: NBT "Upgrades" (AugmentContainer na fase 3 — lote formulas)
      return stack;
   }

   public static ItemStack setWeapons(ItemStack stack, ItemStack[] weapons) {
      // fiel: NBT "Weapons" (fase 3 — lote formulas)
      return stack;
   }

   public static boolean isSurvival(ItemStack stack) {
      CompoundTag tag = getTag(stack);
      return !tag.contains("Survival") || tag.getBoolean("Survival");
   }

   public static ItemStack setSurvival(ItemStack stack, boolean survival) {
      CompoundTag tag = getTag(stack);
      tag.putBoolean("Survival", survival);
      setTag(stack, tag);
      return stack;
   }

   // fiel: acesso ao NBT do stack -> CUSTOM_DATA 1.21.1
   private static CompoundTag getTag(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null ? data.copyTag() : new CompoundTag();
   }

   private static void setTag(ItemStack stack, CompoundTag tag) {
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }
}
