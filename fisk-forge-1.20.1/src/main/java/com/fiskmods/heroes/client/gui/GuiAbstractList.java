package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.GuiScrollingList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

public abstract class GuiAbstractList<T> extends GuiScrollingList {
   protected final Minecraft mc;
   protected final int right;
   protected int scrollUpActionId;
   protected int scrollDownActionId;
   protected float initialMouseClickY = -2.0F;
   protected float scrollFactor;
   protected float scrollDistance;
   protected float prevScrollDistance;
   protected float targetScrollDistance;
   protected int selectedIndex = -1;
   protected int hoveredIndex = -1;
   protected long lastClickTime = 0L;
   protected boolean field_25123_p = true;
   protected boolean field_27262_q;
   protected int field_27261_r;
   protected final List<T> entries;

   private GuiAbstractList(Minecraft minecraft, List<T> list, int listWidth, int height, int top, int bottom, int left, int slotHeight) {
      super(minecraft, listWidth, height, top, bottom, left, slotHeight);
      this.right = listWidth + left;
      this.entries = list;
      this.mc = minecraft;
   }

   public GuiAbstractList(List<T> list, int x, int y, int listWidth, int listHeight, int slotHeight) {
      this(Minecraft.getMinecraft(), list, listWidth, listHeight, y, y + listHeight, x, slotHeight);
   }

   public void func_27258_a(boolean p_27258_1_) {
      this.field_25123_p = p_27258_1_;
   }

   protected void func_27259_a(boolean p_27259_1_, int p_27259_2_) {
      this.field_27262_q = p_27259_1_;
      this.field_27261_r = p_27259_2_;
      if (!p_27259_1_) {
         this.field_27261_r = 0;
      }
   }

   protected int getSize() {
      return this.entries.size();
   }

   protected void drawBackground() {
   }

   protected int getContentHeight() {
      return this.getSize() * this.slotHeight + this.field_27261_r;
   }

   public int func_27256_c(int p_27256_1_, int p_27256_2_) {
      int var3 = this.left + 1;
      int var4 = this.left + this.listWidth - 7;
      int var5 = p_27256_2_ - this.top - this.field_27261_r + (int)this.scrollDistance - 4;
      int var6 = var5 / this.slotHeight;
      return p_27256_1_ >= var3 && p_27256_1_ <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getSize() ? var6 : -1;
   }

   public void registerScrollButtons(List list, int upId, int downId) {
      this.scrollUpActionId = upId;
      this.scrollDownActionId = downId;
   }

   private void applyScrollLimits() {
      int i = this.getContentHeight() - (this.bottom - this.top - 4);
      if (i < 0) {
         i /= 2;
      }

      this.scrollDistance = Math.min(Math.max(this.scrollDistance, 0.0F), i);
      this.prevScrollDistance = Math.min(Math.max(this.prevScrollDistance, 0.0F), i);
      this.targetScrollDistance = Math.min(Math.max(this.targetScrollDistance, 0.0F), i);
   }

