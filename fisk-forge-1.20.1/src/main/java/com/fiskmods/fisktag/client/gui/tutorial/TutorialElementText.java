package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.heroes.util.FiskMath;
import java.util.function.Supplier;
import java.util.stream.Stream;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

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
      float t = MC.thePlayer.ticksExisted + partialTicks;
      float a = FiskMath.lerp(f, f * 0.9F + 0.1F * Mth.sin((float)(Math.PI * t / 10.0)), f);
      int x = width / 2;
      int y = height / 2 + 40;
      String[] lines = this.text.get().getFormattedText().split("\\\\n");
      this.maxW = Stream.of(lines).mapToInt(MC.fontRendererObj::getStringWidth).max().orElse(0);
      x -= this.maxW / 4;
      if (this.isClosed()) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 40.0F * (1.0F - f), 0.0F);
      }

      int prevMaxW = this.maxW;
      this.render(gui, x, y, width, height, partialTicks, t, f, a);
      x += (prevMaxW - this.maxW) / 2;
      float w = this.maxW / 2.0F;
      float h = lines.length * MC.fontRendererObj.FONT_HEIGHT;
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

      Tessellator tessellator = Tessellator.instance;
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y + h, zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, zLevel);
      tessellator.addVertex(x, y, zLevel);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y, zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, zLevel);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x + w, y + h, zLevel);
      tessellator.addVertex(x + w, y, zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y, zLevel);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      if (this.isClosed()) {
         GL11.glPopMatrix();
      }
   }

   public void render(Gui gui, int x, int y, int width, int height, float partialTicks, float t, float f, float a) {
      String[] lines = this.text.get().getFormattedText().split("\\\\n");
      int alpha = this.alpha(a);
      if (alpha != 0) {
         for (int i = 0; i < lines.length; i++) {
            String s = lines[i];
            gui.drawString(MC.fontRendererObj, s, x, y + i * MC.fontRendererObj.FONT_HEIGHT, 16777215 | alpha);
         }
      }
   }
}
