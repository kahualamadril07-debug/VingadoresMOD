package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class TextBox extends Gui implements FabricatorColors {
   private final Font fontRenderer;
   public int xPosition;
   public int yPosition;
   public int width;
   public int height;
   private String text = "";
   private int maxStringLength = 32;
   private int lastTyped = 10;
   private boolean isHovered;
   private boolean isFocused;
   private boolean isEnabled = true;
   private boolean visible = true;
   private float lineScroll;
   private float prevLineScroll;
   private float cursorPos;
   private float prevCursorPos;
   private float hover;
   private float prevHover;
   private int enabledColor = 14737632;
   private int disabledColor = 7368816;
   private Consumer<String> changeListener;

   public TextBox(Font fontRendererObj, int x, int y, int w, int h) {
      this.fontRenderer = fontRendererObj;
      this.xPosition = x;
      this.yPosition = y;
      this.width = w;
      this.height = h;
   }

   public void setChangeListener(Consumer<String> listener) {
      this.changeListener = listener;
   }

   public void update() {
      this.prevLineScroll = this.lineScroll;
      this.prevCursorPos = this.cursorPos;
      this.prevHover = this.hover;
      int w = this.fontRenderer.getStringWidth(this.text);
      this.lineScroll = this.lineScroll + (Math.max(w - this.width + 26, 0) - this.lineScroll) / 2.0F;
      this.cursorPos = this.cursorPos + (w - this.cursorPos) / 1.5F;
      this.hover = this.hover + ((this.isEnabled ? (this.isHovered ? 1 : 0) : -1) - this.hover) / 3.0F;
      this.lastTyped++;
   }

   public void setText(String s) {
      if (s.length() > this.maxStringLength) {
         this.text = s.substring(0, this.maxStringLength);
      } else {
         this.text = s;
      }

      this.lastTyped = 0;
      this.changeListener.accept(this.text);
   }

   public String getText() {
      return this.text;
   }

   public void addText(String s) {
      this.setText(this.text + ChatAllowedCharacters.filterAllowedCharacters(s));
   }

   public void deleteFromCursor(int length) {
      if (!this.text.isEmpty()) {
         this.setText(this.text.substring(0, Math.max(this.text.length() - length, 0)));
      }
   }

   public void deleteWords(int amount) {
      if (!this.text.isEmpty()) {
         int l = this.text.length();
         int start = 0;

         while (--l >= 0) {
            char c = this.text.charAt(l);
            if (c == ' ') {
               if (start == 1) {
                  start = 2;
               }
            } else if (start == 0) {
               start = 1;
            } else if (start == 2) {
               l++;
               break;
            }
         }

         if (l < this.text.length()) {
            this.deleteFromCursor(this.text.length() - l);
         }
      }
   }

   public boolean textboxKeyTyped(char c, int key) {
      if (this.isFocused) {
         switch (c) {
            case '\u0001':
               return true;
            case '\u0003':
               GuiScreen.setClipboardString(this.text);
               return true;
            case '\u0016':
               if (this.isEnabled) {
                  this.addText(GuiScreen.getClipboardString());
               }

               return true;
            case '\u0018':
               GuiScreen.setClipboardString(this.text);
               this.setText("");
               return true;
            default:
               switch (key) {
                  case 14:
                     if (this.isEnabled) {
                        if (GuiScreen.isCtrlKeyDown()) {
                           this.deleteWords(1);
                        } else {
                           this.deleteFromCursor(1);
                        }
                     }

                     return true;
                  default:
                     if (ChatAllowedCharacters.isAllowedCharacter(c)) {
                        if (this.isEnabled) {
                           this.addText(Character.toString(c));
                        }

                        return true;
                     } else {
                        return false;
                     }
               }
         }
      } else {
         return false;
      }
   }

   public void mouseClicked(int mouseX, int mouseY, int button) {
      boolean flag = mouseX >= this.xPosition && mouseX < this.xPosition + this.width && mouseY >= this.yPosition && mouseY < this.yPosition + this.height;
      this.setFocused(flag);
      if (this.isEnabled && flag && button == 1 && !this.text.isEmpty()) {
         this.setText("");
      }
   }

   public void drawTextBox(int mouseX, int mouseY, float partialTicks, Minecraft mc) {
      if (this.visible) {
         int color = this.isEnabled ? this.enabledColor : this.disabledColor;
         int offset = 18;
         int xs = this.xPosition + offset - 1;
         int ys = this.yPosition;
         int x = xs + 4;
         int y = ys + 1 + (this.height - 10) / 2;
         float f = SHRenderHelper.interpolate(this.lineScroll, this.prevLineScroll);
         float f1 = SHRenderHelper.interpolate(this.hover, this.prevHover);
         int enabledAlpha = 255;
         if (f1 > 0.0F) {
            int a = Math.max(Math.round(f1 * 127.0F), 3);
            drawRect(xs, ys, xs + this.width - offset, ys + this.height, 13684944 | a << 24);
         }

         if (f1 < 0.0F) {
            enabledAlpha = Math.max(Math.round(255.0F + f1 * 127.0F), 3);
         }

         drawRect(xs + 1, ys + 1, xs + this.width - offset - 1, ys + this.height - 1, enabledAlpha << 24);
         SHRenderHelper.startGlScissor(xs + 2, ys + 1, this.width - offset - 4, this.height - 2);
         GL11.glPushMatrix();
         GL11.glTranslatef(-f, 0.0F, 0.0F);
         if (this.text.length() > 0) {
            GL11.glEnable(3042);
            this.fontRenderer.drawStringWithShadow(this.text, x, y, color | enabledAlpha << 24);
         }

         if (this.isFocused) {
            int a = Mth.clamp_int(
               127 + Math.round(255.0F * Mth.sin((float)((this.lastTyped + ClientRenderHandler.renderTick) / 10.0F * Math.PI))), 3, 255
            );
            GL11.glTranslatef(SHRenderHelper.interpolate(this.cursorPos, this.prevCursorPos), 0.0F, 0.0F);
            Gui.drawRect(x, y - 1, x + 1, y + this.fontRenderer.FONT_HEIGHT, 13684944 | a << 24);
         }

         GL11.glPopMatrix();
         SHRenderHelper.endGlScissor();
         this.isHovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
         if (f1 < 0.0F) {
            color = SHRenderHelper.blend(4615027, 3033164, -f1);
         } else {
            color = SHRenderHelper.blend(4615027, 11400191, f1);
         }

         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glBlendFunc(770, 771);
         SHRenderHelper.setGlColor(color);
         mc.getTextureManager().bindTexture(HudElement.WIDGETS);
         this.drawTexturedModalRect(this.xPosition, this.yPosition, 84, 102, 14, 14);
      }
   }

   public void setMaxStringLength(int length) {
      this.maxStringLength = length;
      if (this.text.length() > length) {
         this.text = this.text.substring(0, length);
      }
   }

   public int getMaxStringLength() {
      return this.maxStringLength;
   }

   public void setTextColor(int color) {
      this.enabledColor = color;
   }

   public void setDisabledTextColour(int color) {
      this.disabledColor = color;
   }

   public void setFocused(boolean flag) {
      this.isFocused = flag && this.isEnabled;
   }

   public boolean isFocused() {
      return this.isFocused;
   }

   public void setEnabled(boolean flag) {
      this.isEnabled = flag;
   }

   public int getWidth() {
      return this.width - 8;
   }

   public boolean getVisible() {
      return this.visible;
   }

   public void setVisible(boolean flag) {
      this.visible = flag;
   }
}
