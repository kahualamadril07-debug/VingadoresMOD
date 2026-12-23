package com.fiskmods.heroes.common.item;

import java.io.File;
import java.util.List;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.world.level.level.Level;

public class ItemDebugBook extends ItemMetahumanLog {
   public ItemDebugBook() {
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Path", 8)) {
         String s = stack.getTagCompound().getString("Path");
         File file = new File(s);
         String[] astring = s.split("\\\\");
         if (astring != null) {
            int max = 3;
            s = "";

            for (int i = astring.length - 1; i >= Math.max(astring.length - max, 0); i--) {
               s = "/" + astring[i] + s;
            }

            if (!s.isEmpty() && astring.length - 1 < max) {
               s = s.substring(1);
            } else {
               s = "..." + s;
            }
         }

         list.add(s);
         if (!file.isFile() || !file.exists()) {
            list.add(EnumChatFormatting.RED + I18n.format("item.debug_book.invalid", new Object[0]));
         }
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      player.openGui("fiskheroes", 4, world, 1, stack.hasTagCompound() && stack.getTagCompound().hasKey("Path", 8) ? 1 : 0, 0);
      return stack;
   }
}
