// Port fiel de ItemBullet (1.7.10): munição montada (ponta/cápsula/propelente via damage=hash).
// NOTA (1.21.1): hasSubtypes/getSubItems viram getListItems (IItemListEntry) + damage value;
// IIcon/getIcon sem equivalente (textura via modelo do item, lote de assets).
package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.bullet.modifier.BulletModifier;
import java.text.DecimalFormat;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ItemBullet extends Item implements IItemListEntry {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.##");
   public static final ChatFormatting[] BAR_COLORS = new ChatFormatting[]{
      ChatFormatting.GREEN, ChatFormatting.YELLOW, ChatFormatting.GOLD, ChatFormatting.RED, ChatFormatting.DARK_RED
   };

   public ItemBullet() {
      super(new Item.Properties().stacksTo(64));
   }

   @Override
   public Component getName(ItemStack stack) {
      return Component.literal(super.getName(stack).getString() + "." + Bullet.get(stack).getTip().getName());
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      Bullet bullet = Bullet.get(stack);
      BulletCasing casing = bullet.getCasing();
      BulletPropellant propellant = bullet.getPropellant();
      BulletModifier[] modifiers = bullet.getTip().getModifiers();
      boolean flag1 = Screen.hasAltDown();
      list.add(Component.literal(getStrengthString(casing.tolerance) + " " + casing.getLocalizedName()));
      list.add(Component.literal(getStrengthString(propellant.power) + " " + propellant.getLocalizedName()));
      list.add(Component.empty());
      if (modifiers.length > 0) {
         for (BulletModifier modifier : modifiers) {
            list.add(Component.literal(modifier.color.toString() + ChatFormatting.ITALIC + modifier.getLocalizedName()));
            if (flag1) {
               java.util.List<net.minecraft.util.FormattedCharSequence> list1 = Minecraft.getInstance().font.split(Component.literal(modifier.getLocalizedDesc()), 160);

               for (int i = 0; i < list1.size(); i++) {
                  StringBuilder sb = new StringBuilder();
                  list1.get(i).accept((index, style, codePoint) -> {
                     sb.appendCodePoint(codePoint);
                     return true;
                  });
                  list.add(Component.literal(ChatFormatting.ITALIC + (i == 0 ? "- " : "  ") + sb));
               }
            }
         }

         if (!flag1) {
            list.add(Component.translatable("tooltip.bullet.info").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
         }

         list.add(Component.empty());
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
         s = s + "▮";
         if (++i == strength) {
            s = s + ChatFormatting.DARK_GRAY;
         }
      }

      return s + ChatFormatting.GRAY;
   }

   public static void addDamageString(float f, List<Component> list) {
      list.add(
         Component.translatable(
            "tooltip.bullet.damage", ChatFormatting.GOLD + "+" + DECIMAL_FORMAT.format(f) + ChatFormatting.DARK_GREEN
         )
      );
   }

   public static void addFormattedString(String s, float f, List<Component> list) {
      if (f != 0.0F) {
         list.add(
            Component.translatable(
               s,
               (f < 0.0F ? ChatFormatting.RED : ChatFormatting.BLUE)
                  + (f > 0.0F ? "+" : "")
                  + DECIMAL_FORMAT.format(f * 100.0F)
                  + "%"
                  + ChatFormatting.DARK_GREEN
            )
         );
      }
   }

   public static void addRecoilString(float f, List<Component> list) {
      if (f != 1.0F) {
         list.add(
            Component.translatable(
               "tooltip.bullet.recoil",
               (f > 1.0F ? ChatFormatting.RED : ChatFormatting.BLUE)
                  + (f > 1.0F ? "+" : "")
                  + DECIMAL_FORMAT.format((f - 1.0F) * 100.0F)
                  + "%"
                  + ChatFormatting.DARK_GREEN
            )
         );
      }
   }

   // fiel: func_150895_a (getSubItems) — todas as combinações ponta/capsula/propelente
   @OnlyIn(Dist.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List<ItemStack> list) {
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

   @OnlyIn(Dist.CLIENT)
   @Override
   public boolean isFoil(ItemStack stack) {
      return true;
   }

   @Override
   @SuppressWarnings({"rawtypes", "unchecked"})
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.getDescriptionId();
   }
}
