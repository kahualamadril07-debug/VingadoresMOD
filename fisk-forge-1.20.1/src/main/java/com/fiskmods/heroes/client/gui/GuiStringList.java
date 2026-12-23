package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.GuiScrollingList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

public class GuiStringList<T> extends GuiScrollingList {
   protected final Minecraft mc;
   protected final int right;
   protected int scrollUpActionId;
   protected int scrollDownActionId;
   protected float initialMouseClickY = -2.0F;
   protected float scrollFactor;
   protected float scrollDistance;
   protected int selectedIndex = -1;
   protected long lastClickTime = 0L;
   protected boolean field_25123_p = true;
   protected boolean field_27262_q;
   protected int field_27261_r;
   protected final GuiStringList.IGuiStringList listener;
   protected final List<T> entries;
   public int hoveredIndex = -1;
   protected Function<T, String> stringFormat = Object::toString;
   protected Function<T, Integer> stringColor = t -> -1;

   private GuiStringList(Minecraft minecraft, GuiStringList.IGuiStringList parent, List<T> list, int listWidth, int height, int top, int bottom, int left) {
      super(minecraft, listWidth, height, top, bottom, left, 11);
      this.right = listWidth + left;
      this.entries = list;
      this.listener = parent;
      this.mc = minecraft;
   }

   public GuiStringList(GuiStringList.IGuiStringList parent, List<T> list, int x, int y, int listWidth, int listHeight) {
      this(Minecraft.getMinecraft(), parent, list, listWidth, listHeight, y, y + listHeight, x);
   }

   public GuiStringList setFormat(Function<T, String> text, Function<T, Integer> color) {
      this.stringFormat = text;
      this.stringColor = color;
      return this;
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

   protected void elementClicked(int index, boolean doubleClick) {
      this.listener.elementClicked(index, doubleClick);
   }

   protected boolean isSelected(int index) {
      return this.listener.isSelected(index);
   }

   protected void drawBackground() {
   }

   protected int getContentHeight() {
      return this.getSize() * 11;
   }

   protected void drawSlot(int listIndex, int var2, int y, int var4, Tessellator tessellator) {
      T entry = this.entries.get(listIndex);
      if (entry != null) {
         boolean unicode = this.mc.fontRendererObj.getUnicodeFlag();
         this.mc.fontRendererObj.setUnicodeFlag(true);
         String s = this.stringFormat.apply(entry);
         String s1 = this.mc.fontRendererObj.trimStringToWidth(s, this.listWidth - 10 - this.mc.fontRendererObj.getStringWidth("..."));
         if (this.mc.fontRendererObj.getStringWidth(s) > this.mc.fontRendererObj.getStringWidth(s1)) {
            s1 = s1 + "...";
         }

         this.mc.fontRendererObj.drawString(s1, this.left + 3, y - 1, this.stringColor.apply(entry));
         this.mc.fontRendererObj.setUnicodeFlag(unicode);
      }
   }

   public int func_27256_c(int p_27256_1_, int p_27256_2_) {
      int var3 = this.left + 1;
      int var4 = this.left + this.listWidth - 7;
      int var5 = p_27256_2_ - this.top - this.field_27261_r + (int)this.scrollDistance - 4;
      int var6 = var5 / this.slotHeight;
      return p_27256_1_ >= var3 && p_27256_1_ <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getSize() ? var6 : -1;
   }

   public void registerScrollButtons(List p_22240_1_, int p_22240_2_, int p_22240_3_) {
      this.scrollUpActionId = p_22240_2_;
      this.scrollDownActionId = p_22240_3_;
   }

   private void applyScrollLimits() {
      int i = this.getContentHeight() - (this.bottom - this.top - 4);
      if (i < 0) {
         i /= 2;
      }

      if (this.scrollDistance < 0.0F) {
         this.scrollDistance = 0.0F;
      }

      if (this.scrollDistance > i) {
         this.scrollDistance = i;
      }
   }

   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == this.scrollUpActionId) {
            this.scrollDistance = this.scrollDistance - this.slotHeight * 2 / 3;
            this.initialMouseClickY = -2.0F;
            this.applyScrollLimits();
         } else if (button.id == this.scrollDownActionId) {
            this.scrollDistance = this.scrollDistance + this.slotHeight * 2 / 3;
            this.initialMouseClickY = -2.0F;
            this.applyScrollLimits();
         }
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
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

      if (Mouse.isButtonDown(0)) {
         if (this.initialMouseClickY == -1.0F) {
            boolean flag = true;
            if (mouseY >= this.top && mouseY <= this.bottom) {
               int i = mouseY - this.top - this.field_27261_r + (int)this.scrollDistance - 4;
               int j = i / this.slotHeight;
               if (mouseX >= boxLeft && mouseX <= boxRight && j >= 0 && i >= 0 && j < listLength) {
                  boolean flag1 = j == this.selectedIndex && System.currentTimeMillis() - this.lastClickTime < 250L;
                  this.elementClicked(j, flag1);
                  this.selectedIndex = j;
                  this.lastClickTime = System.currentTimeMillis();
               } else if (mouseX >= boxLeft && mouseX <= boxRight && i < 0) {
                  this.func_27255_a(mouseX - boxLeft, mouseY - this.top + (int)this.scrollDistance - 4);
                  flag = false;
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
                  this.scrollFactor = 1.0F;
               }

               if (flag) {
                  this.initialMouseClickY = mouseY;
               } else {
                  this.initialMouseClickY = -2.0F;
               }
            } else {
               this.initialMouseClickY = -2.0F;
            }
         } else if (this.initialMouseClickY >= 0.0F) {
            this.scrollDistance = this.scrollDistance - (mouseY - this.initialMouseClickY) * this.scrollFactor;
            this.initialMouseClickY = mouseY;
         }
      } else {
         int wheel = Mouse.getDWheel();
         if (wheel != 0) {
            if (wheel > 0) {
               wheel = -1;
            } else if (wheel < 0) {
               wheel = 1;
            }

            this.scrollDistance = this.scrollDistance + wheel * this.slotHeight / 2;
         }

         this.initialMouseClickY = -1.0F;
      }

