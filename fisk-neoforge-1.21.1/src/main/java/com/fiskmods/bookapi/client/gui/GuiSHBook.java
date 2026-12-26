// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.client.gui;

import com.fiskmods.bookapi.Page;
import com.fiskmods.bookapi.PageAggregator;
import com.fiskmods.bookapi.component.IPageComponent;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Rectangle;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de GuiSHBook (1.7.10): GuiScreen vira Screen do 1.21.1; os
 * registros GL (disable texture, cor, translate) viram fill/pose do
 * GuiGraphics; o toggle de unicode do FontRenderer e omitido (o Font 1.21.1
 * trata unicode sempre). O render() nao chama super (o original desenhava
 * as paginas diretamente, sem fundo).
 *
 * <p>NOTA: o caminho fixo do XML de teste no construtor e fiel ao original
 * (artefato de desenvolvimento do autor; sem o arquivo, o livro abre vazio).
 * drawTexturedModalRect usa RenderType.guiTextured com bind explicito —
 * no original dependia do bind do chamador.</p>
 */
public class GuiSHBook extends Screen {
   public static final ResourceLocation BOOK_TEXTURES = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/gui/metahuman_log.png");
   public static final float CHAPTER_TEXT_SCALE = 1.5F;
   public static final int BOOK_WIDTH = 278;
   public static final int BOOK_HEIGHT = 180;
   private List<Page> pages = new ArrayList<>();
   private GuiGraphics bookGraphics;

   public GuiSHBook() {
      super(Component.empty());
      try {
         PageAggregator.aggregate(new FileInputStream(new File("C:\\Users\\fiskr\\IdeaProjects\\FiskHeroes\\projects\\Book API\\test.xml")), this.pages);
      } catch (FileNotFoundException e) {
         e.printStackTrace();
      }
   }

   public GuiGraphics getBookGraphics() {
      return this.bookGraphics;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.bookGraphics = graphics;
      Rectangle bounds = new Rectangle((this.width - 278) / 2, (this.height - 180) / 2, 139, 180);
      graphics.fill(bounds.x, bounds.y, bounds.x + bounds.width, bounds.y + bounds.height, 0xFF000000);
      if (!this.pages.isEmpty()) {
         List<Rectangle> takenSpace = new ArrayList<>();
         Page page = this.pages.get(0);

         for (IPageComponent c : page.getComponents()) {
            List<Runnable> renderList = new ArrayList<>();
            Rectangle rect = c.draw(this, this.font, bounds, renderList);
            if (rect != null) {
               Rectangle r;
               while ((r = takenSpace.stream().filter(t -> t.intersects(rect)).findFirst().orElse(null)) != null) {
                  rect.y = r.y + r.height;
               }

               graphics.fill(rect.x, rect.y, rect.x + rect.width, rect.y + rect.height, 0xFFFF0000);
               graphics.pose().pushPose();
               graphics.pose().translate(0.0F, rect.y - bounds.y, 0.0F);
               renderList.forEach(Runnable::run);
               graphics.pose().popPose();
               takenSpace.add(rect);
               takenSpace.sort(Comparator.comparing(t -> t.y));
            } else {
               renderList.forEach(Runnable::run);
            }
         }
      }
   }

   public void drawTexturedModalRect(int x, int y, int u, int v, int width, int height, int texWidth, int texHeight) {
      float f = 1.0F / texWidth;
      float f1 = 1.0F / texHeight;
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderTexture(0, BOOK_TEXTURES);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      buffer.addVertex(x, y + height, 0.0F).setUv(u * f, (v + height) * f1);
      buffer.addVertex(x + width, y + height, 0.0F).setUv((u + width) * f, (v + height) * f1);
      buffer.addVertex(x + width, y, 0.0F).setUv((u + width) * f, v * f1);
      buffer.addVertex(x, y, 0.0F).setUv(u * f, v * f1);
      BufferUploader.drawWithShader(buffer.build());
   }
}
