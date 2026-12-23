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
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.StringUtil;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementMatchInfo extends HudElement {
   private int warningTime;

   public HudElementMatchInfo(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      FiskTagMatch match = FiskTagSession.get(this.mc.theWorld).map(FiskTagSession::getMatch).orElse(null);
      if (match == null) {
         return true;
      }

      Tessellator tessellator = Tessellator.instance;
      Gamemode gamemode = match.getGamemode();
      int timer = match.getTimeRemaining();
      int x = width / 2;
      int y = 8;
      boolean flag = this.warningTime % 20 >= 10;
      String b = EnumChatFormatting.BOLD.toString();
      String r = EnumChatFormatting.RESET.toString();
      String s = EnumChatFormatting.YELLOW
         + I18n.format("gui.ingame.time", new Object[]{(flag ? EnumChatFormatting.DARK_RED : r) + b + StringUtils.ticksToElapsedTime(timer)});
      String s1 = gamemode.winCondition.getLocalizedName();
      String s2 = b + gamemode.getLocalizedName() + r + ": " + s1;
      ScoreFormat format = gamemode.winCondition.scoreFormat();
      int pad = 16;
      int w = Math.max(
         this.mc.fontRendererObj.getStringWidth(s) + pad * 2 + format.getWidth(match.getRedScore()) + format.getWidth(match.getBlueScore()),
         this.mc.fontRendererObj.getStringWidth(s2)
      );
      int h = this.mc.fontRendererObj.FONT_HEIGHT * 2 + 8;
      int a1 = 96;
      w = (w + 16) / 2 + 30;
      this.setupAlpha();
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y + h, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, this.zLevel);
      tessellator.addVertex(x, y, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x + w, y + h, this.zLevel);
      tessellator.addVertex(x + w, y, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y, this.zLevel);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      this.finishAlpha();
      this.drawCenteredString(this.mc.fontRendererObj, s2, x, y + 4, -1);
      y += this.mc.fontRendererObj.FONT_HEIGHT + 2;
      this.drawCenteredString(this.mc.fontRendererObj, s, x, y + 4, -1);
      if (match.getGamemode().isTeamBased()) {
         Optional<FiskTagConfig> config = FTMapData.get(this.mc.theWorld).config();
         w = this.mc.fontRendererObj.getStringWidth(s);
         GL11.glPushMatrix();
         GL11.glTranslatef(x - w / 2 - pad - format.getWidth(match.getRedScore()), y + 4, 0.0F);
         format.draw(match, ScoreTeam.RED, match.getRedScore(), config.map(ScoreTeam.RED::fromConfig).map(FTTeam::getUIColor).orElse(-1), true);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(x + w / 2 + pad, y + 4, 0.0F);
         format.draw(match, ScoreTeam.BLUE, match.getBlueScore(), config.map(ScoreTeam.BLUE::fromConfig).map(FTTeam::getUIColor).orElse(-1), false);
         GL11.glPopMatrix();
      }

      return true;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
         boolean flag = this.warningTime > 0;
         if (flag) {
            this.warningTime--;
         }

         FiskTagMatch match = FiskTagSession.get(this.mc.theWorld).map(FiskTagSession::getMatch).orElse(null);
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
                  this.mc.thePlayer.playSound("note.hat", 1.0F, 0.5F + (float)Math.pow((200 - timer) / 200.0F, 1.5) * 0.4F);
               }
            } else if (this.warningTime % 10 == 0) {
               this.mc.thePlayer.playSound("note.snare", 1.0F, 1.0F);
            }
         }
      }
   }
}
