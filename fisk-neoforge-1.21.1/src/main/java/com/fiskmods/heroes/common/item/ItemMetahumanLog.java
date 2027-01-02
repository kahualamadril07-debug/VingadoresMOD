package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.client.gui.GuiSuperheroesBook;
import com.fiskmods.heroes.common.book.Book;
import com.fiskmods.heroes.common.book.BookHandler;
import com.fiskmods.heroes.common.book.json.BookContainer;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de ItemMetahumanLog (1.7.10): livro de super-herois — cache de livros,
 *  callback de rede (NBT da pagina/marcadores) e abertura da tela.
 *  NOTA (1.21.1): openGui vira setScreen direto no cliente (@OnlyIn, molde
 *  MessageGameboii); NBT do item via DataComponents.CUSTOM_DATA; o tag trafega
 *  comprimido (NbtIo, molde RuleSet) no lugar do ByteBufUtils.writeTag original. */
public class ItemMetahumanLog extends Item implements MessageItemTrigger.IItemDataCallback {
   public static final Map<ResourceLocation, Book> CACHE = new HashMap<>();

   public ItemMetahumanLog() {
      super(new Item.Properties().stacksTo(1));
   }

   @Override
   public void receive(Player sender, ItemStack stack, ByteBuf buf) {
      try {
         CompoundTag tag = (CompoundTag)NbtIo.readCompressed(new ByteBufInputStream(buf), NbtAccounter.unlimitedHeap());
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (level.isClientSide()) {
         this.openBook(player, stack);
      }

      return InteractionResultHolder.success(stack);
   }

   @OnlyIn(Dist.CLIENT)
   private void openBook(Player player, ItemStack stack) {
      net.minecraft.client.Minecraft.getInstance().setScreen(new GuiSuperheroesBook(player, stack, getBook(stack)));
   }

   public static Book getBook(ItemStack stack) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      if (tag.contains("Book", Tag.TAG_STRING)) {
         String key = tag.getString("Book");

         for (Entry<String, BookContainer> e : BookHandler.INSTANCE.books.entrySet()) {
            if (e.getKey().equals(key)) {
               return get(e.getKey(), e.getValue());
            }
         }
      }

      return get("fiskheroes", "metahuman_log");
   }

   public static Book get(String modid, String path) {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath(modid, path);
      if (CACHE.containsKey(location)) {
         return CACHE.get(location);
      }

      Book book = new Book(modid, path);
      CACHE.put(location, book);
      return book;
   }

   public static Book get(String path, BookContainer container) {
      ResourceLocation location = ResourceLocation.parse(path);
      if (CACHE.containsKey(location)) {
         return CACHE.get(location);
      }

      Book book = new Book(container);
      CACHE.put(location, book);
      return book;
   }

   public static void clearCache(String domain) {
      CACHE.entrySet().removeIf(e -> domain.equals(e.getKey().getNamespace()));
   }
}
