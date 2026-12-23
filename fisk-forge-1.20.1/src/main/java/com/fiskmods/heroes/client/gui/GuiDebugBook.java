package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.book.Book;
import com.fiskmods.heroes.common.book.Page;
import com.fiskmods.heroes.common.book.json.BookContainer;
import com.google.gson.JsonParseException;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;

public class GuiDebugBook extends GuiSuperheroesBook {
   private final File bookFile;
   private Map<File, Long> lastEdited = new HashMap<>();

   public GuiDebugBook(Player player, ItemStack stack) {
      super(player, stack, new Book(null).addPage(new Page("\\n\\n\\n\\n\\n       #c#lInvalid book")));
      String path = "";
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Path", 8)) {
         path = stack.getTagCompound().getString("Path");
      }

      this.bookFile = new File(path);
   }

   public void updateScreen() {
      if (this.validFile(this.bookFile)) {
         boolean flag = this.lastEdited.isEmpty();

         for (Entry<File, Long> e : this.lastEdited.entrySet()) {
            File file = e.getKey();
            long l = e.getValue();
            e.setValue(file.lastModified());
            if (l != file.lastModified() && this.validFile(file)) {
               flag = true;
               break;
            }
         }

         if (flag) {
            this.lastEdited.clear();
            this.lastEdited.put(this.bookFile, this.bookFile.lastModified());

            try {
               BookContainer container = BookContainer.create(this.bookFile);
               if (container != null) {
                  for (File chapterFile : container.book.getChapters(this.bookFile)) {
                     this.lastEdited.put(chapterFile, chapterFile.lastModified());
                  }
               }

               this.book = new Book(container);
            } catch (Book.BookParseException e) {
               this.book = new Book(null);
               String s = e.getMessage();
               if (s.contains(": ")) {
                  boolean unicode = this.fontRendererObj.getUnicodeFlag();
                  this.fontRendererObj.setUnicodeFlag(true);
                  String s1 = s.substring(0, s.indexOf(": "));
                  String s2 = "";

                  for (int i = this.fontRendererObj.getStringWidth(EnumChatFormatting.BOLD + s1);
                     (119 - i + this.fontRendererObj.getStringWidth(s2)) / 2 < 0;
                     s2 = s2 + " "
                  ) {
                     if (s2.isEmpty()) {
                        s2 = s2 + EnumChatFormatting.BOLD;
                     }
                  }

                  this.fontRendererObj.setUnicodeFlag(unicode);
                  this.book.addPage(new Page("in " + e.fileName + ":\n\n" + s.substring(s.indexOf(": ") + 2), s2 + s1));
               }
            } catch (JsonParseException e) {
               e.printStackTrace();
            }

            this.currPage = Mth.clamp_int(this.currPage, 0, this.book.getTotalPagePairs());
            this.updateButtons();
         }
      }
   }

   public boolean validFile(File file) {
      return file != null && file.exists() && file.isFile();
   }
}
