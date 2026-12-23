package com.fiskmods.heroes.common.book;

import com.fiskmods.heroes.client.gui.GuiSuperheroesBook;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class ClickablePageLink extends Clickable {
   private GuiSuperheroesBook parent;
   private String transferId;

   public ClickablePageLink(GuiSuperheroesBook book, String id) {
      this.parent = book;
      this.transferId = id;
      this.setColor(book.book.getPageFromId(id) == null ? EnumChatFormatting.DARK_RED : EnumChatFormatting.BLUE);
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
