package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.InventoryItem;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiInventoryItem<T extends InventoryItem<T>> extends GuiContainer {
   public final InventoryItem<T> inventoryItem;
   public final ItemStack containerItem;

   public GuiInventoryItem(InventoryPlayer inventoryPlayer, InventoryItem<T> inventory) {
      super(inventory.createContainer(inventoryPlayer));
      this.containerItem = inventory.containerItem;
      this.inventoryItem = inventory;
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String s = I18n.format(this.inventoryItem.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(s, (this.xSize - this.fontRendererObj.getStringWidth(s)) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}
