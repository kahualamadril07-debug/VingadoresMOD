package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.bullet.modifier.BulletModifier;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.ChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.locale.Language;

public class ItemBullet extends Item implements IItemListEntry {
   public static final ChatFormatting[] BAR_COLORS = new ChatFormatting[]{
      ChatFormatting.GREEN, ChatFormatting.YELLOW, ChatFormatting.GOLD, ChatFormatting.RED, ChatFormatting.DARK_RED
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
            list.add(modifier.color.toString() + ChatFormatting.ITALIC + modifier.getLocalizedName());
            if (flag1) {
               List<String> list1 = Minecraft.getMinecraft().fontRendererObj.listFormattedStringToWidth(modifier.getLocalizedDesc(), 160);

               for (int i = 0; i < list1.size(); i++) {
                  list.add(ChatFormatting.ITALIC + (i == 0 ? "- " : "  ") + list1.get(i));
               }
            }
         }

         if (!flag1) {
            list.add(ChatFormatting.DARK_GRAY + ChatFormatting.ITALIC.toString() + Language.translateToLocal("tooltip.bullet.info"));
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
            s = s + ChatFormatting.DARK_GRAY;
         }
      }

      return s + ChatFormatting.GRAY;
   }

   public static void addDamageString(float f, List<String> list) {
      list.add(
         Language.translateToLocalFormatted(
            "tooltip.bullet.damage", new Object[]{ChatFormatting.GOLD + "+" + ItemStack.field_111284_a.format(f) + ChatFormatting.DARK_GREEN}
         )
      );
   }

   public static void addFormattedString(String s, float f, List<String> list) {
      if (f != 0.0F) {
         list.add(
            Language.translateToLocalFormatted(
               s,
               new Object[]{
                  (f < 0.0F ? ChatFormatting.RED : ChatFormatting.BLUE)
                     + (f > 0.0F ? "+" : "")
                     + ItemStack.field_111284_a.format(f * 100.0F)
                     + "%"
                     + ChatFormatting.DARK_GREEN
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
                  (f > 1.0F ? ChatFormatting.RED : ChatFormatting.BLUE)
                     + (f > 1.0F ? "+" : "")
                     + ItemStack.field_111284_a.format((f - 1.0F) * 100.0F)
                     + "%"
                     + ChatFormatting.DARK_GREEN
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