      this.applyScrollLimits();
      Tessellator tessellator = Tessellator.instance;
      if (this.mc.theWorld != null) {
         this.drawGradientRect(this.left, this.top, this.right, this.bottom, -1072689136, -804253680);
      } else {
         GL11.glDisable(2896);
         GL11.glDisable(2912);
         this.mc.renderEngine.bindTexture(Gui.optionsBackground);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         float var17 = 32.0F;
         tessellator.startDrawingQuads();
         tessellator.setColorOpaque_I(2105376);
         tessellator.addVertexWithUV(this.left, this.bottom, 0.0, this.left / var17, (this.bottom + (int)this.scrollDistance) / var17);
         tessellator.addVertexWithUV(this.right, this.bottom, 0.0, this.right / var17, (this.bottom + (int)this.scrollDistance) / var17);
         tessellator.addVertexWithUV(this.right, this.top, 0.0, this.right / var17, (this.top + (int)this.scrollDistance) / var17);
         tessellator.addVertexWithUV(this.left, this.top, 0.0, this.left / var17, (this.top + (int)this.scrollDistance) / var17);
         tessellator.draw();
      }

      int i = this.top + 4 - (int)this.scrollDistance;
      if (this.field_27262_q) {
         this.func_27260_a(boxRight, i, tessellator);
      }

      for (int j = 0; j < listLength; j++) {
         int l = i + j * this.slotHeight + this.field_27261_r;
         int k = this.slotHeight - 4;
         if (l <= this.bottom && l + k >= this.top) {
            if (this.field_25123_p && this.isSelected(j)) {
               int var14 = boxLeft;
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDisable(3553);
               tessellator.startDrawingQuads();
               tessellator.setColorOpaque_I(8421504);
               tessellator.addVertexWithUV(var14, l + k + 2, 0.0, 0.0, 1.0);
               tessellator.addVertexWithUV(boxRight, l + k + 2, 0.0, 1.0, 1.0);
               tessellator.addVertexWithUV(boxRight, l - 2, 0.0, 1.0, 0.0);
               tessellator.addVertexWithUV(var14, l - 2, 0.0, 0.0, 0.0);
               tessellator.setColorOpaque_I(0);
               tessellator.addVertexWithUV(var14 + 1, l + k + 1, 0.0, 0.0, 1.0);
               tessellator.addVertexWithUV(boxRight - 1, l + k + 1, 0.0, 1.0, 1.0);
               tessellator.addVertexWithUV(boxRight - 1, l - 1, 0.0, 1.0, 0.0);
               tessellator.addVertexWithUV(var14 + 1, l - 1, 0.0, 0.0, 0.0);
               tessellator.draw();
               GL11.glEnable(3553);
            }

            this.drawSlot(j, boxRight, l, k, tessellator);
         }
      }

      GL11.glDisable(2929);
      byte var20 = 4;
      if (this.mc.theWorld == null) {
         this.overlayBackground(0, this.top, 255, 255);
         this.overlayBackground(this.bottom, this.listHeight, 255, 255);
      }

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

         int var14 = (int)this.scrollDistance * (this.bottom - this.top - k) / l + this.top;
         if (var14 < this.top) {
            var14 = this.top;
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
         tessellator.addVertexWithUV(scrollBarXStart, var14 + k, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, var14 + k, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd, var14, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(scrollBarXStart, var14, 0.0, 0.0, 0.0);
         tessellator.draw();
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_I(12632256, 255);
         tessellator.addVertexWithUV(scrollBarXStart, var14 + k - 1, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd - 1, var14 + k - 1, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(scrollBarXEnd - 1, var14, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(scrollBarXStart, var14, 0.0, 0.0, 0.0);
         tessellator.draw();
      }

      this.func_27257_b(mouseX, mouseY);
      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      SHRenderHelper.endGlScissor();
   }

   private void overlayBackground(int i, int j, int k, int l) {
      Tessellator tessellator = Tessellator.instance;
      this.mc.renderEngine.bindTexture(Gui.optionsBackground);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float f = 32.0F;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(4210752, l);
      tessellator.addVertexWithUV(0.0, j, 0.0, 0.0, j / f);
      tessellator.addVertexWithUV(this.listWidth + 30.0, j, 0.0, (this.listWidth + 30) / f, j / f);
      tessellator.setColorRGBA_I(4210752, k);
      tessellator.addVertexWithUV(this.listWidth + 30.0, i, 0.0, (this.listWidth + 30) / f, i / f);
      tessellator.addVertexWithUV(0.0, i, 0.0, 0.0, i / f);
      tessellator.draw();
   }

   public interface IGuiStringList {
      void elementClicked(int var1, boolean var2);

      boolean isSelected(int var1);
   }
}
