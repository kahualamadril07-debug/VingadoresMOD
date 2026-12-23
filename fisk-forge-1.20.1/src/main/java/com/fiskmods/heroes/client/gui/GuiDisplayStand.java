package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.ContainerDisplayStand;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.gui.components.inventory.GuiContainer;
import net.minecraft.client.gui.components.inventory.GuiInventory;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiDisplayStand extends GuiContainer {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/display_stand.png");
   private final TileEntityDisplayStand tileentity;

   public GuiDisplayStand(InventoryPlayer inventoryPlayer, TileEntityDisplayStand tile) {
      super(new ContainerDisplayStand(inventoryPlayer, tile));
      this.tileentity = tile;
      this.ySize = 176;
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
}
