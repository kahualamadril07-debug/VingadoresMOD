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
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StringUtils;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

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

      FiskTagMatch match = FiskTagSession.get(this.mc.field_71441_e).map(FiskTagSession::getMatch).orElse(null);
      if (match == null) {
         return true;
      }

      Tessellator tessellator = Tessellator.field_78398_a;
      Gamemode gamemode = match.getGamemode();
      int timer = match.getTimeRemaining();
      int x = width / 2;
      int y = 8;
      boolean flag = this.warningTime % 20 >= 10;
      String b = EnumChatFormatting.BOLD.toString();
      String r = EnumChatFormatting.RESET.toString();
      String s = EnumChatFormatting.YELLOW
         + I18n.func_135052_a("gui.ingame.time", new Object[]{(flag ? EnumChatFormatting.DARK_RED : r) + b + StringUtils.func_76337_a(timer)});
      String s1 = gamemode.winCondition.getLocalizedName();
      String s2 = b + gamemode.getLocalizedName() + r + ": " + s1;
      ScoreFormat format = gamemode.winCondition.scoreFormat();
      int pad = 16;
      int w = Math.max(
         this.mc.field_71466_p.func_78256_a(s) + pad * 2 + format.getWidth(match.getRedScore()) + format.getWidth(match.getBlueScore()),
         this.mc.field_71466_p.func_78256_a(s2)
      );
      int h = this.mc.field_71466_p.field_78288_b * 2 + 8;
      int a1 = 96;
      w = (w + 16) / 2 + 30;
      this.setupAlpha();
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      tessellator.func_78382_b();
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x - w, y + h, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y + h, this.field_73735_i);
      tessellator.func_78377_a(x, y, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x - w, y, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y + h, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x + w, y + h, this.field_73735_i);
      tessellator.func_78377_a(x + w, y, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y, this.field_73735_i);
      tessellator.func_78381_a();
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      this.finishAlpha();
      this.func_73732_a(this.mc.field_71466_p, s2, x, y + 4, -1);
      y += this.mc.field_71466_p.field_78288_b + 2;
      this.func_73732_a(this.mc.field_71466_p, s, x, y + 4, -1);
      if (match.getGamemode().isTeamBased()) {
         Optional<FiskTagConfig> config = FTMapData.get(this.mc.field_71441_e).config();
         w = this.mc.field_71466_p.func_78256_a(s);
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
      if (!this.mc.func_147113_T()) {
         boolean flag = this.warningTime > 0;
         if (flag) {
            this.warningTime--;
         }

         FiskTagMatch match = FiskTagSession.get(this.mc.field_71441_e).map(FiskTagSession::getMatch).orElse(null);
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
                  this.mc.field_71439_g.func_85030_a("note.hat", 1.0F, 0.5F + (float)Math.pow((200 - timer) / 200.0F, 1.5) * 0.4F);
               }
            } else if (this.warningTime % 10 == 0) {
               this.mc.field_71439_g.func_85030_a("note.snare", 1.0F, 1.0F);
            }
         }
      }
   }
}
