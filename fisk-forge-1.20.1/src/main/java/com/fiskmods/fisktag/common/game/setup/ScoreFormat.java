package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public interface ScoreFormat {
   void draw(FiskTagMatch var1, ScoreTeam var2, int var3, int var4, boolean var5);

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
      public void draw(FiskTagMatch match, ScoreTeam team, int score, int color, boolean rightToLeft) {
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(EnumChatFormatting.BOLD + this.format.apply(score), 0, 0, color);
      }

      @Override
      public int getWidth(int score) {
         return Minecraft.getMinecraft().fontRendererObj.getStringWidth(EnumChatFormatting.BOLD + this.format.apply(score));
      }
   }
}
