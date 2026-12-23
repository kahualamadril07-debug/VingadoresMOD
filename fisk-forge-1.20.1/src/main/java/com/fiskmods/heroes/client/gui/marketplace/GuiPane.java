package com.fiskmods.heroes.client.gui.marketplace;

import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.GuiScreen;

public abstract class GuiPane<T extends GuiScreen> extends Gui {
   protected final Minecraft mc = Minecraft.getMinecraft();
   protected final T parent;
   public final int width;
   protected int contentOffset;

   public GuiPane(T parent, int width) {
      this.parent = parent;
      this.width = width;
   }

   public void update() {
   }

   public int getContentHeight() {
      return this.contentOffset;
   }

   public void onMouseClicked(int mouseX, int mouseY, int button) {
   }

   protected abstract void draw(int var1, int var2, int var3, int var4, float var5);

   public final void drawScreen(int x, int y, int mouseX, int mouseY, float partialTicks) {
      this.contentOffset = y;
      this.draw(x, y, mouseX, mouseY, partialTicks);
      this.contentOffset -= y;
   }
}