   public void update() {
      this.prevScrollDistance = this.scrollDistance;
      this.scrollDistance = this.scrollDistance + (this.targetScrollDistance - this.scrollDistance) / 4.0F;
   }

   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == this.scrollUpActionId) {
            this.targetScrollDistance = this.targetScrollDistance - this.slotHeight * 2 / 3;
            this.initialMouseClickY = -2.0F;
            this.applyScrollLimits();
         } else if (button.id == this.scrollDownActionId) {
            this.targetScrollDistance = this.targetScrollDistance + this.slotHeight * 2 / 3;
            this.initialMouseClickY = -2.0F;
            this.applyScrollLimits();
         }
      }
   }

   protected void drawSlotBackground(float scroll) {
      if (this.mc.theWorld != null) {
         this.drawGradientBackground();
      } else {
         this.drawDirtBackground(scroll);
      }
   }

   protected void drawGradientBackground() {
      this.renderGradientBackground(this.left, this.top, this.right, this.bottom, -1072689136, -804253680);
   }

   protected void drawDirtBackground(float scroll) {
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var17 = 32.0F;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorOpaque_I(2105376);
      tessellator.addVertexWithUV(this.left, this.bottom, 0.0, this.left / var17, (this.bottom + scroll) / var17);
      tessellator.addVertexWithUV(this.right, this.bottom, 0.0, this.right / var17, (this.bottom + scroll) / var17);
      tessellator.addVertexWithUV(this.right, this.top, 0.0, this.right / var17, (this.top + scroll) / var17);
      tessellator.addVertexWithUV(this.left, this.top, 0.0, this.left / var17, (this.top + scroll) / var17);
      tessellator.draw();
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      SHRenderHelper.startGlScissor(this.left, this.top, this.listWidth, this.bottom - this.top);
      this.drawBackground();
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      int listLength = this.getSize();
      int scrollBarXStart = this.left + this.listWidth - 6;
      int scrollBarXEnd = scrollBarXStart + 6;
      int boxLeft = this.left;
      int boxRight = scrollBarXStart - 1;
      if (this.getContentHeight() <= this.listHeight) {
         boxRight = this.right - 1;
      }

      if (mouseY >= this.top && mouseY <= this.bottom) {
         int i = mouseY - this.top - this.field_27261_r + (int)this.scrollDistance - 4;
         int j = i / this.slotHeight;
         if (mouseX >= boxLeft && mouseX <= boxRight && j >= 0 && i >= 0 && j < listLength) {
            this.hoveredIndex = j;
         } else {
            this.hoveredIndex = -1;
         }
      } else {
         this.hoveredIndex = -1;
      }

      if (!Mouse.isButtonDown(0)) {
         this.initialMouseClickY = -1.0F;
         if (mouseX >= this.left && mouseX <= this.right && mouseY >= this.top && mouseY <= this.bottom) {
            int wheel = Mouse.getDWheel();
            if (wheel != 0) {
               byte var23;
               if (wheel > 0) {
                  var23 = -1;
               } else {
                  var23 = 1;
               }

               this.targetScrollDistance = this.targetScrollDistance + var23 * this.slotHeight / 2;
            }
         }
      } else if (this.initialMouseClickY == -1.0F) {
         if (mouseY >= this.top && mouseY <= this.bottom) {
            int relativeMY = mouseY - this.top - this.field_27261_r + (int)this.scrollDistance - 4;
            int index = relativeMY / this.slotHeight;
            if (mouseX >= boxLeft && mouseX <= boxRight && index >= 0 && relativeMY >= 0 && index < listLength) {
               boolean doubleClick = index == this.selectedIndex && System.currentTimeMillis() - this.lastClickTime < 250L;
               this.elementClicked(index, doubleClick);
               this.selectedIndex = index;
               this.lastClickTime = System.currentTimeMillis();
            }

            if (mouseX >= scrollBarXStart && mouseX <= scrollBarXEnd) {
               this.scrollFactor = -1.0F;
               int l = this.getContentHeight() - (this.bottom - this.top - 4);
               if (l < 1) {
                  l = 1;
               }

               int k = (int)((float)((this.bottom - this.top) * (this.bottom - this.top)) / this.getContentHeight());
               if (k < 32) {
                  k = 32;
               }

               if (k > this.bottom - this.top - 8) {
                  k = this.bottom - this.top - 8;
               }

               this.scrollFactor = this.scrollFactor / ((float)(this.bottom - this.top - k) / l);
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
      this.drawSlotBackground(scroll);
      int i = this.top + 4 - (int)this.scrollDistance;
      if (this.field_27262_q) {
         this.func_27260_a(boxRight, i, tessellator);
      }

      for (int j = 0; j < listLength; j++) {
         int l = i + j * this.slotHeight + this.field_27261_r;
         int k = this.slotHeight - 4;
         float f = l + (int)this.scrollDistance - scroll;
         if (f <= this.bottom && f + k >= this.top) {
            if (this.field_25123_p && this.isSelected(j)) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDisable(3553);
               tessellator.startDrawingQuads();
               tessellator.setColorOpaque_I(8421504);
               tessellator.addVertexWithUV(boxLeft, f + k + 2.0F, 0.0, 0.0, 1.0);
               tessellator.addVertexWithUV(boxRight, f + k + 2.0F, 0.0, 1.0, 1.0);
               tessellator.addVertexWithUV(boxRight, f - 2.0F, 0.0, 1.0, 0.0);
               tessellator.addVertexWithUV(boxLeft, f - 2.0F, 0.0, 0.0, 0.0);
               tessellator.setColorOpaque_I(0);
               tessellator.addVertexWithUV(boxLeft + 1, f + k + 1.0F, 0.0, 0.0, 1.0);
               tessellator.addVertexWithUV(boxRight - 1, f + k + 1.0F, 0.0, 1.0, 1.0);
               tessellator.addVertexWithUV(boxRight - 1, f - 1.0F, 0.0, 1.0, 0.0);
               tessellator.addVertexWithUV(boxLeft + 1, f - 1.0F, 0.0, 0.0, 0.0);
               tessellator.draw();
               GL11.glEnable(3553);
            }

            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, (int)this.scrollDistance - scroll, 0.0F);
            this.drawSlot(j, boxRight, l, k, tessellator);
            GL11.glPopMatrix();
         }
      }

      GL11.glDisable(2929);
      byte var20 = 4;
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3008);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(0, 0);
      tessellator.addVertexWithUV(this.left, this.top + var20, 0.0, 0.0, 1.0);
      tessellator.addVertexWithUV(this.right, this.top + var20, 0.0, 1.0, 1.0);
      tessellator.setColorRGBA_I(0, 255);
      tessellator.addVertexWithUV(this.right, this.top, 0.0, 1.0, 0.0);
      tessellator.addVertexWithUV(this.left, this.top, 0.0, 0.0, 0.0);
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(0, 255);
      tessellator.addVertexWithUV(this.left, this.bottom, 0.0, 0.0, 1.0);
      tessellator.addVertexWithUV(this.right, this.bottom, 0.0, 1.0, 1.0);
      tessellator.setColorRGBA_I(0, 0);
      tessellator.addVertexWithUV(this.right, this.bottom - var20, 0.0, 1.0, 0.0);
      tessellator.addVertexWithUV(this.left, this.bottom - var20, 0.0, 0.0, 0.0);
      tessellator.draw();
      int l = this.getContentHeight() - (this.bottom - this.top - 4);
      if (l > 0) {
         int k = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
         if (k < 32) {
            k = 32;
         }

         if (k > this.bottom - this.top - 8) {
            k = this.bottom - this.top - 8;
         }

         float f = scroll * (this.bottom - this.top - k) / l + this.top;
         if (f < this.top) {
            f = this.top;
         }

         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_I(0, 255);
         tessellator.addVertexWithUV(scrollBarXStart, this.bottom, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, this.bottom, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, this.top, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(scrollBarXStart, this.top, 0.0, 0.0, 0.0);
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

      this.func_27257_b(mouseX, mouseY);
      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      SHRenderHelper.endGlScissor();
   }
}
