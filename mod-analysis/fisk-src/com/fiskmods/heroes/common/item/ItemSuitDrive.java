package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.util.SHFormatHelper;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;

public class ItemSuitDrive extends Item implements MessageItemTrigger.IItemDataCallback {
   public static final String TAG_SUITS = "Suits";
   public static final String TAG_INDEX = "SuitIndex";
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;
   @SideOnly(Side.CLIENT)
   private IIcon[] iconsActive;

   public ItemSuitDrive() {
      this.func_77625_d(1);
      this.func_77627_a(true);
   }

   public String func_77667_c(ItemStack stack) {
      int i = MathHelper.func_76125_a(stack.func_77960_j(), 0, 15);
      return super.func_77658_a() + "." + ItemDye.field_150923_a[i];
   }

   @Override
   public void receive(EntityPlayer sender, ItemStack stack, ByteBuf buf) {
      if (!sender.field_70170_p.field_72995_K) {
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
         sender.func_71029_a(SHAchievements.DOWNLOAD_SUIT);
      }
   }

   public static void toBytes(ByteBuf buf, List<Hero> list) {
      buf.writeByte(list.size());
      list.forEach(t -> ByteBufUtils.writeUTF8String(buf, t.getName()));
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
      List<String> data = get(stack);
      if (data.isEmpty()) {
         if (GuiScreen.func_146272_n()) {
            list.add(I18n.func_135052_a("tooltip.suitDrive.empty", new Object[0]));
            list.addAll(
               Minecraft.func_71410_x()
                  .field_71466_p
                  .func_78271_c(
                     EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.func_135052_a("tooltip.suitDrive.help", new Object[0]), 160
                  )
            );
         } else {
            list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.func_135052_a("tooltip.suitDrive.info", new Object[0]));
         }
      } else if (!GuiScreen.func_146272_n()) {
         list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + I18n.func_135052_a("tooltip.suitDrive.info", new Object[0]));
      } else {
         int sel = getIndex(stack);
         list.add(I18n.func_135052_a("tooltip.suitDrive.stored", new Object[0]));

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
      return this.func_77650_f(stack);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77650_f(ItemStack stack) {
      int i = MathHelper.func_76125_a(stack.func_77960_j(), 0, 15);
      return !get(stack).isEmpty() ? this.iconsActive[i] : this.icons[i];
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77617_a(int damage) {
      return this.icons[MathHelper.func_76125_a(damage, 0, 15)];
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tabs, List list) {
      for (int i = 0; i < 16; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_94581_a(IIconRegister iconRegister) {
      this.icons = new IIcon[16];
      this.iconsActive = new IIcon[16];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.func_94245_a(this.func_111208_A() + "_" + ItemDye.field_150921_b[i]);
         this.iconsActive[i] = iconRegister.func_94245_a(this.func_111208_A() + "_" + ItemDye.field_150921_b[i] + "_active");
      }
   }

   public static List<String> get(ItemStack stack) {
      if (stack.func_77942_o() && stack.func_77978_p().func_150297_b("Suits", 9)) {
         List<String> list = new ArrayList<>();
         NBTTagList tagList = stack.func_77978_p().func_150295_c("Suits", 8);

         for (int i = 0; i < tagList.func_74745_c(); i++) {
            list.add(tagList.func_150307_f(i));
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
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      NBTTagList tagList = new NBTTagList();
      list.forEach(t -> tagList.func_74742_a(new NBTTagString(t)));
      stack.func_77978_p().func_74782_a("Suits", tagList);
      return stack;
   }

   public static int getIndex(ItemStack stack) {
      return stack.func_77942_o() ? stack.func_77978_p().func_74771_c("SuitIndex") : 0;
   }

   public static ItemStack setIndex(ItemStack stack, int index) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74774_a("SuitIndex", (byte)index);
      return stack;
   }
}
