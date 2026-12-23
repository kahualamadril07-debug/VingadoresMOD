package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class GuiAmmoBag extends GuiInventoryItem<InventoryAmmoBag> {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/ammo_bag.png");

   public GuiAmmoBag(InventoryPlayer inventoryPlayer, InventoryAmmoBag inventory) {
      super(inventoryPlayer, inventory);
      this.field_147000_g -= 33;
   }

   @Override
   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      this.field_146297_k.func_110434_K().func_110577_a(TEXTURES);
      super.func_146976_a(partialTicks, mouseX, mouseY);
   }
}
