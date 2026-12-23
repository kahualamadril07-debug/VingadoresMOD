package com.fiskmods.heroes.common.book;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public interface IPageParser {
   boolean parseGenerated(String var1, List<Page> var2);

   class Impl implements IPageParser {
      public Impl() {
      }

      @Override
      public boolean parseGenerated(String id, List<Page> queue) {
         if (id.startsWith("itemlist")) {
            id = id.substring("itemlist".length());
            List<ItemStack> stacks = new ArrayList<>();
            Iterable<Item> iter = Item.field_150901_e;
            int index = 0;
            if (id.startsWith("[") && id.endsWith("]")) {
               String s = id.substring(1, id.length() - 1);
               iter = Iterables.filter(iter, t -> SHPredicates.forInput(Item.class, s).test(t));
            }

            for (Item item : iter) {
               if (item instanceof IItemListEntry) {
                  ((IItemListEntry)item).getListItems(item, item.func_77640_w(), stacks);
               } else {
                  item.func_150895_a(item, item.func_77640_w(), stacks);
               }
            }

            for (ItemStack stack : stacks) {
               if (index % 42 == 0) {
                  queue.add(new PageItemList(stacks, index));
               }

               index++;
            }

            return true;
         } else {
            return false;
         }
      }
   }
}
