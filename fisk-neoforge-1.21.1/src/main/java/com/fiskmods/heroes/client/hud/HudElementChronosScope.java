package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de HudElementChronosScope (1.7.10): overlay de luneta 16:9 com leitura yaw/pitch.
 * Adaptacao 1.21.1: quad texturizado GL vira blit esticado; primeira-pessoa via CameraType.
 */
public class HudElementChronosScope extends HudElement {
   public static final ResourceLocation SCOPE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/misc/scope.png");

   public HudElementChronosScope(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      ItemStack stack = this.mc.player.getMainHandItem();
      IScopeWeapon scopeWeapon;
      if (type == ElementType.HELMET
         && this.mc.options.getCameraType().isFirstPerson()
         && !stack.isEmpty()
         && (scopeWeapon = IScopeWeapon.get(stack)).canUseScope(stack)
         && scopeWeapon.hasScopeOverlay(stack)) {
         float headYaw = Mth.lerp(partialTicks, this.mc.player.yHeadRotO, this.mc.player.yHeadRot);
         float scope = Math.max(
            Vars.SCOPE_TIMER.interpolate(this.mc.player) * (1.0F - Math.abs(Mth.sin(headYaw * (float)Math.PI))) * 2.0F - 1.0F,
            0.0F
         );
         if (scope > 0.0F) {
            Dimension dim = new Dimension(16, 9);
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
            this.glColor(1.0F, 1.0F, 1.0F, scope);
            this.setupAlpha();
            this.graphics.blit(SCOPE, (int)minX, (int)minY, (int)(maxX - minX), (int)(maxY - minY), 0.0F, 0.0F, (int)(maxX - minX), (int)(maxY - minY), (int)(maxX - minX), (int)(maxY - minY));
            if (transparency > 4) {
               String[] astring = String.format(java.util.Locale.ROOT, "%.2f", Mth.wrapDegrees(this.mc.player.getYRot())).split("\\.");
               String[] astring1 = String.format(java.util.Locale.ROOT, "%.2f", this.mc.player.getXRot()).split("\\.");
               if (astring.length > 1 && astring1.length > 1) {
                  int color = 10223573 | transparency << 24;
                  int left = width / 2 + (int)Math.round(1.6 * scale) + 20;
                  int top = height / 2 + (int)Math.round(0.25 * scale);
                  this.drawStringShadow(astring[0], left - this.stringWidth(astring[0]), top, color);
                  this.drawStringShadow("." + astring[1], left, top, color);
                  top += this.fontHeight();
                  this.drawStringShadow(astring1[0], left - this.stringWidth(astring1[0]), top, color);
                  this.drawStringShadow("." + astring1[1], left, top, color);
               }
            }

            this.resetColor();
            this.finishAlpha();
         }
      }

      return true;
   }
}
