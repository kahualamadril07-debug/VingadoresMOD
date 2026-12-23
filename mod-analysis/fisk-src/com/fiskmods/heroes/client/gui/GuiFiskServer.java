package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.SHReflection;
import cpw.mods.fml.client.FMLClientHandler;
import java.awt.Rectangle;
import java.util.Arrays;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ServerListEntryNormal;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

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

   public void func_73866_w_() {
      this.field_146292_n.add(new GuiButton(0, this.field_146294_l / 2 - 100, this.field_146295_m / 6 + 168, I18n.func_135052_a("gui.done", new Object[0])));
   }

   public void func_73876_c() {
      this.parent.func_73876_c();
   }

   protected void func_146284_a(GuiButton button) {
      if (button.field_146127_k == 0) {
         FMLClientHandler.instance().showGuiScreen(this.parent);
      }
   }

   protected void func_73864_a(int mouseX, int mouseY, int button) {
      super.func_73864_a(mouseX, mouseY, button);
      if (button == 0 && this.hoveredServer != null) {
         if (this.addServerButtonHovered) {
            SHReflection.addServer(this.parent, this.hoveredServer.func_148296_a());
         } else {
            FMLClientHandler.instance().connectToServer(this.parent, this.hoveredServer.func_148296_a());
         }

         this.field_146297_k.func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      this.func_146276_q_();
      this.func_73732_a(this.field_146289_q, I18n.func_135052_a("gui.fisk_server", new Object[0]), this.field_146294_l / 2, 20, 16777215);
      this.hoveredServer = null;
      this.addServerButtonHovered = false;
      int listWidth = 304;
      int listHeight = 32;
      int x = (this.field_146294_l - listWidth) / 2;
      int y = this.field_146295_m / 6 + 50;
      this.drawServerSlot(x, y, listWidth, listHeight, mouseX, mouseY, this.baseServerEntry);
      this.drawServerSlot(x, y + listHeight + 4, listWidth, listHeight, mouseX, mouseY, this.usFiskTagServerEntry);
      super.func_73863_a(mouseX, mouseY, partialTicks);
      if (this.promptLevel < 2) {
         float alpha = 1.0F - 0.2F * ((float)Math.sin(Math.PI * System.currentTimeMillis() / 600.0) + 1.0F);
         String s = I18n.func_135052_a("gui.fisk_server.new", new Object[0]);
         this.func_73731_b(
            this.field_146289_q, s, x - 8 - this.field_146289_q.func_78256_a(s), y + listHeight + 15, 16777045 | Math.round(255.0F * alpha) << 24
         );
      }

      if (this.hoveredServer != null) {
         this.drawHoveringText(
            Arrays.asList(
               I18n.func_135052_a(this.addServerButtonHovered ? "selectServer.add" : "selectServer.select", new Object[0]),
               EnumChatFormatting.YELLOW + this.hoveredServer.func_148296_a().field_78845_b
            ),
            mouseX,
            mouseY,
            this.field_146289_q
         );
      }
   }

   private void drawServerSlot(int x, int y, int w, int h, int mouseX, int mouseY, GuiFiskServer.ServerListEntryFisk entry) {
      Tessellator tessellator = Tessellator.field_78398_a;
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
         this.field_146297_k.func_110434_K().func_110577_a(Gui.field_110325_k);
         tessellator.func_78382_b();
         tessellator.func_78378_d(2105376);
         tessellator.func_78374_a(left, bottom, 0.0, left / f1, bottom / f1);
         tessellator.func_78374_a(right, bottom, 0.0, right / f1, bottom / f1);
         tessellator.func_78374_a(right, top, 0.0, right / f1, top / f1);
         tessellator.func_78374_a(left, top, 0.0, left / f1, top / f1);
         tessellator.func_78381_a();
      } else {
         func_73734_a(x - 2, y - 2, x + w + 2, y + h + 2, hovered2 ? -171 : -8355712);
         func_73734_a(x - 1, y - 1, x + w + 1, y + h + 1, -16777216);
         this.hoveredServer = entry;
         this.addServerButtonHovered = hovered2;
         float scale = 2.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(x + w + 14, y + h / 2, 0.0F);
         GL11.glScalef(scale, scale, 1.0F);
         this.func_73732_a(
            this.field_146289_q,
            (this.addServerButtonHovered ? EnumChatFormatting.YELLOW : EnumChatFormatting.GRAY) + "+",
            0,
            -this.field_146289_q.field_78288_b / 2,
            -1
         );
         GL11.glPopMatrix();
      }

      entry.func_148279_a(0, x, y, w, h, tessellator, mouseX, mouseY, false);
   }

   private static class ServerListEntryFisk extends ServerListEntryNormal {
      public ServerListEntryFisk(GuiMultiplayer multiplayer, String name, String ip) {
         super(multiplayer, new ServerData(I18n.func_135052_a(name, new Object[0]), ip));
      }
   }
}
