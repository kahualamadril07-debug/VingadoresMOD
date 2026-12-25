package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.CreativeTabFiskHeroes;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.pack.HeroPackLoader;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.screens.inventory.CreativeModeInventoryScreen;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.GL11;

public class GuiSuitFilterButton extends GuiButton {
   private final CreativeModeInventoryScreen parent;

   public GuiSuitFilterButton(CreativeModeInventoryScreen gui) {
      super(
         "fiskheroes".hashCode(), SHReflection.guiLeftField.get(gui) + SHReflection.xSizeField.get(gui) - 21, SHReflection.guiTopField.get(gui) + 3, 14, 14, ""
      );
      this.parent = gui;
   }

   public boolean isVisible() {
      return HeroPackLoader.INSTANCE.getVisiblePacks() > 1 && this.parent.func_147056_g() == FiskHeroes.TAB_SUITS.getTabIndex();
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible && this.isVisible()) {
         mc.getTextureManager().bindTexture(HudElement.WIDGETS);
         this.hovered = mouseX >= this.xPosition
            && mouseY >= this.yPosition
            && mouseX < this.xPosition + this.width
            && mouseY < this.yPosition + this.height;
         int i = this.getHoverState(this.hovered);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(this.xPosition, this.yPosition, 22, 24 + (i - 1) * this.height, this.width, this.height);
      }
   }

   public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
      if (this.isVisible() && super.mousePressed(mc, mouseX, mouseY)) {
         int amount = GuiScreen.isShiftKeyDown() ? -1 : 1;
         CreativeTabFiskHeroes.filter = HeroPackLoader.INSTANCE.getPackFilter().cycle(amount);
         mc.displayGuiScreen(this.parent);
         return true;
      } else {
         return false;
      }
   }
}
