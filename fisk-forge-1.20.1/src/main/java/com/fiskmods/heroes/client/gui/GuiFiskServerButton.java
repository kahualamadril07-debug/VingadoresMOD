package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.screens.multiplayer.JoinMultiplayerScreen;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderItem;
import com.fiskmods.heroes.client.compat.TextureMap;
import com.fiskmods.heroes.client.compat.GL11;

public class GuiFiskServerButton extends GuiButton {
   private final JoinMultiplayerScreen parent;

   public GuiFiskServerButton(JoinMultiplayerScreen screen, int x, int y) {
      super("FiskServer".hashCode(), x, y, 24, 20, "");
      this.parent = screen;
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible) {
         this.hovered = mouseX >= this.xPosition
            && mouseY >= this.yPosition
            && mouseX < this.xPosition + this.width
            && mouseY < this.yPosition + this.height;
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glBlendFunc(770, 771);
         float g = this.hovered ? 1.0F : 0.8F;
         GL11.glColor4f(g, g, g, g);
         mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
         RenderItem.getInstance().renderIcon(this.xPosition - 1, this.yPosition, ModItems.suitDrive.getIconFromDamage(0), 16, 16);
         RenderItem.getInstance().renderIcon(this.xPosition + 11, this.yPosition, ModItems.iridescentGold.getIconFromDamage(0), 16, 16);
         RenderItem.getInstance().renderIcon(this.xPosition + 4, this.yPosition + 4, ModItems.tutridiumGem.getIconFromDamage(0), 16, 16);
         if (SHClientConfig.serverPrompt.getInt() < 2) {
            float alpha = 1.0F - 0.3F * ((float)Math.sin(Math.PI * System.currentTimeMillis() / 600.0) + 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            mc.getTextureManager().bindTexture(HudElement.WIDGETS);
            this.drawTexturedModalRect(this.xPosition + this.width - 5, this.yPosition - 2, 99, 0, 7, 9);
         }
      }
   }

   public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
      if (super.mousePressed(mc, mouseX, mouseY)) {
         int prevPrompt = SHClientConfig.serverPrompt.getInt();
         SHClientConfig.serverPrompt.set(2);
         SHConfig.configFile.save();
         mc.displayGuiScreen(new GuiFiskServer(this.parent, prevPrompt));
         return true;
      } else {
         return false;
      }
   }
}
