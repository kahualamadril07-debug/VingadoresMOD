package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.Book;
import com.fiskmods.heroes.common.book.BookHandler;
import com.fiskmods.heroes.common.book.json.BookContainer;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ItemMetahumanLog extends Item implements MessageItemTrigger.IItemDataCallback {
   public static final Map<ResourceLocation, Book> CACHE = new HashMap<>();

   public ItemMetahumanLog() {
      this.func_77625_d(1);
   }

   @Override
   public void receive(EntityPlayer sender, ItemStack stack, ByteBuf buf) {
      stack.func_77982_d(ByteBufUtils.readTag(buf));
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      player.openGui("fiskheroes", 4, world, 0, 0, 0);
      return stack;
   }

   public static Book getBook(ItemStack stack) {
      if (stack.func_77942_o() && stack.func_77978_p().func_150297_b("Book", 8)) {
         String key = stack.func_77978_p().func_74779_i("Book");

         for (Entry<String, BookContainer> e : BookHandler.INSTANCE.books.entrySet()) {
            if (e.getKey().equals(key)) {
               return get(e.getKey(), e.getValue());
            }
         }
      }

      return get("fiskheroes", "metahuman_log");
   }

   public static Book get(String modid, String path) {
      ResourceLocation location = new ResourceLocation(modid, path);
      if (CACHE.containsKey(location)) {
         return CACHE.get(location);
      }

      Book book = new Book(modid, path);
      CACHE.put(location, book);
      return book;
   }

   public static Book get(String path, BookContainer container) {
      ResourceLocation location = new ResourceLocation(path);
      if (CACHE.containsKey(location)) {
         return CACHE.get(location);
      }

      Book book = new Book(container);
      CACHE.put(location, book);
      return book;
   }

   public static void clearCache(String domain) {
      CACHE.entrySet().removeIf(e -> domain.equals(e.getKey().func_110624_b()));
   }
}
