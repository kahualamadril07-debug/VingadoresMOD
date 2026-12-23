package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementChronosScope extends HudElement {
   public static final ResourceLocation SCOPE = new ResourceLocation("fiskheroes", "textures/misc/scope.png");

   public HudElementChronosScope(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      ItemStack stack = this.mc.thePlayer.getHeldItem();
      IScopeWeapon scopeWeapon;
      if (type == ElementType.HELMET
         && this.mc.gameSettings.thirdPersonView == 0
         && stack != null
         && (scopeWeapon = IScopeWeapon.get(stack)).canUseScope(stack)
         && scopeWeapon.hasScopeOverlay(stack)) {
         float scope = Math.max(
            Vars.SCOPE_TIMER.interpolate(this.mc.thePlayer)
                  * (1.0F - Math.abs(Mth.sin(this.mc.thePlayer.getSwingProgress(partialTicks) * (float) Math.PI)))
                  * 2.0F
               - 1.0F,
            0.0F
         );
         if (scope > 0.0F) {
            Dimension dim = new Dimension(16, 9);
            Tessellator tessellator = Tessellator.instance;
            double scaleX = (double)dim.width / (width < 0 ? dim.width : width);
            double scaleY = (double)dim.height / (height < 0 ? dim.height : height);
            double scale = 1.0 / Math.min(scaleX, scaleY);
            dim.width = (int)(dim.width * scale);
            dim.height = (int)(dim.height * scale);
            Rectangle rect = new Rectangle(new Point((width - dim.width) / 2, (height - dim.height) / 2), dim);
            double minX = rect.getMinX();
            double minY = rect.getMinY();
            double maxX = rect.getMaxX();
            double maxY = rect.getMaxY();
            int transparency = Math.round(255.0F * scope) & 0xFF;
            GL11.glDepthMask(false);
            GL11.glDisable(2929);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, scope);
            this.mc.getTextureManager().bindTexture(SCOPE);
            this.setupAlpha();
            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(minX, maxY, -90.0, 0.0, 1.0);
            tessellator.addVertexWithUV(maxX, maxY, -90.0, 1.0, 1.0);
            tessellator.addVertexWithUV(maxX, minY, -90.0, 1.0, 0.0);
            tessellator.addVertexWithUV(minX, minY, -90.0, 0.0, 0.0);
            tessellator.draw();
            if (transparency > 4) {
               String[] astring = String.format("%.2f", Mth.wrapAngleTo180_float(this.mc.thePlayer.rotationYaw)).split("\\.");
               String[] astring1 = String.format("%.2f", this.mc.thePlayer.rotationPitch).split("\\.");
               if (astring.length > 1 && astring1.length > 1) {
                  int color = 10223573 | transparency << 24;
                  int left = width / 2 + (int)Math.round(1.6 * scale) + 20;
                  int top = height / 2 + (int)Math.round(0.25 * scale);
                  this.mc.fontRendererObj.drawString(astring[0], left - this.mc.fontRendererObj.getStringWidth(astring[0]), top, color);
                  this.mc.fontRendererObj.drawString("." + astring[1], left, top, color);
                  top += this.mc.fontRendererObj.FONT_HEIGHT;
                  this.mc.fontRendererObj.drawString(astring1[0], left - this.mc.fontRendererObj.getStringWidth(astring1[0]), top, color);
                  this.mc.fontRendererObj.drawString("." + astring1[1], left, top, color);
               }
            }

            this.finishAlpha();
            GL11.glEnable(2929);
            GL11.glDepthMask(true);
         }
      }

      return true;
   }
}
