package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWood;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

public class ItemDisplayStand extends ItemBlock implements IItemListEntry {
   public static final int UNDYED = 16;

   public ItemDisplayStand(Block block) {
      super(block);
      this.func_77627_a(true);
   }

   public String func_77667_c(ItemStack stack) {
      String s = super.func_77658_a();
      int meta = stack.func_77960_j();
      if (this.field_150939_a == ModBlocks.woodDisplayStand) {
         return s + "." + BlockWood.field_150096_a[MathHelper.func_76125_a(meta, 0, BlockWood.field_150096_a.length - 1)];
      } else if (meta != 16 && this.field_150939_a != ModBlocks.glassDisplayStand) {
         int i = ItemDye.field_150923_a.length - 1;
         return s + "." + ItemDye.field_150923_a[MathHelper.func_76125_a(i - meta, 0, i)];
      } else {
         return s;
      }
   }

   public String func_77653_i(ItemStack stack) {
      if (stack.func_77942_o()) {
         if (stack.func_77978_p().func_150297_b("Username", 10)) {
            return StatCollector.func_74837_a(
               super.func_77658_a() + ".player.name", new Object[]{NBTUtil.func_152459_a(stack.func_77978_p().func_74775_l("Username")).getName()}
            );
         }

         if (stack.func_77978_p().func_150297_b("Username", 8)) {
            return StatCollector.func_74837_a(super.func_77658_a() + ".player.name", new Object[]{stack.func_77978_p().func_74779_i("Username")});
         }
      }

      return super.func_77653_i(stack);
   }

   public int func_77647_b(int metadata) {
      return metadata;
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return super.func_77658_a();
   }

   public void func_94581_a(IIconRegister iconRegister) {
   }
}
