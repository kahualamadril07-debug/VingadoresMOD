package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Rectangle;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiButtonNextPage extends GuiButton {
   private final GuiSuperheroesBook parent;
   private final boolean backButton;

   public GuiButtonNextPage(int id, int x, int y, boolean flag, GuiSuperheroesBook gui) {
      super(id, x, y, 23, 13, "");
      this.backButton = flag;
      this.parent = gui;
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible) {
         boolean flag = new Rectangle(this.xPosition, this.yPosition, this.width, this.height).contains(mouseX, mouseY);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         mc.getTextureManager().bindTexture(this.parent.book.getBackground());
         this.drawTexturedModalRect(this.xPosition, this.yPosition, flag ? 23 : 0, this.backButton ? 180 : 193, 23, 13, 512, 256);
      }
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
