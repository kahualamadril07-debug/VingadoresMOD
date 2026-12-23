package com.fiskmods.heroes.common.gameboii;

import com.fiskmods.gameboii.graphics.IDisplayScreen;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class MCDisplayScreen implements IDisplayScreen {
   protected final Minecraft mc = Minecraft.getMinecraft();
   protected DynamicTexture canvasTexture;
   protected ResourceLocation canvasLocation;

   public MCDisplayScreen() {
   }

   @Override
   public void init(BufferedImage canvas, int width, int height) {
      this.canvasTexture = new DynamicTexture(canvas);
      this.canvasLocation = this.mc.getTextureManager().getDynamicTextureLocation("gameboii", this.canvasTexture);
   }

   @Override
   public void draw(BufferedImage canvas) {
      if (this.canvasLocation != null) {
         Tessellator tessellator = Tessellator.instance;
         float h = (float)canvas.getHeight() / canvas.getWidth();
         if (this.canvasTexture != null) {
            canvas.getRGB(0, 0, canvas.getWidth(), canvas.getHeight(), this.canvasTexture.getTextureData(), 0, canvas.getWidth());
            this.canvasTexture.updateDynamicTexture();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(this.canvasLocation);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(0.0, h, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(1.0, h, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(1.0, 0.0, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.0, 0.0);
         tessellator.draw();
      }
   }

   @Override
   public void clear() {
      this.canvasTexture = null;
      this.canvasLocation = null;
   }
}
