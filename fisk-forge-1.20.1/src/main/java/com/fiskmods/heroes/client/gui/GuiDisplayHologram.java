package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.ContainerDisplayHologram;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.GuiButton;
import net.minecraft.client.gui.components.inventory.GuiContainer;
import net.minecraft.client.gui.components.inventory.GuiInventory;
import net.minecraft.client.renderer.OpenGlHelper;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiDisplayHologram extends GuiContainer {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/display_hologram.png");
   private final TileEntityDisplayHologram tileentity;
   private GuiButton scaleButton;
   private GuiButton animationButton;

   public GuiDisplayHologram(InventoryPlayer inventoryPlayer, TileEntityDisplayHologram tile) {
      super(new ContainerDisplayHologram(inventoryPlayer, tile));
      this.tileentity = tile;
      this.ySize = 176;
   }

   public void initGui() {
      super.initGui();
      this.buttonList
         .add(this.scaleButton = new GuiDisplayHologram.Button(0, this.guiLeft + 17, this.guiTop + 19, () -> this.tileentity.normalizeScale));
      this.buttonList
         .add(
            this.animationButton = new GuiDisplayHologram.Button(1, this.guiLeft + 17, this.guiTop + 35, () -> !this.tileentity.idleAnimations)
         );
   }

   protected void actionPerformed(GuiButton button) {
      if (button.id == 0 || button.id == 1) {
         this.tileentity.sendToServer(buf -> buf.writeByte(button.id + 1));
      }
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String s = I18n.format(this.tileentity.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(s, this.xSize / 2 - this.fontRendererObj.getStringWidth(s) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 94, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(TEXTURES);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      GuiInventory.drawEntityOnScreen(
         this.guiLeft + 124,
         this.guiTop + 85,
         30,
         this.guiLeft + 124 - mouseX,
         this.guiTop + 85 - 50 - mouseY,
         this.mc.thePlayer
      );
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.scaleButton != null && this.scaleButton.isMouseOver()) {
         this.drawHoveringText(this.makeHoveringText("scaling", "accurate", "normalized", this.tileentity.normalizeScale), mouseX, mouseY, this.fontRendererObj);
      } else if (this.animationButton != null && this.animationButton.isMouseOver()) {
         this.drawHoveringText(this.makeHoveringText("animations", "enabled", "disabled", !this.tileentity.idleAnimations), mouseX, mouseY, this.fontRendererObj);
      }
   }

   private List<String> makeHoveringText(String title, String a, String b, boolean state) {
      List<String> list = new ArrayList<>();
      list.add(I18n.format("gui.display_hologram." + title, new Object[0]));
      if (state) {
         list.add("  " + EnumChatFormatting.GRAY + I18n.format("gui.display_hologram." + title + "." + a, new Object[0]));
         list.add("> " + EnumChatFormatting.YELLOW + I18n.format("gui.display_hologram." + title + "." + b, new Object[0]));
      } else {
         list.add("> " + EnumChatFormatting.YELLOW + I18n.format("gui.display_hologram." + title + "." + a, new Object[0]));
         list.add("  " + EnumChatFormatting.GRAY + I18n.format("gui.display_hologram." + title + "." + b, new Object[0]));
      }

      return list;
   }

   private static class Button extends GuiButton {
      private final BooleanSupplier state;

      public Button(int id, int x, int y, BooleanSupplier state) {
         super(id, x, y, 13, 13, "");
         this.state = state;
      }

      public void drawButton(Minecraft mc, int mouseX, int mouseY) {
         if (this.visible) {
            this.hovered = mouseX >= this.xPosition
               && mouseY >= this.yPosition
               && mouseX < this.xPosition + this.width
               && mouseY < this.yPosition + this.height;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            mc.getTextureManager().bindTexture(GuiDisplayHologram.TEXTURES);
            this.drawTexturedModalRect(
               this.xPosition,
               this.yPosition,
               176 + (this.hovered ? this.width : 0),
               this.id * 2 * this.height + (this.state.getAsBoolean() ? this.height : 0),
               this.width,
               this.height
            );
         }
      }
   }
}
