package com.fiskmods.heroes.common.gameboii;

import com.fiskmods.gameboii.graphics.IDisplayScreen;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class MCDisplayScreen implements IDisplayScreen {
   protected final Minecraft mc = Minecraft.func_71410_x();
   protected DynamicTexture canvasTexture;
   protected ResourceLocation canvasLocation;

   public MCDisplayScreen() {
   }

   @Override
   public void init(BufferedImage canvas, int width, int height) {
      this.canvasTexture = new DynamicTexture(canvas);
      this.canvasLocation = this.mc.func_110434_K().func_110578_a("gameboii", this.canvasTexture);
   }

   @Override
   public void draw(BufferedImage canvas) {
      if (this.canvasLocation != null) {
         Tessellator tessellator = Tessellator.field_78398_a;
         float h = (float)canvas.getHeight() / canvas.getWidth();
         if (this.canvasTexture != null) {
            canvas.getRGB(0, 0, canvas.getWidth(), canvas.getHeight(), this.canvasTexture.func_110565_c(), 0, canvas.getWidth());
            this.canvasTexture.func_110564_a();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.func_110434_K().func_110577_a(this.canvasLocation);
         tessellator.func_78382_b();
         tessellator.func_78374_a(0.0, h, 0.0, 0.0, 1.0);
         tessellator.func_78374_a(1.0, h, 0.0, 1.0, 1.0);
         tessellator.func_78374_a(1.0, 0.0, 0.0, 1.0, 0.0);
         tessellator.func_78374_a(0.0, 0.0, 0.0, 0.0, 0.0);
         tessellator.func_78381_a();
      }
   }

   @Override
   public void clear() {
      this.canvasTexture = null;
      this.canvasLocation = null;
   }
}
