package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.container.ContainerBulletPress;
import com.fiskmods.heroes.common.item.ItemBullet;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Rectangle;
import java.util.Collections;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiBulletPress extends GuiContainer {
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/gui/container/bullet_press.png");
   private final ContainerBulletPress container = (ContainerBulletPress)this.inventorySlots;

   public GuiBulletPress(InventoryPlayer inventoryPlayer, TileEntityBulletPress tile) {
      super(new ContainerBulletPress(inventoryPlayer, tile));
      this.ySize = 168;
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String s = I18n.format("gui.bullet_press", new Object[0]);
      this.fontRendererObj.drawString(s, (this.xSize - this.fontRendererObj.getStringWidth(s)) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 94, 4210752);
      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         mouseX -= this.guiLeft;
         mouseY -= this.guiTop;
         s = null;
         if (new Rectangle(69, 42, 30, 11).contains(mouseX, mouseY)) {
            BulletCasing casing = BulletCasing.REGISTRY.fromStack(this.container.craftMatrix.getStackInSlot(1));
            if (casing != null) {
               s = I18n.format(
                  "gui.bullet_press.tolerance",
                  new Object[]{ItemBullet.BAR_COLORS[casing.tolerance - 1].toString() + casing.tolerance + ItemBullet.getStrengthString(casing.tolerance)}
               );
            }
         }

         if (new Rectangle(69, 53, 30, 11).contains(mouseX, mouseY)) {
            BulletPropellant propellant = BulletPropellant.REGISTRY.fromStack(this.container.craftMatrix.getStackInSlot(2));
            if (propellant != null) {
               s = I18n.format(
                  "gui.bullet_press.power",
                  new Object[]{ItemBullet.BAR_COLORS[propellant.power - 1].toString() + propellant.power + ItemBullet.getStrengthString(propellant.power)}
               );
            }
         }

         if (s != null) {
            this.drawHoveringText(Collections.singletonList(s), mouseX, mouseY, this.fontRendererObj);
            SHRenderHelper.setupRenderItemIntoGUI();
         }
      }
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(TEXTURE);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      BulletCasing casing = BulletCasing.REGISTRY.fromStack(this.container.craftMatrix.getStackInSlot(1));
      BulletPropellant propellant = BulletPropellant.REGISTRY.fromStack(this.container.craftMatrix.getStackInSlot(2));
      if (casing != null) {
         EnumChatFormatting c = ItemBullet.BAR_COLORS[casing.tolerance - 1];
         SHRenderHelper.setChatColor(c, false);
         this.drawTexturedModalRect(this.guiLeft + 71, this.guiTop + 44, 176, 21, casing.tolerance * 5, 6);
         SHRenderHelper.setChatColor(c, true);
         this.drawTexturedModalRect(this.guiLeft + 71, this.guiTop + 44, 176, 27, casing.tolerance * 5, 6);
      }

      if (propellant != null) {
         EnumChatFormatting c = ItemBullet.BAR_COLORS[propellant.power - 1];
         SHRenderHelper.setChatColor(c, false);
         this.drawTexturedModalRect(this.guiLeft + 71, this.guiTop + 55, 176, 21, propellant.power * 5, 6);
         SHRenderHelper.setChatColor(c, true);
         this.drawTexturedModalRect(this.guiLeft + 71, this.guiTop + 55, 176, 27, propellant.power * 5, 6);
         if (casing != null && propellant.power > casing.tolerance) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexturedModalRect(this.guiLeft + 73, this.guiTop + 19, 176, 0, 28, 21);
         }
      }
   }
}
