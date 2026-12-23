package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.FTScoreboard;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementScoreboard extends HudElement {
   private static final int ROW_SPACING = 3;
   private static final int COL_SPACING = 1;
   private static final int ROW_H = 13;
   private static final int HEADER_COLOR = -2136956768;
   private static final String[] METRICS = new String[]{"num", "player", "score", "kills", "deaths"};
   private static final int[] METRIC_W = new int[]{16, 110, 36, 22, 22};
   private static final int METRIC_BORDER = 3;
   private FTScoreboard scoreboard = new FTScoreboard();
   private float open;
   private float prevOpen;

   public HudElementScoreboard(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      return type != ElementType.PLAYER_LIST || this.scoreboard == null || FTMapData.get(this.mc.theWorld).getActiveSession() == null;
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.CHAT && this.scoreboard != null && FTMapData.get(this.mc.theWorld).getActiveSession() != null) {
         float f = this.getOpenTimer();
         if (!(f <= 0.0F)) {
            float offset = height * (1.0F - f);
            float scale = 1.5F;
            int border = 6;
            int barRowGap = 6;
            int headerW = -1;
            int maxRows = Math.max(height / 2 / 16, 6);

            for (int w : METRIC_W) {
               headerW += w + 1;
            }

            this.setupAlpha();
            this.drawGradientRect(0, 0, width, height, (int)(32.0F * f) << 24, (int)(190.0F * f) << 24);
            GL11.glPushMatrix();
            if (this.scoreboard.getGamemode().isTeamBased()) {
               Optional<FiskTagConfig> opt = FTMapData.get(this.mc.theWorld).config();
               List<FTScoreboard.Entry>[] teamEntries = new List[]{new ArrayList(), new ArrayList()};

               for (int teamIndex = 0; teamIndex < teamEntries.length; teamIndex++) {
                  ScoreTeam team = ScoreTeam.values()[teamIndex];
                  teamEntries[teamIndex] = this.scoreboard
                     .getEntries()
                     .stream()
                     .filter(t -> t.getTeam() == team)
                     .sorted(this.scoreboard.comparator())
                     .collect(Collectors.toList());
               }

               String redTeam = opt.map(ScoreTeam.RED::fromConfig).map(FTTeam::getLocalizedName).orElse("Red");
               String blueTeam = opt.map(ScoreTeam.BLUE::fromConfig).map(FTTeam::getLocalizedName).orElse("Blue");
               String vs = I18n.format("fisktag.ingame.scoreboard.vs", new Object[0]);
               int headerGap = this.mc.fontRendererObj.getStringWidth(vs) / 2 - 1;
               int headerH = 20;
               int teamSpacing = 10;
               int minRows = Math.min(4, maxRows);
               int rows = Math.max(Math.max(teamEntries[0].size(), teamEntries[1].size()), minRows - 1);
               maxRows = Math.min(maxRows, rows);
               int sizeX = (headerW + 6) * 2 + 10;
               int sizeY = 38 + 16 * (maxRows + 1);
               GL11.glTranslatef((width - sizeX) / 2, (height - sizeY) / 2.5F + offset, this.zLevel + 300.0F);
               this.drawGradientRect(0, 0, sizeX, sizeY, 1342177280, 0);
               GL11.glTranslatef(6.0F, 6.0F, 0.0F);
               this.drawCenteredString(this.mc.fontRendererObj, vs, headerW + 5, (20 - this.mc.fontRendererObj.FONT_HEIGHT) / 2 + 2, -1);
               float headerBorder = (20.0F - (this.mc.fontRendererObj.FONT_HEIGHT - 1) * 1.5F) / 2.0F;
               GL11.glPushMatrix();
               GL11.glTranslatef((headerW - headerGap) / 2.0F, headerBorder, 100.0F);
               GL11.glScalef(1.5F, 1.5F, 1.5F);
               this.mc.fontRendererObj.drawString(redTeam, -this.mc.fontRendererObj.getStringWidth(redTeam) / 2, 0, -1862270977);
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glTranslatef(sizeX - 12 - (headerW - headerGap) / 2.0F, headerBorder, 100.0F);
               GL11.glScalef(1.5F, 1.5F, 1.5F);
               this.mc.fontRendererObj.drawString(blueTeam, -this.mc.fontRendererObj.getStringWidth(blueTeam) / 2, 0, -1862270977);
               GL11.glPopMatrix();
               METRIC_W[1] = 100;

               for (int teamIndex = 0; teamIndex < teamEntries.length; teamIndex++) {
                  ScoreTeam team = ScoreTeam.values()[teamIndex];
                  int c = opt.map(team::fromConfig).map(FTTeam::getUIColor).orElse(-1);
                  int i = teamIndex * 2 - 1;
                  this.drawGradientRect(headerGap * Math.max(i, 0), 0, headerW + headerGap * Math.min(i, 0), 20, -2147483648 | c, 268435456 | c);
                  this.drawGradientRect(headerGap * Math.max(i, 0) + 1, 1, headerW + headerGap * Math.min(i, 0) - 1, 19, -939524096 | c, 0);
                  this.drawScoreboard(teamEntries[teamIndex], rows, minRows, maxRows, 29, partialTicks);
                  GL11.glTranslatef(headerW + 10, 0.0F, 0.0F);
               }
            } else {
               List<FTScoreboard.Entry> entries = this.scoreboard.getEntries().stream().sorted(this.scoreboard.comparator()).collect(Collectors.toList());
               int minRows = Math.min(8, maxRows);
               int rows = Math.max(entries.size(), minRows - 1);
               maxRows = Math.min(maxRows, rows);
               String text = I18n.format("fisktag.ingame.scoreboard", new Object[0]);
               int headerH = 14;
               int sizeX = headerW + 12;
               int sizeY = 32 + 16 * (maxRows + 1);
               GL11.glTranslatef((width - sizeX) / 2, (height - sizeY) / 2.5F + offset, this.zLevel + 300.0F);
               this.drawGradientRect(0, 0, sizeX, sizeY, 1342177280, 0);
               GL11.glTranslatef(6.0F, 6.0F, 0.0F);
               float headerBorder = (14.0F - (this.mc.fontRendererObj.FONT_HEIGHT - 1) * 1.5F) / 2.0F;
               GL11.glPushMatrix();
               GL11.glTranslatef(headerW / 2.0F, headerBorder, 100.0F);
               GL11.glScalef(1.5F, 1.5F, 1.5F);
               this.mc.fontRendererObj.drawString(text, -this.mc.fontRendererObj.getStringWidth(text) / 2, 0, -1862270977);
               GL11.glPopMatrix();
               METRIC_W[1] = 140;
               this.drawScoreboard(entries, rows, minRows, maxRows, 23, partialTicks);
            }

            GL11.glPopMatrix();
            this.finishAlpha();
         }
      }
   }

   private void drawScoreboard(List<FTScoreboard.Entry> entries, int rows, int minRows, int maxRows, int top, float partialTicks) {
      float scale = 0.6F;
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, top - 1, 0.0F);
      GL11.glScalef(scale, scale, 1.0F);

      for (int i = 0; i < METRICS.length; i++) {
         String s = I18n.format("fisktag.ingame.scoreboard." + METRICS[i], new Object[0]);
         if (i == 1) {
            GL11.glTranslatef(3.0F / scale, 0.0F, 0.0F);
            this.mc.fontRendererObj.drawString(s, 0, -this.mc.fontRendererObj.FONT_HEIGHT, -2136956768);
            GL11.glTranslatef((METRIC_W[i] + 1 - 3) / scale, 0.0F, 0.0F);
         } else {
            GL11.glTranslatef(METRIC_W[i] / 2.0F / scale, 0.0F, 0.0F);
            this.mc.fontRendererObj.drawString(s, -this.mc.fontRendererObj.getStringWidth(METRICS[i]) / 2 * 1, -this.mc.fontRendererObj.FONT_HEIGHT, -2136956768);
            GL11.glTranslatef((METRIC_W[i] / 2.0F + 1.0F) / scale, 0.0F, 0.0F);
         }
      }

      GL11.glPopMatrix();
      int min = 0;
      int max = maxRows;
      if (rows > maxRows) {
         int playerRow = -1;
         boolean focusOnPlayer = true;

         for (int row = 0; row < entries.size(); row++) {
            if (entries.get(row).name.equals(this.mc.thePlayer.getCommandSenderName())) {
               focusOnPlayer = !entries.get(row).isEliminated();
               playerRow = row;
               break;
            }
         }

         if (focusOnPlayer && playerRow >= max) {
            min = playerRow - max + 1;
            max = min + maxRows;
         }
      }

      for (int row = min; row <= max; row++) {
         int left = 0;
         FTScoreboard.Entry e = row < entries.size() && row < max ? entries.get(row) : null;
         boolean highlight = e != null && e.name.equals(this.mc.thePlayer.getCommandSenderName());

         for (int col = 0; col < METRICS.length; col++) {
            int w = METRIC_W[col];
            this.drawGradientRect(left, top, left + w, top + 13, 553648127, 150994943);
            if (highlight) {
               int hlColor = 16774182;
               float f1 = 1.0F + 0.25F * (float)Math.sin((this.mc.thePlayer.ticksExisted + partialTicks) / 14.0F * Math.PI);
               if (e.isEliminated()) {
                  f1 *= 0.3F;
               }

               GL11.glBlendFunc(770, 32772);
               this.drawGradientRect(left, top, left + w, top + 13, Math.round(f1 * 128.0F) << 24 | hlColor, Math.round(f1 * 32.0F) << 24 | hlColor);
               GL11.glBlendFunc(770, 771);
            }

            if (e != null || row == max && col == 1 && row < entries.size()) {
               String s = e != null ? String.valueOf(col == 0 ? row + 1 : e.format(col - 1)) : "...";
               int color = e != null ? (e.isEliminated() ? -11513776 : (col == 0 ? (highlight ? -13619152 : -2136956768) : -2039584)) : -2136956768;
               int x = left + (col == 1 ? 3 : -(this.mc.fontRendererObj.getStringWidth(s) - w) / 2);
               int y = top + 3;
               if (e != null && col == 1) {
                  scale = 0.6666667F;
                  GL11.glPushMatrix();
                  GL11.glTranslatef(x, y + 3.5F, 0.0F);
                  GL11.glScalef(scale, scale, 1.0F);
                  ExperienceBarRenderer.drawIcon(0, -8, e.getLevel(), 1.0F, 1.0F);
                  GL11.glPopMatrix();
                  x += 14;
               }

               this.mc.fontRendererObj.drawString(s, x, y, color);
            }

            left += w + 1;
         }

         top += 16;
      }
   }

   public float getOpenTimer() {
      return SHRenderHelper.interpolate(this.open, this.prevOpen);
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
         if (FTMapData.get(this.mc.theWorld).getActiveSession() == null) {
            FTPlayerData.getData(this.mc.thePlayer).setViewingScoreboard(false);
         } else {
            boolean flag = this.mc.gameSettings.keyBindPlayerList.getIsKeyPressed() && !(this.mc.currentScreen instanceof GuiSelectWeapon);
            this.prevOpen = this.open;
            this.open = this.open + (flag ? (1.0F - this.open) / 2.0F : -this.open / 3.0F);
            if (Math.abs(this.open - Math.round(this.open)) < 0.001) {
               this.open = Math.round(this.open);
            }

            FTPlayerData.getData(this.mc.thePlayer).setViewingScoreboard(flag);
         }
      }
   }

   public void set(FTScoreboard scoreboard) {
      this.scoreboard = scoreboard;
   }

   public static void setScoreboard(FTScoreboard scoreboard) {
      ClientProxyFT.GUI_OVERLAY.hudScoreboard.set(scoreboard);
   }
}
