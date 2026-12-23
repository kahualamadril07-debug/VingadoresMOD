package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.CreativeTabFiskHeroes;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.pack.HeroPackLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

public class GuiSuitFilterButton extends GuiButton {
   private final GuiContainerCreative parent;

   public GuiSuitFilterButton(GuiContainerCreative gui) {
      super(
         "fiskheroes".hashCode(), SHReflection.guiLeftField.get(gui) + SHReflection.xSizeField.get(gui) - 21, SHReflection.guiTopField.get(gui) + 3, 14, 14, ""
      );
      this.parent = gui;
   }

   public boolean isVisible() {
      return HeroPackLoader.INSTANCE.getVisiblePacks() > 1 && this.parent.func_147056_g() == FiskHeroes.TAB_SUITS.func_78021_a();
   }

   public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
      if (this.field_146125_m && this.isVisible()) {
         mc.func_110434_K().func_110577_a(HudElement.WIDGETS);
         this.field_146123_n = mouseX >= this.field_146128_h
            && mouseY >= this.field_146129_i
            && mouseX < this.field_146128_h + this.field_146120_f
            && mouseY < this.field_146129_i + this.field_146121_g;
         int i = this.func_146114_a(this.field_146123_n);
         GL11.glEnable(3042);
         OpenGlHelper.func_148821_a(770, 771, 1, 0);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.func_73729_b(this.field_146128_h, this.field_146129_i, 22, 24 + (i - 1) * this.field_146121_g, this.field_146120_f, this.field_146121_g);
      }
   }

   public boolean func_146116_c(Minecraft mc, int mouseX, int mouseY) {
      if (this.isVisible() && super.func_146116_c(mc, mouseX, mouseY)) {
         int amount = GuiScreen.func_146272_n() ? -1 : 1;
         CreativeTabFiskHeroes.filter = HeroPackLoader.INSTANCE.getPackFilter().cycle(amount);
         mc.func_147108_a(this.parent);
         return true;
      } else {
         return false;
      }
   }
}
