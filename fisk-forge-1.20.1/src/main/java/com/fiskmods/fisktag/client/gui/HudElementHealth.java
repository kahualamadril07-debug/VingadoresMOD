package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementHealth extends HudElement {
   private final HealthBarRenderer renderer = new HealthBarRenderer();

   public HudElementHealth(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if ((type == ElementType.HEALTH || type == ElementType.ARMOR || type == ElementType.AIR || type == ElementType.FOOD || type == ElementType.EXPERIENCE)
         && FTMapData.get(this.mc.theWorld).isActive()) {
         return false;
      }

      if (type != ElementType.HOTBAR || !FTMapData.get(this.mc.theWorld).isActive()) {
         return true;
      }

      if (!FTHelper.isPlaying(this.mc.thePlayer)) {
         return false;
      }

      this.setupAlpha();
      Tessellator tessellator = Tessellator.instance;
      int h = 30;
      int x = width / 2;
      int y = height - h - 8;
      int color = ScoreTeam.optional(this.mc.thePlayer).map(FTTeam::getUIColor, -1);
      this.renderer.render(x, y, this.zLevel, h, color, 1.0F);
      float f = 1.0F - Vars.RECOIL.interpolate(this.mc.thePlayer);
      if (f < 1.0F) {
         float w1 = 40.0F;
         int ch = 2;
         x = (int)(x - w1 / 2.0F);
         y -= 6;
         w1 *= f;
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         tessellator.startDrawingQuads();
         tessellator.setColorOpaque_I(-1);
         tessellator.addVertex(x + w1, y + ch, this.zLevel);
         tessellator.addVertex(x + w1, y, this.zLevel);
         tessellator.addVertex(x, y, this.zLevel);
         tessellator.addVertex(x, y + ch, this.zLevel);
         tessellator.draw();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
      }

      this.finishAlpha();
      return false;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
         this.renderer.update(FTPlayerData.getData(this.mc.thePlayer));
      }
   }
}
