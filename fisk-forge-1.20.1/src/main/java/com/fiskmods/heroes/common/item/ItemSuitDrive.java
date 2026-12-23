package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;

public class ItemSuitDrive extends Item implements MessageItemTrigger.IItemDataCallback {
   public static final String TAG_SUITS = "Suits";
   public static final String TAG_INDEX = "SuitIndex";
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;
   @SideOnly(Side.CLIENT)
   private IIcon[] iconsActive;

   public ItemSuitDrive() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
   }

   public String getUnlocalizedName(ItemStack stack) {
      int i = Mth.clamp_int(stack.getMetadata(), 0, 15);
      return super.getUnlocalizedName() + "." + ItemDye.dyeColorNames[i];
   }

   @Override
   public void receive(Player sender, ItemStack stack, ByteBuf buf) {
      if (!sender.worldObj.isRemote) {
         List<String> list = new ArrayList<>();
         int i = buf.readByte() & 255;

         for (int j = 0; j < i; j++) {
            Hero hero = Hero.getHeroFromName(ByteBufUtils.readUTF8String(buf));
            if (hero != null) {
               list.add(hero.getName());
            }
         }

         int sel = getIndex(stack);
         if (list.size() > 0 && (sel < 0 || sel >= list.size())) {
            setIndex(stack, Math.abs(sel) % list.size());
         }

         set(stack, list);
         sender.triggerAchievement(SHAchievements.DOWNLOAD_SUIT);
      }
   }

   public static void toBytes(ByteBuf buf, List<Hero> list) {
      buf.writeByte(list.size());
      list.forEach(t -> ByteBufUtils.writeUTF8String(buf, t.getName()));
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean advanced) {
      List<String> data = get(stack);
      if (data.isEmpty()) {
         if (GuiScreen.isShiftKeyDown()) {
            list.add(I18n.format("tooltip.suitDrive.empty", new Object[0]));
            list.addAll(
               Minecraft.getMinecraft()
                  .fontRendererObj
                  .listFormattedStringToWidth(
                     EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.format("tooltip.suitDrive.help", new Object[0]), 160
                  )
            );
         } else {
            list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.format("tooltip.suitDrive.info", new Object[0]));
         }
      } else if (!GuiScreen.isShiftKeyDown()) {
         list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.format("tooltip.suitDrive.info", new Object[0]));
      } else {
         int sel = getIndex(stack);
         list.add(I18n.format("tooltip.suitDrive.stored", new Object[0]));

         for (int i = 0; i < data.size(); i++) {
            Hero hero = Hero.getHeroFromName(data.get(i));
            if (hero != null) {
               String s = Math.abs(sel % data.size()) == i ? "> " + EnumChatFormatting.YELLOW : "  ";
               list.add(s + SHFormatHelper.formatHero(hero.getDefault()));
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int pass) {
      return this.getIconIndex(stack);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconIndex(ItemStack stack) {
      int i = Mth.clamp_int(stack.getMetadata(), 0, 15);
      return !get(stack).isEmpty() ? this.iconsActive[i] : this.icons[i];
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int damage) {
      return this.icons[Mth.clamp_int(damage, 0, 15)];
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tabs, List list) {
      for (int i = 0; i < 16; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new IIcon[16];
      this.iconsActive = new IIcon[16];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.registerIcon(this.getIconString() + "_" + ItemDye.dyeIcons[i]);
         this.iconsActive[i] = iconRegister.registerIcon(this.getIconString() + "_" + ItemDye.dyeIcons[i] + "_active");
      }
   }

   public static List<String> get(ItemStack stack) {
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Suits", 9)) {
         List<String> list = new ArrayList<>();
         ListTag tagList = stack.getTagCompound().getTagList("Suits", 8);

         for (int i = 0; i < tagList.tagCount(); i++) {
            list.add(tagList.getStringTagAt(i));
         }

         return list;
      } else {
         return Collections.EMPTY_LIST;
      }
   }

   public static Stream<Hero> getHeroes(ItemStack stack) {
      return get(stack).stream().map(Hero::getHeroFromName).filter(Objects::nonNull);
   }

   public static ItemStack set(ItemStack stack, List<String> list) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      ListTag tagList = new ListTag();
      list.forEach(t -> tagList.appendTag(new StringTag(t)));
      stack.getTagCompound().setTag("Suits", tagList);
      return stack;
   }

   public static int getIndex(ItemStack stack) {
      return stack.hasTagCompound() ? stack.getTagCompound().getByte("SuitIndex") : 0;
   }

   public static ItemStack setIndex(ItemStack stack, int index) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setByte("SuitIndex", (byte)index);
      return stack;
   }
}
