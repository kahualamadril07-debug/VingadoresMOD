package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.ObjectiveLocation;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreFormat;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de GamemodeKingOfTheHill (fisktag 1.7.10): acumular tempo de controle vence (3600).
 *  NOTA (1.21.1): o SCORE_FORMAT usa GuiGraphics/Font do 1.21.1 (drawStringWithShadow imediato
 *  do 1.7 nao existe) — ver ScoreFormat. */
public class GamemodeKingOfTheHill extends GamemodeController {
   public static final ScoreFormat SCORE_FORMAT = new ScoreFormat() {
      private boolean hasControl(FiskTagMatch match, ScoreTeam team) {
         return match.controlPoints.stream().anyMatch(t -> t.getState().getCaptureTeam() == team);
      }

      @Override
      @OnlyIn(Dist.CLIENT)
      public void draw(GuiGraphics graphics, FiskTagMatch match, ScoreTeam team, int score, int color, boolean rightToLeft) {
         var font = Minecraft.getInstance().font;
         StringBuilder s = new StringBuilder();
         int prog = Mth.floor(score / 3600.0F * 6.0F);

         for (int i = 0; i < prog; i++) {
            s.append('\u25a0');
         }

         String filled = ChatFormatting.BOLD + s.toString();
         s = new StringBuilder();

         for (int i = prog; i < 6; i++) {
            s.append('\u25a0');
         }

         String blank = ChatFormatting.BOLD + s.toString();
         int c = 4210752;
         if (this.hasControl(match, team)) {
            c = SHRenderHelper.blend(c, SHRenderHelper.getShadowColor(color), (1.0F + (float)Math.sin(System.currentTimeMillis() / 150.0)) / 2.0F);
         } else {
            color = SHRenderHelper.getHalfShadowColor(color);
            c = SHRenderHelper.getHalfShadowColor(c);
         }

         if (rightToLeft) {
            graphics.drawString(font, filled, -font.width(filled), 0, color);
            graphics.drawString(font, blank, 0, 0, c);
         } else {
            graphics.drawString(font, filled, 0, 0, color);
            graphics.drawString(font, blank, font.width(filled), 0, c);
         }
      }

      @Override
      @OnlyIn(Dist.CLIENT)
      public int getWidth(int score) {
         StringBuilder s = new StringBuilder();

         for (int i = 0; i < 6; i++) {
            s.append('\u25a0');
         }

         return Minecraft.getInstance().font.width(ChatFormatting.BOLD + s.toString());
      }
   };

   public GamemodeKingOfTheHill(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public void onStartMatch(ServerFiskTagMatch match, BlockPos coords, FTMap map) {
      AtomicInteger index = new AtomicInteger();
      map.getObjectives()
         .stream()
         .filter(t -> t.type == ObjectiveLocation.ObjectiveType.NEUTRAL)
         .map(t -> t.makeControlPoint(coords, map.getSchematic(), index.getAndIncrement()))
         .forEach(match.controlPoints::add);
   }

   @Override
   public FiskTagMatch.Result onUpdateMatch(ServerFiskTagMatch match, Level world, int redScore, int blueScore) {
      return redScore <= 3600 && blueScore <= 3600 ? FiskTagMatch.Result.CONTINUE : FiskTagMatch.Result.STOP;
   }

   @Override
   public int getCaptureTime(FiskTagConfig config) {
      return config.captureTicks.koth;
   }
}
