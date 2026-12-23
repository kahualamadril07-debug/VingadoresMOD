package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class GuiQuiver extends GuiInventoryItem<InventoryQuiver> {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/quiver.png");

   public GuiQuiver(InventoryPlayer inventoryPlayer, InventoryQuiver inventory) {
      super(inventoryPlayer, inventory);
      this.ySize -= 33;
   }

   @Override
   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      this.mc.getTextureManager().bindTexture(TEXTURES);
      super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
   }
}
