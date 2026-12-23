package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.gui.nodes.Node;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraftforge.fml.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import com.fiskmods.heroes.client.compat.GL11;

public enum ControlPointRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getMinecraft();

   ControlPointRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      FiskTagMatch match = FiskTagSession.get(this.mc.theWorld).map(FiskTagSession::getMatch).orElse(null);
      if (match != null && !match.controlPoints.isEmpty()) {
         GL11.glPushMatrix();
         GL11.glDepthMask(false);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 32772);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glShadeModel(7425);
         GL11.glTranslated(
            -TileEntityRendererDispatcher.staticPlayerX, -TileEntityRendererDispatcher.staticPlayerY, -TileEntityRendererDispatcher.staticPlayerZ
         );

         for (ControlPoint point : match.controlPoints) {
            double x = point.coords.posX + 0.5;
            double z = point.coords.posZ + 0.5;
            float t = (this.mc.thePlayer.ticksExisted + event.partialTicks + point.index * 200) / 20.0F;
            float fade = SHRenderHelper.interpolate(point.captureFade, point.prevCaptureFade);
            int color = point.getColor(this.mc.theWorld);
            int color0 = color;
            int color1 = color;
            if (fade > 0.0F) {
               color1 = color;
               color0 = point.getColor(this.mc.theWorld, point.prevCaptured);
               color = SHRenderHelper.blend(color0, color1, fade);
            }

            this.drawBeam(point, color, color0, color1, fade, x, point.coords.posY, z, t, event.partialTicks);
            this.drawCircle(point, color, color0, color1, fade, x, point.coords.posY, z, point.info.getRange(), t, event.partialTicks);
         }

         GL11.glAlphaFunc(516, 0.1F);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(2884);
         GL11.glDepthMask(true);

         for (ControlPoint point : match.controlPoints) {
            if (point != null) {
               Tessellator tessellator = Tessellator.instance;
               String text = point.type.getLocalizedIcon();
               float dist = this.getDistance(point, this.mc.renderViewEntity, event.partialTicks);
               float fov = FiskMath.lerp(
                  SHReflection.fovModifierHandPrevField.get(this.mc.entityRenderer),
                  SHReflection.fovModifierHandField.get(this.mc.entityRenderer),
                  event.partialTicks
               );
               float scale = Mth.sqrt_float(dist * 8.0F) / 150.0F * (1.0F + (fov - 1.0F) / 2.0F);
               GL11.glPushMatrix();
               GL11.glTranslated(point.coords.posX + 0.5, point.coords.posY + 1.5, point.coords.posZ + 0.5);
               GL11.glNormal3f(0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
               GL11.glScalef(-scale, -scale, scale);
               GL11.glDisable(2929);
               GL11.glDisable(3553);
               int c = point.getColor(this.mc.theWorld);
               Node.drawHexagon(0.6F, 0.0F, c, c, 80, 80);
               Node.drawHexagon(0.5F, -0.1F, 0, 0, 40, 40);
               GL11.glPushMatrix();
               GL11.glTranslatef(-this.mc.fontRendererObj.getStringWidth(text) / 2.0F + 0.5F, -this.mc.fontRendererObj.FONT_HEIGHT / 2 + 0.5F, 0.0F);
               GL11.glEnable(3553);
               this.mc.fontRendererObj.drawString(text, 0, 0, -2130706433);
               GL11.glEnable(2929);
               this.mc.fontRendererObj.drawString(text, 0, 0, -1);
               GL11.glPopMatrix();
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
            }
         }

         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
         RenderHelper.disableStandardItemLighting();
         this.mc.entityRenderer.disableLightmap(event.partialTicks);
      }
   }

   private float getDistance(ControlPoint point, Entity entity, float partialTicks) {
      float dx = (float)(point.coords.posX + 0.5 - FiskMath.lerp(entity.prevPosX, entity.posX, partialTicks));
      float dy = (float)(point.coords.posY + 1.5 - FiskMath.lerp(entity.prevPosY, entity.posY, partialTicks) - entity.getEyeHeight());
      float dz = (float)(point.coords.posZ + 0.5 - FiskMath.lerp(entity.prevPosZ, entity.posZ, partialTicks));
      return Mth.sqrt_float(dx * dx + dy * dy + dz * dz);
   }

   private void drawCircle(
      ControlPoint point, int color, int color0, int color1, float fade, double x, double y, double z, double r, float t, float partialTicks
   ) {
      Tessellator tessellator = Tessellator.instance;
      int corners = point.info.getEdges();
      float angle = (float)Math.toRadians(360.0F / corners);
      double x0 = (Mth.cos(angle) + 1.0F) / 2.0F;
      double z0 = Mth.sin(angle) / 2.0F;
      r /= Mth.sqrt_double(x0 * x0 + z0 * z0);
      r += 0.01;
      int a1 = 80;
      int a2 = 100;
      int aDelta = Math.round(Mth.cos(t * 3.0F) * 20.0F);
      float h = point.info.getHeight() / 2.0F + Mth.sin(t * 4.0F) * 0.1F;
      double r1 = r + 0.3;
      y += 0.01;

      for (int j = 0; j < (fade > 0.0F ? 2 : 1); j++) {
         double y1 = y + j;
         double r0 = j > 0 ? r * fade * 3.0 : r;
         int c = j > 0 ? color1 : color;
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_I(c, 0);
         tessellator.addVertex(x, y1, z);
         tessellator.setColorRGBA_I(c, j > 0 ? Math.round(Mth.sin((float)(Math.PI * fade)) * 190.0F) : 80);

         for (int i = 0; i <= corners; i++) {
            float a = (i - 0.5F) * angle;
            double xPos = x + Mth.cos(a) * r0;
            double zPos = z + Mth.sin(a) * r0;
            tessellator.addVertex(xPos, y1, zPos);
         }

         tessellator.setColorRGBA_I(c, 0);
         tessellator.addVertex(x, y1, z);
         tessellator.draw();
      }

      tessellator.startDrawingQuads();

      for (int i = 0; i < corners; i++) {
         float u0 = (float)i / corners;
         float u1 = (i + 1.0F) / corners;
         double xo0 = Mth.cos((i - 0.5F) * angle);
         double zo0 = Mth.sin((i - 0.5F) * angle);
         double xo1 = Mth.cos((i + 0.5F) * angle);
         double zo1 = Mth.sin((i + 0.5F) * angle);
         tessellator.setColorRGBA_I(color, 100 + aDelta);
         tessellator.addVertexWithUV(x + xo0 * r, y, z + zo0 * r, u0, 1.0);
         tessellator.addVertexWithUV(x + xo1 * r, y, z + zo1 * r, u1, 1.0);
         tessellator.setColorRGBA_I(color, 0);
         tessellator.addVertexWithUV(x + xo1 * r, y + h, z + zo1 * r, u1, 0.0);
         tessellator.addVertexWithUV(x + xo0 * r, y + h, z + zo0 * r, u0, 0.0);
         tessellator.setColorRGBA_I(color, 180 + aDelta);
         tessellator.addVertexWithUV(x + xo0 * r, y, z + zo0 * r, u0, 1.0);
         tessellator.addVertexWithUV(x + xo1 * r, y, z + zo1 * r, u1, 1.0);
         tessellator.setColorRGBA_I(color, 0);
         tessellator.addVertexWithUV(x + xo1 * r1, y, z + zo1 * r1, u1, 0.0);
         tessellator.addVertexWithUV(x + xo0 * r1, y, z + zo0 * r1, u0, 0.0);
      }

      r *= 2.5;
      this.mc.getTextureManager().bindTexture(TextureHelper.RES_ITEM_GLINT);
      GL11.glEnable(3553);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glTranslatef(t / 20.0F, Mth.sin(t / 2.0F) * 0.2F, 0.0F);
      GL11.glScaled(r, r, r);
      GL11.glMatrixMode(5888);
      tessellator.draw();
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glDisable(3553);
   }

   private void drawBeam(ControlPoint point, int color, int color0, int color1, float fade, double x, double y, double z, float t, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      double h = 48.0;
      double r = 0.375 * (1.0 + FiskMath.curve(Mth.sin((float)(Math.PI * fade))) * 0.5);
      float u = 0.0F;
      int a1 = 32;
      tessellator.startDrawingQuads();

      for (int i = 0; i < 4; i++) {
         float u0 = 0.0F + u;
         float u1 = 0.25F + u;
         tessellator.setColorRGBA_I(color, 0);
         tessellator.addVertexWithUV(x - r, y + 48.0, z + r, u0, 0.0);
         tessellator.setColorRGBA_I(color, 32);
         tessellator.addVertexWithUV(x - r, y, z + r, u0, 1.0);
         tessellator.addVertexWithUV(x + r, y, z + r, u1, 1.0);
         tessellator.setColorRGBA_I(color, 0);
         tessellator.addVertexWithUV(x + r, y + 48.0, z + r, u1, 0.0);
         u0 = u1;
         u1 += 0.25F;
         tessellator.addVertexWithUV(x + r, y + 48.0, z + r, u0, 0.0);
         tessellator.setColorRGBA_I(color, 32);
         tessellator.addVertexWithUV(x + r, y, z + r, u0, 1.0);
         tessellator.addVertexWithUV(x + r, y, z - r, u1, 1.0);
         tessellator.setColorRGBA_I(color, 0);
         tessellator.addVertexWithUV(x + r, y + 48.0, z - r, u1, 0.0);
         u0 = u1;
         u1 += 0.25F;
         tessellator.addVertexWithUV(x + r, y + 48.0, z - r, u0, 0.0);
         tessellator.setColorRGBA_I(color, 32);
         tessellator.addVertexWithUV(x + r, y, z - r, u0, 1.0);
         tessellator.addVertexWithUV(x - r, y, z - r, u1, 1.0);
         tessellator.setColorRGBA_I(color, 0);
         tessellator.addVertexWithUV(x - r, y + 48.0, z - r, u1, 0.0);
         u0 = u1;
         u1 += 0.25F;
         tessellator.addVertexWithUV(x - r, y + 48.0, z - r, u0, 0.0);
         tessellator.setColorRGBA_I(color, 32);
         tessellator.addVertexWithUV(x - r, y, z - r, u0, 1.0);
         tessellator.addVertexWithUV(x - r, y, z + r, u1, 1.0);
         tessellator.setColorRGBA_I(color, 0);
         tessellator.addVertexWithUV(x - r, y + 48.0, z + r, u1, 0.0);
         r += 0.25;
         u += 0.125F;
      }

      this.mc.getTextureManager().bindTexture(TextureHelper.RES_ITEM_GLINT);
      GL11.glEnable(3553);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glTranslatef(t / 20.0F, 0.0F, 0.0F);
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glMatrixMode(5888);
      tessellator.draw();
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glDisable(3553);
   }
}
