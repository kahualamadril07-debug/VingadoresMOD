package com.fiskmods.bookapi.client.gui;

import com.fiskmods.bookapi.Page;
import com.fiskmods.bookapi.PageAggregator;
import com.fiskmods.bookapi.component.IPageComponent;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Rectangle;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiSHBook extends GuiScreen {
   public static final ResourceLocation BOOK_TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/metahuman_log.png");
   public static final float CHAPTER_TEXT_SCALE = 1.5F;
   public static final int BOOK_WIDTH = 278;
   public static final int BOOK_HEIGHT = 180;
   private List<Page> pages = new ArrayList<>();

   public GuiSHBook() {
      try {
         PageAggregator.aggregate(new FileInputStream(new File("C:\\Users\\fiskr\\IdeaProjects\\FiskHeroes\\projects\\Book API\\test.xml")), this.pages);
      } catch (FileNotFoundException e) {
         e.printStackTrace();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      Rectangle bounds = new Rectangle((this.width - 278) / 2, (this.height - 180) / 2, 139, 180);
      GL11.glDisable(3553);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
      this.drawTexturedModalRect(bounds.x, bounds.y, 0, 0, bounds.width, bounds.height);
      GL11.glEnable(3553);
      boolean unicode = this.fontRendererObj.getUnicodeFlag();
      this.fontRendererObj.setUnicodeFlag(true);
      if (!this.pages.isEmpty()) {
         List<Rectangle> takenSpace = new ArrayList<>();
         Page page = this.pages.get(0);

         for (IPageComponent c : page.getComponents()) {
            List<Runnable> renderList = new ArrayList<>();
            Rectangle rect = c.draw(this, this.fontRendererObj, bounds, renderList);
            if (rect != null) {
               Rectangle r;
               while ((r = takenSpace.stream().filter(t -> t.intersects(rect)).findFirst().orElse(null)) != null) {
                  rect.y = r.y + r.height;
               }

               GL11.glDisable(3553);
               GL11.glColor4f(1.0F, 0.0F, 0.0F, 1.0F);
               this.drawTexturedModalRect(rect.x, rect.y, 0, 0, rect.width, rect.height);
               GL11.glEnable(3553);
               GL11.glPushMatrix();
               GL11.glTranslatef(0.0F, rect.y - bounds.y, 0.0F);
               renderList.forEach(Runnable::run);
               GL11.glPopMatrix();
               takenSpace.add(rect);
               takenSpace.sort(Comparator.comparing(t -> t.y));
            } else {
               renderList.forEach(Runnable::run);
            }
         }
      }

      this.fontRendererObj.setUnicodeFlag(unicode);
   }

   public void drawTexturedModalRect(int x, int y, int u, int v, int width, int height, int texWidth, int texHeight) {
      float f = 1.0F / texWidth;
      float f1 = 1.0F / texHeight;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x, y + height, this.zLevel, u * f, (v + height) * f1);
      tessellator.addVertexWithUV(x + width, y + height, this.zLevel, (u + width) * f, (v + height) * f1);
      tessellator.addVertexWithUV(x + width, y, this.zLevel, (u + width) * f, v * f1);
      tessellator.addVertexWithUV(x, y, this.zLevel, u * f, v * f1);
      tessellator.draw();
   }
}
