package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.bullet.modifier.BulletModifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemBullet extends Item implements IItemListEntry {
   public static final EnumChatFormatting[] BAR_COLORS = new EnumChatFormatting[]{
      EnumChatFormatting.GREEN, EnumChatFormatting.YELLOW, EnumChatFormatting.GOLD, EnumChatFormatting.RED, EnumChatFormatting.DARK_RED
   };

   public ItemBullet() {
      this.func_77627_a(true);
   }

   public String func_77667_c(ItemStack stack) {
      return super.func_77658_a() + "." + Bullet.get(stack).getTip().getName();
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      Bullet bullet = Bullet.get(stack);
      BulletCasing casing = bullet.getCasing();
      BulletPropellant propellant = bullet.getPropellant();
      BulletModifier[] modifiers = bullet.getTip().getModifiers();
      boolean flag1 = GuiScreen.func_146271_m();
      list.add(getStrengthString(casing.tolerance) + " " + casing.getLocalizedName());
      list.add(getStrengthString(propellant.power) + " " + propellant.getLocalizedName());
      list.add("");
      if (modifiers.length > 0) {
         for (BulletModifier modifier : modifiers) {
            list.add(modifier.color.toString() + EnumChatFormatting.ITALIC + modifier.getLocalizedName());
            if (flag1) {
               List<String> list1 = Minecraft.func_71410_x().field_71466_p.func_78271_c(modifier.getLocalizedDesc(), 160);

               for (int i = 0; i < list1.size(); i++) {
                  list.add(EnumChatFormatting.ITALIC + (i == 0 ? "- " : "  ") + list1.get(i));
               }
            }
         }

         if (!flag1) {
            list.add(EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC.toString() + StatCollector.func_74838_a("tooltip.bullet.info"));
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
         StatCollector.func_74837_a(
            "tooltip.bullet.damage", new Object[]{EnumChatFormatting.GOLD + "+" + ItemStack.field_111284_a.format(f) + EnumChatFormatting.DARK_GREEN}
         )
      );
   }

   public static void addFormattedString(String s, float f, List<String> list) {
      if (f != 0.0F) {
         list.add(
            StatCollector.func_74837_a(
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
            StatCollector.func_74837_a(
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
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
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
   public boolean func_77623_v() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77618_c(int damage, int pass) {
      Bullet bullet = new Bullet(damage);
      return pass > 0 ? bullet.getTip().getIcon() : bullet.getCasing().getIcon();
   }

   @SideOnly(Side.CLIENT)
   public void func_94581_a(IIconRegister iconRegister) {
      BulletPropellant.REGISTRY.forEach(t -> t.registerIcons(iconRegister));
      BulletCasing.REGISTRY.forEach(t -> t.registerIcons(iconRegister));
      BulletTip.REGISTRY.forEach(t -> t.registerIcons(iconRegister));
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.func_77977_a();
   }
}
