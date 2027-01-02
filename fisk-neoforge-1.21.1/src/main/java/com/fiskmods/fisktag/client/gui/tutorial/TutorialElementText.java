package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.heroes.util.FiskMath;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Port fiel de TutorialElementText (fisktag 1.7.10): texto central do tutorial com fundo.
 * NOTA (1.21.1): o fundo em gradiente horizontal do Tessellator vira fill sólido com o
 * alpha médio do gradiente; o texto usa GuiGraphics.drawString.
 */
public class TutorialElementText extends TutorialElement {
   private final Supplier<Component> text;
   protected int maxW;

   public TutorialElementText(Supplier<Component> text) {
      this.text = text;
   }

   public TutorialElementText(Component text) {
      this(() -> text);
   }

   @Override
   public void render(GuiGraphics graphics, int width, int height, float partialTicks) {
      float f = this.timer();
      float t = MC.player.tickCount + partialTicks;
      float a = FiskMath.lerp(f, f * 0.9F + 0.1F * Mth.sin((float)(Math.PI * t / 10.0)), f);
      int x = width / 2;
      int y = height / 2 + 40;
      String[] lines = this.text.get().getString().split("\\\\n");
      this.maxW = Stream.of(lines).mapToInt(MC.font::width).max().orElse(0);
      x -= this.maxW / 4;
      if (this.isClosed()) {
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 40.0F * (1.0F - f), 0.0F);
      }

      int prevMaxW = this.maxW;
      this.render(graphics, x, y, width, height, partialTicks, t, f, a);
      x += (prevMaxW - this.maxW) / 2;
      float w = this.maxW / 2.0F;
      float h = lines.length * MC.font.lineHeight;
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

      graphics.fill((int)(x - w), y, (int)(x + w), (int)(y + h), a1 << 24);
      if (this.isClosed()) {
         graphics.pose().popPose();
      }
   }

   public void render(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, float t, float f, float a) {
      String[] lines = this.text.get().getString().split("\\\\n");
      int alpha = this.alpha(a);
      if (alpha != 0) {
         for (int i = 0; i < lines.length; i++) {
            graphics.drawString(MC.font, lines[i], x, y + i * MC.font.lineHeight, 16777215 | alpha, false);
         }
      }
   }
}
