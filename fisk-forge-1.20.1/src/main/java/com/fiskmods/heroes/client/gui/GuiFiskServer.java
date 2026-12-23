package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.compat.FMLClientHandler;
import java.awt.Rectangle;
import java.util.Arrays;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.ServerListEntryNormal;
import net.minecraft.client.multiplayer.ServerData;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class GuiFiskServer extends GuiScreen {
   public static final int PROMPT = 2;
   private final GuiMultiplayer parent;
   private final int promptLevel;
   private final GuiFiskServer.ServerListEntryFisk baseServerEntry;
   private final GuiFiskServer.ServerListEntryFisk usFiskTagServerEntry;
   private GuiFiskServer.ServerListEntryFisk hoveredServer;
   private boolean addServerButtonHovered;

   public GuiFiskServer(GuiMultiplayer parent, int promptLevel) {
      this.parent = parent;
      this.promptLevel = promptLevel;
      this.baseServerEntry = new GuiFiskServer.ServerListEntryFisk(parent, "gui.fisk_server.default", "heroes.fiskmods.com");
      this.usFiskTagServerEntry = new GuiFiskServer.ServerListEntryFisk(parent, "gui.fisk_server.fisktag", "fisktag.fiskmods.com");
   }

   public void initGui() {
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 6 + 168, I18n.format("gui.done", new Object[0])));
   }

   public void updateScreen() {
      this.parent.updateScreen();
   }

   protected void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         FMLClientHandler.instance().showGuiScreen(this.parent);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      if (button == 0 && this.hoveredServer != null) {
         if (this.addServerButtonHovered) {
            SHReflection.addServer(this.parent, this.hoveredServer.getServerData());
         } else {
            FMLClientHandler.instance().connectToServer(this.parent, this.hoveredServer.getServerData());
         }

         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("gui.fisk_server", new Object[0]), this.width / 2, 20, 16777215);
      this.hoveredServer = null;
      this.addServerButtonHovered = false;
      int listWidth = 304;
      int listHeight = 32;
      int x = (this.width - listWidth) / 2;
      int y = this.height / 6 + 50;
      this.drawServerSlot(x, y, listWidth, listHeight, mouseX, mouseY, this.baseServerEntry);
      this.drawServerSlot(x, y + listHeight + 4, listWidth, listHeight, mouseX, mouseY, this.usFiskTagServerEntry);
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.promptLevel < 2) {
         float alpha = 1.0F - 0.2F * ((float)Math.sin(Math.PI * System.currentTimeMillis() / 600.0) + 1.0F);
         String s = I18n.format("gui.fisk_server.new", new Object[0]);
         this.drawString(
            this.fontRendererObj, s, x - 8 - this.fontRendererObj.getStringWidth(s), y + listHeight + 15, 16777045 | Math.round(255.0F * alpha) << 24
         );
      }

      if (this.hoveredServer != null) {
         this.drawHoveringText(
            Arrays.asList(
               I18n.format(this.addServerButtonHovered ? "selectServer.add" : "selectServer.select", new Object[0]),
               EnumChatFormatting.YELLOW + this.hoveredServer.getServerData().serverIP
            ),
            mouseX,
            mouseY,
            this.fontRendererObj
         );
      }
   }

   private void drawServerSlot(int x, int y, int w, int h, int mouseX, int mouseY, GuiFiskServer.ServerListEntryFisk entry) {
      Tessellator tessellator = Tessellator.instance;
      boolean hovered = new Rectangle(x - 2, y - 2, w + 4, h + 4).contains(mouseX, mouseY);
      boolean hovered2 = new Rectangle(x - 2 + w + 4, y - 2, 24, h + 4).contains(mouseX, mouseY);
      if (!hovered && !hovered2) {
         float f1 = 32.0F;
         float left = x - 2;
         float right = x + w + 2;
         float top = y - 2;
         float bottom = y + h + 2;
         float amountScrolled = 0.0F;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
         tessellator.startDrawingQuads();
         tessellator.setColorOpaque_I(2105376);
         tessellator.addVertexWithUV(left, bottom, 0.0, left / f1, bottom / f1);
         tessellator.addVertexWithUV(right, bottom, 0.0, right / f1, bottom / f1);
         tessellator.addVertexWithUV(right, top, 0.0, right / f1, top / f1);
         tessellator.addVertexWithUV(left, top, 0.0, left / f1, top / f1);
         tessellator.draw();
      } else {
         drawRect(x - 2, y - 2, x + w + 2, y + h + 2, hovered2 ? -171 : -8355712);
         drawRect(x - 1, y - 1, x + w + 1, y + h + 1, -16777216);
         this.hoveredServer = entry;
         this.addServerButtonHovered = hovered2;
         float scale = 2.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(x + w + 14, y + h / 2, 0.0F);
         GL11.glScalef(scale, scale, 1.0F);
         this.drawCenteredString(
            this.fontRendererObj,
            (this.addServerButtonHovered ? EnumChatFormatting.YELLOW : EnumChatFormatting.GRAY) + "+",
            0,
            -this.fontRendererObj.FONT_HEIGHT / 2,
            -1
         );
         GL11.glPopMatrix();
      }

      entry.drawEntry(0, x, y, w, h, tessellator, mouseX, mouseY, false);
   }

   private static class ServerListEntryFisk extends ServerListEntryNormal {
      public ServerListEntryFisk(GuiMultiplayer multiplayer, String name, String ip) {
         super(multiplayer, new ServerData(I18n.format(name, new Object[0]), ip));
      }
   }
}
