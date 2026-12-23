package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.gui.nodes.FabricatorColors;
import com.fiskmods.heroes.client.gui.nodes.Node;
import com.fiskmods.heroes.common.fabricator.Condition;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ScaledResolution;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderItem;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementObjective extends HudElement implements FabricatorColors {
   private int screenWidth;
   private int screenHeight;
   private FabricatorNode currNode;
   private String criteriaDesc;
   private long lastTrigger;
   private RenderItem renderItem = new RenderItem();

   public HudElementObjective(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.ALL && this.currNode != null && this.lastTrigger != 0L && this.mc.thePlayer != null) {
         double t = (Minecraft.getSystemTime() - this.lastTrigger) / 3000.0;
         if (t < 0.0 || t > 1.0) {
            this.lastTrigger = 0L;
            return;
         }

         this.setupViewport();
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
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
         int h = Math.max(35, 24 + this.mc.fontRendererObj.splitStringWidth(this.criteriaDesc, maxWidth)) + 6;
         int g1 = Integer.MIN_VALUE;
         int b1 = -1442840576;
         int x1 = x + 35;
         int y1 = y + 18;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);
         GL11.glEnable(3008);
         GL11.glDisable(3553);
         GL11.glAlphaFunc(516, 0.003921569F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glShadeModel(7425);
         this.drawGradientRect(x + 2, 0, this.screenWidth, h, 4615027 | g1, 2107434);
         this.drawGradientRect(x, 0, this.screenWidth, h, 4615027 | b1, 2107434);
         GL11.glEnable(3553);
         this.mc.fontRendererObj.drawString(this.currNode.getLocalizedName(), x + 35, y + 7, 11400191);
         this.mc.fontRendererObj.drawSplitString(this.criteriaDesc, x1 + 13, y1, maxWidth, 3270730);
         this.mc.getTextureManager().bindTexture(HudElement.WIDGETS);
         SHRenderHelper.setGlColor(3270730);
         this.drawTexturedModalRect(x1, y1 - 1, 36, 24, 9, 9);
         GL11.glPushMatrix();
         GL11.glDisable(3553);
         GL11.glTranslatef(x + 19, y + 16, 0.0F);
         Node.drawBackground(new int[]{0, 11400191, 4615027}, this.zLevel);
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         Node.drawForeground(this, this.renderItem, this.currNode, true, 0.0F, this.mc, this.mc.fontRendererObj);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glPopMatrix();
         GL11.glDepthMask(true);
         GL11.glEnable(2929);
      }
   }

   private void setupViewport() {
      GL11.glViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      this.screenWidth = this.mc.displayWidth;
      this.screenHeight = this.mc.displayHeight;
      Window scaledresolution = new Window(this.mc, this.mc.displayWidth, this.mc.displayHeight);
      this.screenWidth = scaledresolution.getScaledWidth();
      this.screenHeight = scaledresolution.getScaledHeight();
      GL11.glClear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, this.screenWidth, this.screenHeight, 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
   }

   public void trigger(FabricatorNode node, Condition crit) {
      this.lastTrigger = Minecraft.getSystemTime();
      this.criteriaDesc = crit.getDescriptionString();
      this.currNode = node;
   }

   public void reset() {
      this.currNode = null;
      this.lastTrigger = 0L;
   }
}
