package com.fiskmods.heroes.client.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiButtonNextPage extends GuiButton {
   private final GuiSuperheroesBook parent;
   private final boolean backButton;

   public GuiButtonNextPage(int id, int x, int y, boolean flag, GuiSuperheroesBook gui) {
      super(id, x, y, 23, 13, "");
      this.backButton = flag;
      this.parent = gui;
   }

   public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
      if (this.field_146125_m) {
         boolean flag = new Rectangle(this.field_146128_h, this.field_146129_i, this.field_146120_f, this.field_146121_g).contains(mouseX, mouseY);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         mc.func_110434_K().func_110577_a(this.parent.book.getBackground());
         this.drawTexturedModalRect(this.field_146128_h, this.field_146129_i, flag ? 23 : 0, this.backButton ? 180 : 193, 23, 13, 512, 256);
      }
   }

   public void drawTexturedModalRect(int x, int y, int u, int v, int width, int height, int texWidth, int texHeight) {
      float f = 1.0F / texWidth;
      float f1 = 1.0F / texHeight;
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78374_a(x, y + height, this.field_73735_i, u * f, (v + height) * f1);
      tessellator.func_78374_a(x + width, y + height, this.field_73735_i, (u + width) * f, (v + height) * f1);
      tessellator.func_78374_a(x + width, y, this.field_73735_i, (u + width) * f, v * f1);
      tessellator.func_78374_a(x, y, this.field_73735_i, u * f, v * f1);
      tessellator.func_78381_a();
   }
}
