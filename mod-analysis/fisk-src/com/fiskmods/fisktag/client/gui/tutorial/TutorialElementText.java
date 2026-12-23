package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.heroes.util.FiskMath;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class TutorialElementText extends TutorialElement {
   private final Supplier<IChatComponent> text;
   protected int maxW;

   public TutorialElementText(Supplier<IChatComponent> text) {
      this.text = text;
   }

   public TutorialElementText(IChatComponent text) {
      this(() -> text);
   }

   @Override
   public void render(Gui gui, int width, int height, float partialTicks) {
      float f = this.timer();
      float t = MC.field_71439_g.field_70173_aa + partialTicks;
      float a = FiskMath.lerp(f, f * 0.9F + 0.1F * MathHelper.func_76126_a((float)(Math.PI * t / 10.0)), f);
      int x = width / 2;
      int y = height / 2 + 40;
      String[] lines = this.text.get().func_150254_d().split("\\\\n");
      this.maxW = Stream.of(lines).mapToInt(MC.field_71466_p::func_78256_a).max().orElse(0);
      x -= this.maxW / 4;
      if (this.isClosed()) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 40.0F * (1.0F - f), 0.0F);
      }

      int prevMaxW = this.maxW;
      this.render(gui, x, y, width, height, partialTicks, t, f, a);
      x += (prevMaxW - this.maxW) / 2;
      float w = this.maxW / 2.0F;
      float h = lines.length * MC.field_71466_p.field_78288_b;
      float zLevel = -10.0F;
      int a1 = 80;
      x = (int)(x + w);
      y -= 3;
      h += 5.0F;
      w += 30.0F;
      if (!this.isClosed()) {
         w *= FiskMath.curve(f);
         a1 = Math.round(a1 * (0.5F + f / 2.0F));
      } else {
         a1 = Math.round(a1 * f);
      }

      Tessellator tessellator = Tessellator.field_78398_a;
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      tessellator.func_78382_b();
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x - w, y + h, zLevel);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y + h, zLevel);
      tessellator.func_78377_a(x, y, zLevel);
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x - w, y, zLevel);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y + h, zLevel);
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x + w, y + h, zLevel);
      tessellator.func_78377_a(x + w, y, zLevel);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y, zLevel);
      tessellator.func_78381_a();
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      if (this.isClosed()) {
         GL11.glPopMatrix();
      }
   }

   public void render(Gui gui, int x, int y, int width, int height, float partialTicks, float t, float f, float a) {
      String[] lines = this.text.get().func_150254_d().split("\\\\n");
      int alpha = this.alpha(a);
      if (alpha != 0) {
         for (int i = 0; i < lines.length; i++) {
            String s = lines[i];
            gui.func_73731_b(MC.field_71466_p, s, x, y + i * MC.field_71466_p.field_78288_b, 16777215 | alpha);
         }
      }
   }
}
