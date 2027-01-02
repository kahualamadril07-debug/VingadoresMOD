package com.fiskmods.heroes.common.book;

import com.fiskmods.heroes.common.book.json.BookContainer;
import com.fiskmods.heroes.common.book.json.JsonBook;
import com.fiskmods.heroes.common.book.json.JsonChapter;
import com.fiskmods.heroes.util.connection.WebHelper;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Port fiel de Book (1.7.10): livro parseado (paginas/capitulos) — logica integral.
 *  NOTA (1.21.1): FontRenderer->Font; idioma do cliente via options.languageCode (getSelected do LanguageManager retorna Language no moderno); toggle de unicode omitido (sem flag equivalente);
 *  recursos via getResourceManager().getResource; backgrounds por URL nao sao baixados
 *  (TextureHelper.getDownloadImage nao portado); parseItem sem metadata (id@meta ignorado);
 *  getBackground usa o RL padrao do GuiSuperheroesBook (mesmo valor, sem referenciar a
 *  classe cliente a partir do common). */
public class Book {
   private final Font fontRendererObj;
   public final IBookParser bookParser;
   public final List<Page> pages = new ArrayList<>();
   public final List<Chapter> chapters = new ArrayList<>();
   private ResourceLocation background;

   public Book(BookContainer container, IBookParser parser) {
      String parsing = "Unknown origin";
      this.bookParser = parser;

      try {
         this.fontRendererObj = Minecraft.getInstance().font;
         if (container != null) {
            try {
               this.parse(container.book, container.chapters);
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      } catch (Book.BookParseException e) {
         throw e;
      } catch (JsonParseException e) {
         throw new Book.BookParseException(e, parsing);
      }
   }

   public Book(String modid, String name, IBookParser parser) {
      Gson gson = BookContainer.GSON_FACTORY.create();
      String parsing = "Unknown origin";
      this.bookParser = parser;

      try {
         String filePath = String.format("%s:books/%s/%s.json", modid, "%s", name);
         String lang = Minecraft.getInstance().options.languageCode;
         JsonBook jsonBook = null;
         var manager = Minecraft.getInstance().getResourceManager();

         for (int i = 0; i < 2; i++) {
            try {
               parsing = String.format(filePath, lang);
               jsonBook = (JsonBook) gson.fromJson(
                  new InputStreamReader(
                     openResource(manager, parsing)
                  ),
                  JsonBook.class
               );
            } catch (JsonParseException | IOException e) {
               if (i > 0) {
                  e.printStackTrace();
               }
            }

            if (jsonBook != null) {
               break;
            }

            lang = "en_US";
         }

         this.fontRendererObj = Minecraft.getInstance().font;

         try {
            List<JsonChapter> list = new ArrayList<>();

            for (String path : jsonBook.chapters) {
               parsing = String.format("%s:books/%s/%s", modid, lang, path);
               list.add(
                  (JsonChapter) gson.fromJson(
                     new InputStreamReader(
                        openResource(manager, parsing)
                     ),
                     JsonChapter.class
                  )
               );
            }

            parsing = String.format(filePath, lang);
            this.parse(jsonBook, list);
         } catch (Exception e) {
            e.printStackTrace();
         }
      } catch (Book.BookParseException e) {
         throw e;
      } catch (JsonParseException e) {
         throw new Book.BookParseException(e, parsing);
      }
   }

   public Book(BookContainer container) {
      this(container, new IBookParser.Impl());
   }

   public Book(String modid, String name) {
      this(modid, name, new IBookParser.Impl());
   }

   protected void parse(JsonBook jsonBook, List<JsonChapter> jsonChapters) {
      if (jsonBook != null) {
         // NOTA (1.21.1): toggle de unicode do FontRenderer 1.7 sem equivalente (Font moderno)
         try {
            if (this.background == null) {
               String path = jsonBook.background;
               this.background = ResourceLocation.tryParse(path);
               if (WebHelper.isURL(path)) {
                  // NOTA (1.21.1): download de textura por URL (TextureHelper.getDownloadImage) nao portado
               }
            }

            this.bookParser.parse(jsonBook, jsonChapters, this, this.fontRendererObj);
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }


   private static InputStream openResource(ResourceManager manager, String parsing) throws IOException {
      var resource = manager.getResource(ResourceLocation.parse(parsing));
      if (resource.isEmpty()) {
         throw new IOException("Missing: " + parsing);
      }

      return resource.get().open();
   }

   public static ItemStack parseItem(String id) {
      if (id != null) {
         if (id.contains("@")) {
            // NOTA (1.21.1): metadata 1.7 (incl. wildcard 32767) sem equivalente — sufixo ignorado
            id = id.substring(0, id.lastIndexOf("@"));
         }

         ResourceLocation location = ResourceLocation.tryParse(id);
         Item item = location != null ? BuiltInRegistries.ITEM.get(location) : null;
         if (item != null) {
            return new ItemStack(item);
         }
      }

      return null;
   }

   public Book addPage(Page page) {
      page.addTo(this);
      return this;
   }

   public Book addAll(Page[] pages) {
      for (Page page : pages) {
         this.addPage(page);
      }

      return this;
   }

   public Book addAll(List<Page> pages) {
      for (Page page : pages) {
         this.addPage(page);
      }

      return this;
   }

   public Book addPageAfter(Page page, Page page1) {
      int i = this.pages.indexOf(page1) + 1;
      this.pages.add(i, page);

      for (int j = 0; j < this.pages.size(); j++) {
         this.pages.get(j).pageNumber = j + 1;
      }

      return this;
   }

   public Book addChapterSummary(Chapter chapter) {
      List<Page> list = new ArrayList<>(chapter.getPages());
      Collections.sort(list);
      Page page = chapter;
      int cap = 13;

      for (int i = 0; i <= list.size() / cap; i++) {
         int j = i * cap;
         List<Page> subList = list.subList(j, j + cap > list.size() ? list.size() : j + cap);
         Page newPage = new Page();

         for (Page summedPage : subList) {
            newPage.text = newPage.text + String.format("* <link=%s?c=BLACK>%s</link>\n", summedPage.pageId, summedPage.getSummaryTitle());
            if (page != newPage) {
               this.addPageAfter(newPage, page);
               page = newPage;
            }
         }
      }

      if (page.pageNumber % 2 == 0
         && this.pages.size() >= page.pageNumber
         && (this.pages.get(page.pageNumber).text == null || this.pages.get(page.pageNumber).text.isEmpty())) {
         this.pages.remove(page.pageNumber);

         for (int i = 0; i < this.pages.size(); i++) {
            this.pages.get(i).pageNumber = i + 1;
         }
      }

      return this;
   }

   public int getTotalPages() {
      return this.pages.size() + 1;
   }

   public int getTotalPagePairs() {
      return this.getTotalPages() / 2;
   }

   public Page getPageFromId(String id) {
      for (Page page : this.pages) {
         if (id.equals(page.pageId)) {
            return page;
         }
      }

      return null;
   }

   public Page getPageAt(int pageNum) {
      for (Page page : this.pages) {
         if (page.pageNumber == pageNum) {
            return page;
         }
      }

      return null;
   }

   public ResourceLocation getBackground() {
      // fiel: padrao do GuiSuperheroesBook.BOOK_TEXTURES (valor identico; sem ref a classe cliente)
      return this.background == null
         ? ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/gui/metahuman_log.png")
         : this.background;
   }

   public int getPageWidth() {
      return this.bookParser.getPageWidth();
   }

   public static void registerPageParser(IPageParser parser) {
      IBookParser.Impl.PARSERS.add(parser);
   }

   public static class BookParseException extends JsonParseException {
      public final String fileName;

      public BookParseException(JsonParseException cause, String parsingFile) {
         super(cause.getMessage(), cause);
         this.fileName = parsingFile;
      }
   }
}
