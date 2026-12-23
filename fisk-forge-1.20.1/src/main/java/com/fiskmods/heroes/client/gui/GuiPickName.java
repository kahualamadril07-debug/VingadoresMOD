package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.util.GameProfileHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.util.StringUtil;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.input.Keyboard;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public abstract class GuiPickName extends GuiScreen {
   public static List<String> recentlyUsed = new ArrayList<>();
   private final String title;
   private String name = "";

   public GuiPickName(String title) {
      this.title = title;
   }

   public void initGui() {
      this.buttonList.clear();
      this.buttonList
         .add(new GuiButton(0, this.width / 2 - 155, this.height / 2 + 25, 150, 20, I18n.format("gui.disguise.done", new Object[0])));
      this.buttonList
         .add(new GuiButton(1, this.width / 2 + 5, this.height / 2 + 25, 150, 20, I18n.format("gui.disguise.cancel", new Object[0])));
      this.buttonList
         .add(new GuiButton(2, this.width / 2 - 132, this.height / 2 - 12, 32, 20, I18n.format("gui.disguise.clear", new Object[0])));
      this.buttonList
         .add(new GuiButton(3, this.width / 2 + 100, this.height / 2 - 12, 32, 20, I18n.format("gui.disguise.sort", new Object[0])));
   }

   public abstract void onDone(String var1);

   protected void actionPerformed(GuiButton button) {
      int id = button.id;
      if (id == 0) {
         this.select();
         this.mc.thePlayer.closeScreen();
      } else if (id == 1) {
         this.mc.thePlayer.closeScreen();
      } else if (id == 2) {
         recentlyUsed.clear();
      } else if (id == 3) {
         Collections.sort(recentlyUsed);
      }

      super.actionPerformed(button);
   }

   private void select() {
      this.onDone(this.name);
   }

   protected void keyTyped(char character, int key) {
      super.keyTyped(character, key);
      Keyboard.enableRepeatEvents(true);
      if (ChatAllowedCharacters.isAllowedCharacter(character) && this.fontRendererObj.getStringWidth(this.name + character + "_") < 170) {
         this.name = this.name + character;
      }

      if (this.name.length() > 0 && Keyboard.isKeyDown(14)) {
         if (isCtrlKeyDown()) {
            this.name = this.name.substring(0, this.name.contains(" ") ? this.name.lastIndexOf(" ") : 0);
         } else {
            this.name = this.name.substring(0, this.name.length() - 1);
         }
      }

      if (key == 28) {
         this.select();
         this.mc.thePlayer.closeScreen();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      int x = this.width / 2 - 45;
      int y = this.height / 2 - 30;
      int additionalWidth = 40;
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, y - 15, 16777215);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.renderEngine.bindTexture(new ResourceLocation("textures/gui/container/creative_inventory/tab_item_search.png"));
      this.drawTexturedModalRect(x, y, 80, 4, 90, 12);
      this.drawTexturedModalRect(x - additionalWidth, y, 80, 4, 89, 12);
      this.drawTexturedModalRect(x + additionalWidth, y, 81, 4, 89, 12);
      this.drawString(
         this.fontRendererObj, this.name + (this.mc.thePlayer.ticksExisted % 20 >= 10 ? "" : "_"), x + 2 - additionalWidth, y + 2, 16777215
      );
      int displayY = y + 20;
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
      this.drawTexturedModalRect(x - 10 - additionalWidth, displayY - 2, 0, 0, 191, 20);
      GL11.glEnable(3553);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

      for (int i = 0; i < recentlyUsed.size(); i++) {
         String s = recentlyUsed.get(i);
         int displayX = x - 8 - additionalWidth + i * 19;
         if (mouseX >= displayX && mouseX < displayX + 16 && mouseY >= displayY && mouseY < displayY + 16) {
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            SHRenderHelper.setGlColor(65280);
            this.drawTexturedModalRect(displayX - 2, displayY - 2, 0, 0, 20, 20);
            GL11.glEnable(3553);
            this.drawCenteredString(this.fontRendererObj, EnumChatFormatting.ITALIC + s, displayX + 8, displayY + 20, Color.LIGHT_GRAY.getRGB());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (Mouse.isButtonDown(0)) {
               this.onDone(this.name = s);
               this.mc.thePlayer.closeScreen();
            }
         }

         this.mc.renderEngine.bindTexture(GameProfileHelper.getSkinTexture(s));
         float scale = 0.5F;
         GL11.glPushMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(displayX, displayY, 0.0F);
         GL11.glScalef(scale, 0.5F * scale, scale);
         GL11.glTranslatef(-displayX, -displayY, 0.0F);
         this.drawTexturedModalRect(displayX, displayY, 32, 64, 32, 64);
         GL11.glPopMatrix();
         scale = 0.5625F;
         GL11.glPushMatrix();
         GL11.glTranslatef(displayX - 1, displayY - 1, 0.0F);
         GL11.glScalef(scale, 0.5F * scale, scale);
         GL11.glTranslatef(-displayX + 1, -displayY + 1, 0.0F);
         this.drawTexturedModalRect(displayX - 1, displayY - 1, 160, 64, 32, 64);
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }
}
