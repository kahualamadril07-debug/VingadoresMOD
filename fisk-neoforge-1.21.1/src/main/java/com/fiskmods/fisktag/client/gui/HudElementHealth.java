package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.client.Minecraft;

/**
 * Port fiel de HudElementHealth (fisktag 1.7.10): barra de vida customizada no lugar do HUD vanilla.
 * NOTA (1.21.1): os tipos HEALTH/ARMOR/AIR/FOOD/EXPERIENCE do 1.7 não existem no dispatch
 * do HudLayout do port — o cancelamento dessas camadas vanilla mora no GuiOverlayFT;
 * o quad de recuo por recuo (RECOIL) vira fill simples.
 */
public class HudElementHealth extends HudElement {
   private final HealthBarRenderer renderer = new HealthBarRenderer();

   public HudElementHealth(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR || !FTMapData.get(this.mc.level).isActive()) {
         return true;
      }

      if (!FTHelper.isPlaying(this.mc.player)) {
         return false;
      }

      this.setupAlpha();
      int h = 30;
      int x = width / 2;
      int y = height - h - 8;
      int color = ScoreTeam.optional(this.mc.player).map(FTTeam::getUIColor, -1);
      this.renderer.render(this.graphics, x, y, 0.0F, h, color, 1.0F);
      float f = 1.0F - Vars.RECOIL.interpolate(this.mc.player);
      if (f < 1.0F) {
         float w1 = 40.0F;
         int ch = 2;
         x = (int)(x - w1 / 2.0F);
         y -= 6;
         w1 *= f;
         this.fillRect(x, y, (int)w1, ch);
      }

      this.finishAlpha();
      return false;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         this.renderer.update(FTPlayerData.getData(this.mc.player));
      }
   }
}
