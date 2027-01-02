package com.fiskmods.heroes.common.book;

import net.minecraft.ChatFormatting;

/** Port fiel de ClickablePageLink (1.7.10): link clicavel entre paginas do livro.
 *  NOTA (1.21.1): GuiSuperheroesBook ainda nao portada (lote GUI do livro) — o ctor recebe
 *  o Book diretamente (original recebia a tela) e execute() nao navega: currPage e
 *  updateButtons dependem da tela. A cor (link quebrado em DARK_RED) e fiel. */
public class ClickablePageLink extends Clickable {
   public final Book book;
   private final String transferId;

   public ClickablePageLink(Book book, String id) {
      this.book = book;
      this.transferId = id;
      this.setColor(book.getPageFromId(id) == null ? ChatFormatting.DARK_RED : ChatFormatting.BLUE);
   }

   @Override
   public void execute(int button) {
      Page page = this.book.getPageFromId(this.transferId);
      if (page != null) {
         // NOTA (1.21.1): navegacao (currPage = pageNumber / 2 - 1 + pageNumber % 2; updateButtons) adiado com a GuiSuperheroesBook
      }
   }
}
