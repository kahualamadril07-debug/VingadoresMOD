package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.util.SHFormatHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: ItemSuitDrive original (1.7.10) — data drive com a lista de trajes (tag Suits) e o índice selecionado (SuitIndex), consumido pelo TileEntitySuitFabricator
// NOTA (1.21.1): NBT via CUSTOM_DATA; receive/toBytes (MessageItemTrigger) e o achievement DOWNLOAD_SUIT adiados à rede F7; ícones por dano (IIcon) e subitens criativos por dano omitidos (assets Fase 6 / F7).
public class ItemSuitDrive extends Item {
   public static final String TAG_SUITS = "Suits";
   public static final String TAG_INDEX = "SuitIndex";

   public ItemSuitDrive() {
      super(new Item.Properties().stacksTo(1));
   }

   // fiel: func_77667_c (getUnlocalizedName) original — nome + cor do dano 0..15
   @Override
   public String getDescriptionId(ItemStack stack) {
      int i = Mth.clamp(stack.getDamageValue(), 0, 15);
      return super.getDescriptionId(stack) + "." + DyeColor.byId(i).getSerializedName();
   }

   // fiel: addInformation original — tooltip por shift (lista de trajes / ajuda)
   @OnlyIn(Dist.CLIENT)
   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      List<String> data = get(stack);
      if (data.isEmpty()) {
         if (Screen.hasShiftDown()) {
            list.add(Component.translatable("tooltip.suitDrive.empty"));
            java.util.List<net.minecraft.util.FormattedCharSequence> list1 = Minecraft.getInstance().font.split(
               Component.literal(ChatFormatting.DARK_GRAY + "" + ChatFormatting.ITALIC + Component.translatable("tooltip.suitDrive.help").getString()), 160
            );

            for (int i = 0; i < list1.size(); i++) {
               StringBuilder sb = new StringBuilder();
               list1.get(i).accept((index, style, codePoint) -> {
                  sb.appendCodePoint(codePoint);
                  return true;
               });
               list.add(Component.literal(sb.toString()));
            }
         } else {
            list.add(Component.translatable("tooltip.suitDrive.info").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
         }
      } else if (!Screen.hasShiftDown()) {
         list.add(Component.translatable("tooltip.suitDrive.info").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
      } else {
         int sel = getIndex(stack);
         list.add(Component.translatable("tooltip.suitDrive.stored"));

         for (int i = 0; i < data.size(); i++) {
            Hero hero = Hero.getHeroFromName(data.get(i));
            if (hero != null) {
               String s = Math.abs(sel % data.size()) == i ? "> " + ChatFormatting.YELLOW : "  ";
               list.add(Component.literal(s + SHFormatHelper.formatHero(hero.getDefault())));
            }
         }
      }
   }

   public static List<String> get(ItemStack stack) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      if (tag.contains(TAG_SUITS, 9)) {
         List<String> list = new ArrayList<>();
         ListTag tagList = tag.getList(TAG_SUITS, 8);

         for (int i = 0; i < tagList.size(); i++) {
            list.add(tagList.getString(i));
         }

         return list;
      }

      return Collections.emptyList();
   }

   public static Stream<Hero> getHeroes(ItemStack stack) {
      return get(stack).stream().map(Hero::getHeroFromName).filter(Objects::nonNull);
   }

   public static ItemStack set(ItemStack stack, List<String> list) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      ListTag tagList = new ListTag();
      list.forEach(t -> tagList.add(StringTag.valueOf(t)));
      tag.put(TAG_SUITS, tagList);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      return stack;
   }

   public static int getIndex(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null ? data.copyTag().getByte(TAG_INDEX) : 0;
   }

   public static ItemStack setIndex(ItemStack stack, int index) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      tag.putByte(TAG_INDEX, (byte)index);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      return stack;
   }
}
