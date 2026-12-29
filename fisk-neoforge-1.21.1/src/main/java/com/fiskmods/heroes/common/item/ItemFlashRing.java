package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.collect.Iterables;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: ItemFlashRing original (1.7.10) integral — anel do Flash: guarda o traje miniaturizado
// (4 peças na tag "Items") e troca de traje ao usar (func_77659_a): vestindo um traje com o anel,
// guarda o atual e veste o contido; senão, veste o contido trocando peça a peça e esvazia o anel;
// sem nada contido e vestindo traje com anel, guarda o traje no anel e despe o jogador.
// NOTA (1.21.1): slots de armadura 1.7 (func_70062_b 1=botas..4=capacete) viram o índice direto do
// Inventory.armor (0=botas..3=capacete) e a ordem equipada é [capacete, peito, pernas, botas]
// (SHHelper.getEquipment do port); a tag do item mora no CUSTOM_DATA (get/set do stub mantidos).
// Subitens criativos (getSubItems original) viram evento de aba criativa (F7) — create/PREDICATE
// preservados p/ esse lote; a troca roda só no servidor (predição moderna, molde ItemPizza).
public class ItemFlashRing extends ItemUntextured implements IItemListEntry {
   private static final Predicate<Hero> PREDICATE = t -> Iterables.any(t.getEquipmentStacks(), t1 -> t1.getItem() == ModItems.flashRing);
   public static final String TAG_SUIT = "Suit";
   public static final String TAG_ITEMS = "Items";
   public static final String TAG_DISPENSED = "Dispensed";

   public ItemFlashRing() {
      super(new Item.Properties().stacksTo(1));
   }

   // fiel: addInformation (tooltip) — nome formatado do herói contido
   @OnlyIn(Dist.CLIENT)
   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      HeroIteration iter = getContainedHero(stack);
      if (iter != null) {
         tooltip.add(Component.literal(SHFormatHelper.formatHero(iter)));
      }
   }

   // fiel: func_77659_a (onItemRightClick) — a troca de traje do anel
   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide()) {
         CompoundTag root = getRoot(stack);
         if (root.contains(TAG_SUIT, 8)) {
            HeroIteration iter = HeroIteration.lookup(root.getString(TAG_SUIT));
            if (iter != null) {
               setContainedArmor(stack, iter.createArmorStacks());
            }

            root = getRoot(stack);
            root.remove(TAG_SUIT);
            setRoot(stack, root);
         }

         if (root.getBoolean(TAG_DISPENSED)) {
            root.remove(TAG_ITEMS);
            setRoot(stack, root);
         }

         if (root.contains(TAG_DISPENSED)) {
            root.remove(TAG_DISPENSED);
            setRoot(stack, root);
         }

         ItemStack[] equipment = SHHelper.getEquipment(player);
         HeroIteration iter = HeroTracker.getHeroIter(equipment, null);
         boolean dirty = false;
         root = getRoot(stack);
         if (root.contains(TAG_ITEMS, 9)) {
            ItemStack[] armorFromNBT = getArmorFromNBT(stack);
            if (iter != null && PREDICATE.test(iter.hero)) {
               setContainedArmor(stack, equipment);
               if (armorFromNBT != null) {
                  for (int i = 0; i < 4; i++) {
                     player.getInventory().armor.set(3 - i, armorFromNBT[i] == null ? ItemStack.EMPTY : armorFromNBT[i]);
                  }

                  dirty = true;
               }
            } else {
               if (armorFromNBT != null) {
                  for (int i = 0; i < 4; i++) {
                     this.swapArmor(player, armorFromNBT[i], 3 - i);
                  }

                  dirty = true;
               }

               root.remove(TAG_ITEMS);
               setRoot(stack, root);
            }
         } else if (iter != null && PREDICATE.test(iter.hero)) {
            setContainedArmor(stack, equipment);

            for (int i = 0; i < 4; i++) {
               player.getInventory().armor.set(i, ItemStack.EMPTY);
            }

            dirty = true;
         }

         if (stack.has(DataComponents.CUSTOM_DATA) && getRoot(stack).isEmpty()) {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
         }
      }

      return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
   }

   // fiel: swapArmor original — veste a peça do anel no slot, guardando a atual (inventário ou chão)
   public void swapArmor(Player player, ItemStack stack, int slot) {
      if (stack != null) {
         ItemStack armor = player.getInventory().armor.get(slot).copy();
         if (!armor.isEmpty() && !player.getInventory().add(armor)) {
            player.drop(armor, false);
         }

         player.getInventory().armor.set(slot, stack.copy());
      }
   }

   // fiel: getListItems original — delega aos subitens (hook moderno inexistente: lote criativo F7)
   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
   }

   // fiel: getPageLink original — nome não-localizado do item (func_77977_a decodificado)
   @Override
   public String getPageLink(ItemStack stack) {
      return stack.getItem().getDescriptionId(stack);
   }

   private static CompoundTag getRoot(ItemStack stack) {
      return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
   }

   private static void setRoot(ItemStack stack, CompoundTag root) {
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
   }

   // fiel: guarda as 4 pecas de armadura no item ("Items" — lista NBT com Slot)
   public static void setContainedArmor(ItemStack stack, ItemStack... stacks) {
      ListTag list = new ListTag();

      for (int i = 0; i < stacks.length; i++) {
         if (stacks[i] != null && !stacks[i].isEmpty()) {
            CompoundTag tag = SaveHelper.saveItemStack(stacks[i]);
            tag.putByte("Slot", (byte)i);
            list.add(tag);
         }
      }

      CompoundTag root = getRoot(stack);
      root.put(TAG_ITEMS, list);
      setRoot(stack, root);
   }

   // fiel: le as 4 pecas de armadura do item
   public static ItemStack[] getArmorFromNBT(ItemStack stack) {
      CompoundTag root = getRoot(stack);
      if (root.contains(TAG_ITEMS, 9)) {
         ListTag list = root.getList(TAG_ITEMS, 10);
         ItemStack[] stacks = new ItemStack[4];

         for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            byte slot = tag.getByte("Slot");
            if (slot >= 0 && slot < stacks.length) {
               stacks[slot] = SaveHelper.loadItemStack(tag);
            }
         }

         return stacks;
      }

      return null;
   }

   // fiel: heroi contido no anel (Items sem Dispensed, ou tag Suit)
   public static HeroIteration getContainedHero(ItemStack stack) {
      CompoundTag root = getRoot(stack);
      if (root.contains(TAG_ITEMS, 9) && !root.getBoolean(TAG_DISPENSED)) {
         return HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(getArmorFromNBT(stack)));
      }

      if (root.contains(TAG_SUIT, 8)) {
         return HeroIteration.lookup(root.getString(TAG_SUIT));
      }

      return null;
   }

   // fiel: create original — anel novo com a tag "Suit" (convertida em "Items" no primeiro uso)
   public static ItemStack create(Item item, HeroIteration iter) {
      ItemStack stack = new ItemStack(item);
      CompoundTag root = new CompoundTag();
      root.putString(TAG_SUIT, iter.toString());
      setRoot(stack, root);
      return stack;
   }

   public static ItemStack create(HeroIteration iter) {
      return create(ModItems.flashRing, iter);
   }
}
