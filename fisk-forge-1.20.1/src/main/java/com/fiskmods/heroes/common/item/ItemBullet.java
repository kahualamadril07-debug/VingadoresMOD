package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.bullet.modifier.BulletModifier;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.client.resources.language.I18n;

public class ItemBullet extends Item implements IItemListEntry {
   public static final EnumChatFormatting[] BAR_COLORS = new EnumChatFormatting[]{
      EnumChatFormatting.GREEN, EnumChatFormatting.YELLOW, EnumChatFormatting.GOLD, EnumChatFormatting.RED, EnumChatFormatting.DARK_RED
   };

   public ItemBullet() {
      this.setHasSubtypes(true);
   }

   public String getUnlocalizedName(ItemStack stack) {
      return super.getUnlocalizedName() + "." + Bullet.get(stack).getTip().getName();
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      Bullet bullet = Bullet.get(stack);
      BulletCasing casing = bullet.getCasing();
      BulletPropellant propellant = bullet.getPropellant();
      BulletModifier[] modifiers = bullet.getTip().getModifiers();
      boolean flag1 = GuiScreen.isCtrlKeyDown();
      list.add(getStrengthString(casing.tolerance) + " " + casing.getLocalizedName());
      list.add(getStrengthString(propellant.power) + " " + propellant.getLocalizedName());
      list.add("");
      if (modifiers.length > 0) {
         for (BulletModifier modifier : modifiers) {
            list.add(modifier.color.toString() + EnumChatFormatting.ITALIC + modifier.getLocalizedName());
            if (flag1) {
               List<String> list1 = Minecraft.getMinecraft().fontRendererObj.listFormattedStringToWidth(modifier.getLocalizedDesc(), 160);

               for (int i = 0; i < list1.size(); i++) {
                  list.add(EnumChatFormatting.ITALIC + (i == 0 ? "- " : "  ") + list1.get(i));
               }
            }
         }

         if (!flag1) {
            list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + Language.translateToLocal("tooltip.bullet.info"));
         }

         list.add("");
      }

      addDamageString(bullet.getDamage(), list);
      addFormattedString("tooltip.bullet.accuracy", bullet.getAccuracy() - 1.0F, list);
      addFormattedString("tooltip.bullet.range", bullet.getRange() - 1.0F, list);
      addFormattedString("tooltip.bullet.speed", bullet.getSpeed() - 1.0F, list);
      addRecoilString(propellant.getRecoil(), list);
   }

   public static String getStrengthString(int strength) {
      String s = " " + BAR_COLORS[strength - 1];
      int i = 0;

      while (i < 5) {
         s = s + "\u25ae";
         if (++i == strength) {
            s = s + EnumChatFormatting.DARK_GRAY;
         }
      }

      return s + EnumChatFormatting.GRAY;
   }

   public static void addDamageString(float f, List<String> list) {
      list.add(
         Language.translateToLocalFormatted(
            "tooltip.bullet.damage", new Object[]{EnumChatFormatting.GOLD + "+" + ItemStack.field_111284_a.format(f) + EnumChatFormatting.DARK_GREEN}
         )
      );
   }

   public static void addFormattedString(String s, float f, List<String> list) {
      if (f != 0.0F) {
         list.add(
            Language.translateToLocalFormatted(
               s,
               new Object[]{
                  (f < 0.0F ? EnumChatFormatting.RED : EnumChatFormatting.BLUE)
                     + (f > 0.0F ? "+" : "")
                     + ItemStack.field_111284_a.format(f * 100.0F)
                     + "%"
                     + EnumChatFormatting.DARK_GREEN
               }
            )
         );
      }
   }

   public static void addRecoilString(float f, List<String> list) {
      if (f != 1.0F) {
         list.add(
            Language.translateToLocalFormatted(
               "tooltip.bullet.recoil",
               new Object[]{
                  (f > 1.0F ? EnumChatFormatting.RED : EnumChatFormatting.BLUE)
                     + (f > 1.0F ? "+" : "")
                     + ItemStack.field_111284_a.format((f - 1.0F) * 100.0F)
                     + "%"
                     + EnumChatFormatting.DARK_GREEN
               }
            )
         );
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      for (BulletTip tip : BulletTip.REGISTRY) {
         for (BulletCasing casing : BulletCasing.REGISTRY) {
            for (BulletPropellant propellant : BulletPropellant.REGISTRY) {
               if (propellant.power <= casing.tolerance) {
                  list.add(new Bullet().set(propellant).set(casing).set(tip).create());
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
      Bullet bullet = new Bullet(damage);
      return pass > 0 ? bullet.getTip().getIcon() : bullet.getCasing().getIcon();
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      BulletPropellant.REGISTRY.forEach(t -> t.registerIcons(iconRegister));
      BulletCasing.REGISTRY.forEach(t -> t.registerIcons(iconRegister));
      BulletTip.REGISTRY.forEach(t -> t.registerIcons(iconRegister));
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.getUnlocalizedName();
   }
}
