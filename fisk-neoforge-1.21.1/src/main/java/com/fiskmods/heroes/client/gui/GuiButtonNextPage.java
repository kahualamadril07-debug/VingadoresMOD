package com.fiskmods.heroes.client.gui;

import java.awt.Rectangle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de GuiButtonNextPage (1.7.10): botao de virar pagina do livro.
 *  NOTA (1.21.1): GuiButton vira AbstractWidget (renderWidget/mouseClicked proprios);
 *  a navegacao que o original despachava no actionPerformed da tela por id mora aqui
 *  (flag=true = proxima pagina, fiel ao ctor original). */
@OnlyIn(Dist.CLIENT)
public class GuiButtonNextPage extends AbstractWidget {
   private final GuiSuperheroesBook parent;
   private final boolean backButton;

   public GuiButtonNextPage(int x, int y, boolean flag, GuiSuperheroesBook gui) {
      super(x, y, 23, 13, Component.empty());
      this.backButton = flag;
      this.parent = gui;
   }

   @Override
   protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      if (this.visible) {
         boolean hover = new Rectangle(this.getX(), this.getY(), this.width, this.height).contains(mouseX, mouseY);
         guiGraphics.blit(this.parent.book.getBackground(), this.getX(), this.getY(), hover ? 23 : 0, this.backButton ? 180 : 193, 23, 13, 512, 256);
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && this.visible && this.active && this.isMouseOver(mouseX, mouseY)) {
         if (this.backButton) {
            if (this.parent.currPage < this.parent.book.getTotalPagePairs() - 1) {
               this.parent.currPage++;
            }
         } else if (this.parent.currPage > 0) {
            this.parent.currPage--;
         }

         this.parent.updateButtons();
         return true;
      }

      return false;
   }

   // NOTA (1.21.1): sistema de narracao inexistente no 1.7 — corpo vazio
   @Override
   protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
   }
}
