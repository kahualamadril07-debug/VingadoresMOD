package com.fiskmods.heroes.common.item;

import java.io.File;
import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemDebugBook extends ItemMetahumanLog {
   public ItemDebugBook() {
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      if (stack.func_77942_o() && stack.func_77978_p().func_150297_b("Path", 8)) {
         String s = stack.func_77978_p().func_74779_i("Path");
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
            list.add(EnumChatFormatting.RED + I18n.func_135052_a("item.debug_book.invalid", new Object[0]));
         }
      }
   }

   @Override
   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      player.openGui("fiskheroes", 4, world, 1, stack.func_77942_o() && stack.func_77978_p().func_150297_b("Path", 8) ? 1 : 0, 0);
      return stack;
   }
}
