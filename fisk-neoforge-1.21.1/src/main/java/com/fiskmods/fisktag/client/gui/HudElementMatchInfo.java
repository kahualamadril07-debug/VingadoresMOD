package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreFormat;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.client.hud.HudElement;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Port fiel de HudElementMatchInfo (fisktag 1.7.10): cronômetro e placar no topo da tela.
 * NOTA (1.21.1): o fundo em gradiente horizontal do Tessellator vira fill com alpha médio;
 * StringUtils.ticksToElapsedTime vira o formatador local equivalente.
 */
public class HudElementMatchInfo extends HudElement {
   private int warningTime;

   public HudElementMatchInfo(Minecraft mc) {
      super(mc);
   }

   // fiel: StringUtils.func_76337_a (ticksToElapsedTime) original
   private static String ticksToElapsedTime(int ticks) {
      int i = ticks / 20;
      int j = i / 60;
      int k = i % 60;
      return k < 10 ? j + ":0" + k : j + ":" + k;
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      FiskTagMatch match = FiskTagSession.get(this.mc.level).map(FiskTagSession::getMatch).orElse(null);
      if (match == null) {
         return true;
      }

      Gamemode gamemode = match.getGamemode();
      int timer = match.getTimeRemaining();
      int x = width / 2;
      int y = 8;
      boolean flag = this.warningTime % 20 >= 10;
      String b = ChatFormatting.BOLD.toString();
      String r = ChatFormatting.RESET.toString();
      String s = ChatFormatting.YELLOW
         + I18n.get("gui.ingame.time", (flag ? ChatFormatting.DARK_RED : r) + b + ticksToElapsedTime(timer));
      String s1 = gamemode.winCondition.getLocalizedName();
      String s2 = b + gamemode.getLocalizedName() + r + ": " + s1;
      ScoreFormat format = gamemode.winCondition.scoreFormat();
      int pad = 16;
      int w = Math.max(
         this.stringWidth(s) + pad * 2 + format.getWidth(match.getRedScore()) + format.getWidth(match.getBlueScore()),
         this.stringWidth(s2)
      );
      int h = this.fontHeight() * 2 + 8;
      int a1 = 96;
      w = (w + 16) / 2 + 30;
      this.setupAlpha();
      this.graphics.fill(x - w, y, x, y + h, (a1 / 2) << 24);
      this.graphics.fill(x, y, x + w, y + h, (a1 / 2) << 24);
      this.finishAlpha();
      this.drawCentered(s2, x, y + 4, -1);
      y += this.fontHeight() + 2;
      this.drawCentered(s, x, y + 4, -1);
      if (match.getGamemode().isTeamBased()) {
         Optional<FiskTagConfig> config = FTMapData.get(this.mc.level).config();
         w = this.stringWidth(s);
         this.graphics.pose().pushPose();
         this.graphics.pose().translate(x - w / 2 - pad - format.getWidth(match.getRedScore()), y + 4, 0.0F);
         format.draw(this.graphics, match, ScoreTeam.RED, match.getRedScore(), config.map(ScoreTeam.RED::fromConfig).map(FTTeam::getUIColor).orElse(-1), true);
         this.graphics.pose().popPose();
         this.graphics.pose().pushPose();
         this.graphics.pose().translate(x + w / 2 + pad, y + 4, 0.0F);
         format.draw(this.graphics, match, ScoreTeam.BLUE, match.getBlueScore(), config.map(ScoreTeam.BLUE::fromConfig).map(FTTeam::getUIColor).orElse(-1), false);
         this.graphics.pose().popPose();
      }

      return true;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         boolean flag = this.warningTime > 0;
         if (flag) {
            this.warningTime--;
         }

         FiskTagMatch match = FiskTagSession.get(this.mc.level).map(FiskTagSession::getMatch).orElse(null);
         if (match == null) {
            this.warningTime = 0;
            return;
         }

         int timer = match.getTimeRemaining();
         if (this.warningTime == 0) {
            if (timer > 1140 && timer <= 1200) {
               this.warningTime = 60;
            } else if (timer <= 200) {
               this.warningTime = timer;
            }
         }

         if (this.warningTime > 0) {
            if (timer <= 200) {
               if (this.warningTime % 20 == 0) {
                  this.mc.player.playSound(SoundEvents.NOTE_BLOCK_HAT, SoundSource.PLAYERS, 1.0F, 0.5F + (float)Math.pow((200 - timer) / 200.0F, 1.5) * 0.4F);
               }
            } else if (this.warningTime % 10 == 0) {
               this.mc.player.playSound(SoundEvents.NOTE_BLOCK_SNARE, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
         }
      }
   }
}
