package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementHealth extends HudElement {
   private final HealthBarRenderer renderer = new HealthBarRenderer();

   public HudElementHealth(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if ((type == ElementType.HEALTH || type == ElementType.ARMOR || type == ElementType.AIR || type == ElementType.FOOD || type == ElementType.EXPERIENCE)
         && FTMapData.get(this.mc.field_71441_e).isActive()) {
         return false;
      }

      if (type != ElementType.HOTBAR || !FTMapData.get(this.mc.field_71441_e).isActive()) {
         return true;
      }

      if (!FTHelper.isPlaying(this.mc.field_71439_g)) {
         return false;
      }

      this.setupAlpha();
      Tessellator tessellator = Tessellator.field_78398_a;
      int h = 30;
      int x = width / 2;
      int y = height - h - 8;
      int color = ScoreTeam.optional(this.mc.field_71439_g).map(FTTeam::getUIColor, -1);
      this.renderer.render(x, y, this.field_73735_i, h, color, 1.0F);
      float f = 1.0F - Vars.RECOIL.interpolate(this.mc.field_71439_g);
      if (f < 1.0F) {
         float w1 = 40.0F;
         int ch = 2;
         x = (int)(x - w1 / 2.0F);
         y -= 6;
         w1 *= f;
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         tessellator.func_78382_b();
         tessellator.func_78378_d(-1);
         tessellator.func_78377_a(x + w1, y + ch, this.field_73735_i);
         tessellator.func_78377_a(x + w1, y, this.field_73735_i);
         tessellator.func_78377_a(x, y, this.field_73735_i);
         tessellator.func_78377_a(x, y + ch, this.field_73735_i);
         tessellator.func_78381_a();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
      }

      this.finishAlpha();
      return false;
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
         this.renderer.update(FTPlayerData.getData(this.mc.field_71439_g));
      }
   }
}
