package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.gui.nodes.FabricatorColors;
import com.fiskmods.heroes.client.gui.nodes.Node;
import com.fiskmods.heroes.common.fabricator.Condition;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;

/**
 * Port fiel de HudElementObjective (1.7.10): painel deslizante de objetivo do fabricador.
 * Adaptacao 1.21.1: viewport GL propio substituido pelas dimensoes do GuiGraphics
 * (mesma area util); gradientes via fillGradient; texto quebrado via Font.split.
 */
public class HudElementObjective extends HudElement implements FabricatorColors {
   private int screenWidth;
   private int screenHeight;
   private FabricatorNode currNode;
   private String criteriaDesc;
   private long lastTrigger;

   public HudElementObjective(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.ALL && this.currNode != null && this.lastTrigger != 0L && this.mc.player != null) {
         double t = (System.currentTimeMillis() - this.lastTrigger) / 3000.0;
         if (t < 0.0 || t > 1.0) {
            this.lastTrigger = 0L;
            return;
         }

         this.screenWidth = this.graphics.guiWidth();
         this.screenHeight = this.graphics.guiHeight();
         double d1 = t * 2.0;
         if (d1 > 1.0) {
            d1 = 2.0 - d1;
         }

         d1 *= 4.0;
         d1 = 1.0 - d1;
         if (d1 < 0.0) {
            d1 = 0.0;
         }

         d1 *= d1 * d1;
         int x = this.screenWidth - (int)((1.0 - d1) * 165.0);
         int y = 0;
         int maxWidth = 113;
         List<FormattedCharSequence> lines = this.mc.font.split(FormattedText.of(this.criteriaDesc), maxWidth);
         int h = Math.max(35, 24 + lines.size() * this.mc.font.lineHeight) + 6;
         int g1 = Integer.MIN_VALUE;
         int b1 = -1442840576;
         int x1 = x + 35;
         int y1 = y + 18;
         this.resetColor();
         this.graphics.fillGradient(x + 2, 0, this.screenWidth, h, 4615027 | g1, 2107434);
         this.graphics.fillGradient(x, 0, this.screenWidth, h, 4615027 | b1, 2107434);
         this.drawStringShadow(this.currNode.getLocalizedName(), x + 35, y + 7, 11400191);
         this.graphics.drawWordWrap(this.mc.font, Component.literal(this.criteriaDesc), x1 + 13, y1, maxWidth, 3270730);
         SHRenderHelper.setGlColor(3270730);
         this.bindTexture(WIDGETS);
         this.blit(x1, y1 - 1, 36, 24, 9, 9);
         this.resetColor();
         this.graphics.pose().pushPose();
         this.graphics.pose().translate(x + 19, y + 16, 0.0F);
         Node.drawBackground(this.graphics, new int[]{0, 11400191, 4615027}, 0.0F);
         Node.drawForeground(this.graphics, this.currNode, true, 0.0F);
         this.graphics.pose().popPose();
      }
   }

   public void trigger(FabricatorNode node, Condition crit) {
      this.lastTrigger = System.currentTimeMillis();
      this.criteriaDesc = crit.getDescriptionString();
      this.currNode = node;
   }

   public void reset() {
      this.currNode = null;
      this.lastTrigger = 0L;
   }
}
