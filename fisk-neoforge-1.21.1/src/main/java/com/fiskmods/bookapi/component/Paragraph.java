// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component;

import com.fiskmods.bookapi.IXMLReadable;
import com.fiskmods.bookapi.PageAggregator;
import com.fiskmods.bookapi.TextAlignment;
import com.fiskmods.bookapi.client.gui.AlignedPosition;
import com.fiskmods.bookapi.client.gui.GuiSHBook;
import com.fiskmods.bookapi.component.text.IText;
import com.fiskmods.bookapi.component.text.TextFormatted;
import com.fiskmods.bookapi.component.text.TextLink;
import com.fiskmods.bookapi.component.text.TextString;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.gui.Font;
import org.xml.sax.Attributes;

/**
 * Port fiel de Paragraph (1.7.10): FontRenderer vira Font; o GuiGraphics
 * corrente (setado pelo GuiSHBook em render()) e repassado ao AlignedPosition.
 */
public class Paragraph extends AlignedPageComponent implements IXMLReadable {
   public final int maxWidth;
   protected List<IText> components = new ArrayList<>();
   private TextFormatted currFormat;
   private TextLink currLink;

   public Paragraph(Attributes attributes) {
      super(attributes);
      this.maxWidth = this.parseInt(attributes.getValue("max-width"), -1);
   }

   public String getText() {
      return this.components.stream().map(IText::getContent).collect(Collectors.joining());
   }

   public int getMaxWidth(int pageWidth) {
      return this.maxWidth > 0 && this.maxWidth < pageWidth ? this.maxWidth : pageWidth;
   }

   @Override
   public Rectangle draw(GuiSHBook gui, Font fontRenderer, Rectangle bounds, List<Runnable> renderList) {
      AlignedPosition pos = new AlignedPosition(this.align, bounds.x, bounds.y);
      pos.setGraphics(gui.getBookGraphics());
      int w = this.getMaxWidth(bounds.width);
      this.components.forEach(t -> t.draw(gui, fontRenderer, bounds.width, w, pos, renderList));
      pos.drawLine(bounds.width, renderList);
      pos.newLine();
      if (this.align == TextAlignment.CENTER) {
         return new Rectangle(bounds.x + (bounds.width - w) / 2, bounds.y, w, pos.offsetY());
      } else {
         return this.align == TextAlignment.RIGHT
            ? new Rectangle(bounds.x + bounds.width - w, bounds.y, w, pos.offsetY())
            : new Rectangle(bounds.x, bounds.y, w, pos.offsetY());
      }
   }

   @Override
   public void startElement(String qName, Attributes attributes) {
      this.endElement();
      if (qName.equals("f")) {
         this.currFormat = new TextFormatted(attributes);
         PageAggregator.DATA.push();
      } else if (qName.equals("ref")) {
         this.currLink = new TextLink(attributes);
         PageAggregator.DATA.push();
      }
   }

   @Override
   public void endElement(String qName) {
      if (qName.equals("f") && this.currFormat != null) {
         if (!PageAggregator.DATA.isEmpty()) {
            this.currFormat.content = PageAggregator.DATA.get();
            this.components.add(this.currFormat);
         }

         this.currFormat = null;
         PageAggregator.DATA.pop();
      } else if (qName.equals("ref") && this.currLink != null) {
         if (!PageAggregator.DATA.isEmpty()) {
            this.currLink.content = PageAggregator.DATA.get();
            this.components.add(this.currLink);
         }

         this.currLink = null;
         PageAggregator.DATA.pop();
      }
   }

   @Override
   public void endElement() {
      PageAggregator.DATA.dump(s -> {
         char c;
         if (this.components.isEmpty()) {
            while (!s.isEmpty() && ((c = s.charAt(0)) == ' ' || c == '\n' || c == '\t')) {
               s = s.substring(1);
            }
         }

         s = s.replaceAll("( |\t)*\n( |\t)*", "\n").replaceAll("\n$", "");
         this.components.add(new TextString(s));
      });
   }

   @Override
   public String toString() {
      return this.getText();
   }
}
