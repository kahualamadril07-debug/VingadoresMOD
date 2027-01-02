package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import java.util.function.IntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de ScoreFormat (fisktag 1.7.10): formatação do placar (HUD, lado cliente).
 *  NOTA (1.21.1): o drawStringWithShadow imediato do FontRenderer 1.7 não existe no 1.21.1 —
 *  o contexto gráfico entra como parâmetro explícito (GuiGraphics) e os corpos são
 *  @OnlyIn(CLIENT); a interface em si é comum porque WinCondition a carrega nos dois lados. */
public interface ScoreFormat {
   void draw(GuiGraphics var1, FiskTagMatch var2, ScoreTeam var3, int var4, int var5, boolean var6);

   int getWidth(int var1);

   static ScoreFormat of(IntFunction<String> format) {
      return new ScoreFormat.DefaultScoreFormat(format);
   }

   class DefaultScoreFormat implements ScoreFormat {
      private final IntFunction<String> format;

      public DefaultScoreFormat(IntFunction<String> format) {
         this.format = format;
      }

      @Override
      @OnlyIn(Dist.CLIENT)
      public void draw(GuiGraphics graphics, FiskTagMatch match, ScoreTeam team, int score, int color, boolean rightToLeft) {
         graphics.drawString(net.minecraft.client.Minecraft.getInstance().font, ChatFormatting.BOLD + this.format.apply(score), 0, 0, color);
      }

      @Override
      @OnlyIn(Dist.CLIENT)
      public int getWidth(int score) {
         return net.minecraft.client.Minecraft.getInstance().font.width(ChatFormatting.BOLD + this.format.apply(score));
      }
   }
}
