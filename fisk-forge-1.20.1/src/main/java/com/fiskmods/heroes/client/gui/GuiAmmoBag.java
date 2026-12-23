package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class GuiAmmoBag extends GuiInventoryItem<InventoryAmmoBag> {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/ammo_bag.png");

   public GuiAmmoBag(InventoryPlayer inventoryPlayer, InventoryAmmoBag inventory) {
      super(inventoryPlayer, inventory);
      this.ySize -= 33;
   }

   @Override
   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      this.mc.getTextureManager().bindTexture(TEXTURES);
      super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
   }
}
