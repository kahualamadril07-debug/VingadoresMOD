package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

public class GuiScrollPane<T extends GuiPane> extends Gui {
   protected final Minecraft mc = Minecraft.getMinecraft();
   private final int x;
   private final int y;
   private final int width;
   private final int height;
   public final T pane;
   protected float scrollFactor;
   protected float scrollDistance;
   protected float prevScrollDistance;
   protected float targetScrollDistance;
   protected float initialMouseClickY = -2.0F;
   protected int field_27261_r;

   public GuiScrollPane(T pane, int x, int y, int width, int height) {
      this.pane = pane;
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   public void update() {
      this.pane.update();
      this.prevScrollDistance = this.scrollDistance;
      this.scrollDistance = this.scrollDistance + (this.targetScrollDistance - this.scrollDistance) / 4.0F;
   }

   public int getContentHeight() {
      return Math.max(this.pane.getContentHeight() + this.field_27261_r + 4, this.height - 4);
   }

   private void applyScrollLimits() {
      int i = this.getContentHeight() - (this.height - 4);
      if (i < 0) {
         i /= 2;
      }

      this.scrollDistance = Mth.clamp_float(this.scrollDistance, 0.0F, i);
      this.prevScrollDistance = Mth.clamp_float(this.prevScrollDistance, 0.0F, i);
      this.targetScrollDistance = Mth.clamp_float(this.targetScrollDistance, 0.0F, i);
   }

   public void resetScroll() {
      this.scrollDistance = this.prevScrollDistance = this.targetScrollDistance = 0.0F;
   }

   public void onMouseClicked(int mouseX, int mouseY, int button) {
      this.pane.onMouseClicked(mouseX, mouseY, button);
   }

   protected void drawBackground(int right, int bottom, float scroll) {
      if (this.mc.theWorld != null) {
         this.drawGradientBackground(right, bottom);
      } else {
         this.drawDirtBackground(right, bottom, scroll);
      }
   }

   protected void drawGradientBackground(int right, int bottom) {
      this.drawGradientRect(this.x, this.y, right, bottom, -1072689136, -804253680);
   }

   protected void drawDirtBackground(int right, int bottom, float scroll) {
      float f = 32.0F;
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorOpaque_I(3158064);
      tessellator.addVertexWithUV(this.x, bottom, 0.0, this.x / f, (bottom + scroll) / f);
      tessellator.addVertexWithUV(right, bottom, 0.0, right / f, (bottom + scroll) / f);
      tessellator.addVertexWithUV(right, this.y, 0.0, right / f, (this.y + scroll) / f);
      tessellator.addVertexWithUV(this.x, this.y, 0.0, this.x / f, (this.y + scroll) / f);
      tessellator.draw();
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      SHRenderHelper.startGlScissor(this.x, this.y, this.width, this.height);
      int right = this.x + this.width;
      int bottom = this.y + this.height;
      int scrollBarXStart = right - 6;
      int scrollBarXEnd = scrollBarXStart + 6;
      int boxRight = scrollBarXStart - 1;
      int contentHeight = this.getContentHeight();
      int slotHeight = 40;
      float scrollSpeed = 30.0F;
      if (contentHeight <= this.height) {
         boxRight = right - 1;
      }

      if (!Mouse.isButtonDown(0)) {
         this.initialMouseClickY = -1.0F;
         if (mouseX >= this.x && mouseX <= right && mouseY >= this.y && mouseY <= bottom) {
            int wheel = Mouse.getDWheel();
            if (wheel != 0) {
               byte var20;
               if (wheel > 0) {
                  var20 = -1;
               } else {
                  var20 = 1;
               }

               this.targetScrollDistance += var20 * slotHeight / 2;
            }
         }
      } else if (this.initialMouseClickY == -1.0F) {
         if (mouseY >= this.y && mouseY <= bottom) {
            if (mouseX >= scrollBarXStart && mouseX <= scrollBarXEnd) {
               this.scrollFactor = -1.0F;
               int i = this.getContentHeight() - (bottom - this.y - 4);
               if (i < 1) {
                  i = 1;
               }

               int j = (int)((float)((bottom - this.y) * (bottom - this.y)) / this.getContentHeight());
               if (j < 32) {
                  j = 32;
               }

               if (j > bottom - this.y - 8) {
                  j = bottom - this.y - 8;
               }

               this.scrollFactor = this.scrollFactor / ((float)(bottom - this.y - j) / i);
            } else {
               this.scrollFactor = 0.0F;
            }

            this.initialMouseClickY = mouseY;
         } else {
            this.initialMouseClickY = -2.0F;
         }
      } else if (this.initialMouseClickY >= 0.0F) {
         this.targetScrollDistance = this.targetScrollDistance - (mouseY - this.initialMouseClickY) * this.scrollFactor;
         this.initialMouseClickY = mouseY;
      }

      this.applyScrollLimits();
      Tessellator tessellator = Tessellator.instance;
      float scroll = SHRenderHelper.interpolate(this.scrollDistance, this.prevScrollDistance);
      this.drawBackground(right, bottom, scroll);
      int i = this.y + 4 - (int)this.scrollDistance;
      int boxTop = i + this.field_27261_r;
      int k = slotHeight - 4;
      float f = boxTop + (int)this.scrollDistance - scroll;
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, (int)this.scrollDistance - scroll, 0.0F);
      int boxLeft = this.x + (this.width - this.pane.width) / 2;
      if (mouseX >= this.x && mouseX < right && mouseY >= this.y && mouseY < bottom) {
         this.pane.drawScreen(boxLeft, boxTop, mouseX, mouseY, partialTicks);
      } else {
         this.pane.drawScreen(boxLeft, boxTop, Integer.MIN_VALUE, Integer.MIN_VALUE, partialTicks);
      }

      GL11.glPopMatrix();
      byte b = 4;
      GL11.glDisable(2929);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3008);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(0, 0);
      tessellator.addVertexWithUV(this.x, this.y + b, 0.0, 0.0, 1.0);
      tessellator.addVertexWithUV(right, this.y + b, 0.0, 1.0, 1.0);
      tessellator.setColorRGBA_I(0, 63);
      tessellator.addVertexWithUV(right, this.y, 0.0, 1.0, 0.0);
      tessellator.addVertexWithUV(this.x, this.y, 0.0, 0.0, 0.0);
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(0, 63);
      tessellator.addVertexWithUV(this.x, bottom, 0.0, 0.0, 1.0);
      tessellator.addVertexWithUV(right, bottom, 0.0, 1.0, 1.0);
      tessellator.setColorRGBA_I(0, 0);
      tessellator.addVertexWithUV(right, bottom - b, 0.0, 1.0, 0.0);
      tessellator.addVertexWithUV(this.x, bottom - b, 0.0, 0.0, 0.0);
      tessellator.draw();
      boxTop = contentHeight - (bottom - this.y - 4);
      if (boxTop > 0) {
         k = (bottom - this.y) * (bottom - this.y) / contentHeight;
         if (k < 32) {
            k = 32;
         }

         if (k > bottom - this.y - 8) {
            k = bottom - this.y - 8;
         }

         f = scroll * (bottom - this.y - k) / boxTop + this.y;
         if (f < this.y) {
            f = this.y;
         }

         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_I(0, 255);
         tessellator.addVertexWithUV(scrollBarXStart, bottom, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, bottom, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, this.y, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(scrollBarXStart, this.y, 0.0, 0.0, 0.0);
         tessellator.draw();
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_I(8421504, 255);
         tessellator.addVertexWithUV(scrollBarXStart, f + k, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, f + k, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, f, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(scrollBarXStart, f, 0.0, 0.0, 0.0);
         tessellator.draw();
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_I(12632256, 255);
         tessellator.addVertexWithUV(scrollBarXStart, f + k - 1.0F, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd - 1, f + k - 1.0F, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd - 1, f, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(scrollBarXStart, f, 0.0, 0.0, 0.0);
         tessellator.draw();
      }

      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      SHRenderHelper.endGlScissor();
   }
}
