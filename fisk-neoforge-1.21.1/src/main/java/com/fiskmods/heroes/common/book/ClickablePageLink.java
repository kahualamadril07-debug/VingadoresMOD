package com.fiskmods.heroes.common.book;

import com.fiskmods.heroes.client.gui.GuiSuperheroesBook;
import net.minecraft.ChatFormatting;

/** Port fiel de ClickablePageLink (1.7.10): link clicavel entre paginas do livro.
 *  NOTA (1.21.1): restaurada a assinatura original (tela do livro) — a adaptacao F8d
 *  que recebia o Book existia so porque a tela ainda nao tinha sido portada. */
public class ClickablePageLink extends Clickable {
   private final GuiSuperheroesBook parent;
   private final String transferId;

   public ClickablePageLink(GuiSuperheroesBook book, String id) {
      this.parent = book;
      this.transferId = id;
      this.setColor(book.book.getPageFromId(id) == null ? ChatFormatting.DARK_RED : ChatFormatting.BLUE);
   }

   @Override
   public void execute(int button) {
      Page page = this.parent.book.getPageFromId(this.transferId);
      if (page != null) {
         this.parent.currPage = page.pageNumber / 2 - 1 + page.pageNumber % 2;
         this.parent.updateButtons();
      }
   }
}
