package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.ContainerAlloySmeltery;
import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiAlloySmeltery extends GuiContainer {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/alloy_smeltery.png");
   private final TileEntityAlloySmeltery tileentity;

   public GuiAlloySmeltery(InventoryPlayer inventoryPlayer, TileEntityAlloySmeltery tile) {
      super(new ContainerAlloySmeltery(inventoryPlayer, tile));
      this.tileentity = tile;
      this.ySize = 161;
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
      if (this.tileentity.isBurning() && this.tileentity.burnTime < 200) {
         int i = this.tileentity.burnTime * 13 / 200;
         this.drawTexturedModalRect(this.guiLeft + 85, this.guiTop + 46 + 12 - i, 176, 12 - i, 14, i + 1);
      }

      if (this.tileentity.fuelAmount > 0) {
         int i = this.tileentity.fuelAmount * 17 / 8;
         this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 63, 176, 14, i + 1, 6);
      }
   }
}
