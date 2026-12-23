package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.Book;
import com.fiskmods.heroes.common.book.BookHandler;
import com.fiskmods.heroes.common.book.json.BookContainer;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.level.Level;

public class ItemMetahumanLog extends Item implements MessageItemTrigger.IItemDataCallback {
   public static final Map<ResourceLocation, Book> CACHE = new HashMap<>();

   public ItemMetahumanLog() {
      this.setMaxStackSize(1);
   }

   @Override
   public void receive(Player sender, ItemStack stack, ByteBuf buf) {
      stack.setTagCompound(ByteBufUtils.readTag(buf));
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      player.openGui("fiskheroes", 4, world, 0, 0, 0);
      return stack;
   }

   public static Book getBook(ItemStack stack) {
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Book", 8)) {
         String key = stack.getTagCompound().getString("Book");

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
      CACHE.entrySet().removeIf(e -> domain.equals(e.getKey().getResourceDomain()));
   }
}
