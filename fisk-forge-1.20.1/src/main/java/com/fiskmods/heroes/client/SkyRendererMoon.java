package com.fiskmods.heroes.client;

import com.fiskmods.heroes.common.world.WorldProviderMoon;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import com.fiskmods.heroes.client.compat.GLAllocation;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.IRenderHandler;
import com.fiskmods.heroes.client.compat.GL11;

public class SkyRendererMoon extends IRenderHandler {
   private static final ResourceLocation locationMoonPhasesPng = new ResourceLocation("textures/environment/moon_phases.png");
   private static final ResourceLocation SUN = new ResourceLocation("textures/environment/sun.png");
   private static final ResourceLocation locationCloudsPng = new ResourceLocation("textures/environment/clouds.png");
   private static final ResourceLocation locationEndSkyPng = new ResourceLocation("textures/environment/end_sky.png");
   private static final ResourceLocation EARTH = new ResourceLocation("fiskheroes", "textures/environment/earth.png");
   private int starGLCallList;
   private int glSkyList;
   private int glSkyList2;
   private boolean init;

   public SkyRendererMoon() {
   }

   private void init() {
      this.starGLCallList = GLAllocation.generateDisplayLists(3);
      GL11.glPushMatrix();
      GL11.glNewList(this.starGLCallList, 4864);
      this.renderStars();
      GL11.glEndList();
      GL11.glPopMatrix();
      Tessellator tessellator = Tessellator.instance;
      this.glSkyList = this.starGLCallList + 1;
      GL11.glNewList(this.glSkyList, 4864);
      byte b2 = 64;
      int i = 256 / b2 + 2;
      float f = 16.0F;

      for (int j = -b2 * i; j <= b2 * i; j += b2) {
         for (int k = -b2 * i; k <= b2 * i; k += b2) {
            tessellator.startDrawingQuads();
            tessellator.addVertex(j + 0, f, k + 0);
            tessellator.addVertex(j + b2, f, k + 0);
            tessellator.addVertex(j + b2, f, k + b2);
            tessellator.addVertex(j + 0, f, k + b2);
            tessellator.draw();
         }
      }

      GL11.glEndList();
      this.glSkyList2 = this.starGLCallList + 2;
      GL11.glNewList(this.glSkyList2, 4864);
      f = -16.0F;
      tessellator.startDrawingQuads();

      for (int var8 = -b2 * i; var8 <= b2 * i; var8 += b2) {
         for (int k = -b2 * i; k <= b2 * i; k += b2) {
            tessellator.addVertex(var8 + b2, f, k + 0);
            tessellator.addVertex(var8 + 0, f, k + 0);
            tessellator.addVertex(var8 + 0, f, k + b2);
            tessellator.addVertex(var8 + b2, f, k + b2);
         }
      }

      tessellator.draw();
      GL11.glEndList();
   }

   private void renderStars() {
      Random random = new Random(10842L);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();

      for (int i = 0; i < 12000; i++) {
         double d0 = random.nextFloat() * 2.0F - 1.0F;
         double d1 = random.nextFloat() * 2.0F - 1.0F;
         double d2 = random.nextFloat() * 2.0F - 1.0F;
         double d3 = 0.15F + random.nextFloat() * 0.1F;
         double d4 = d0 * d0 + d1 * d1 + d2 * d2;
         if (d4 < 1.0 && d4 > 0.01) {
            d4 = 1.0 / Math.sqrt(d4);
            d0 *= d4;
            d1 *= d4;
            d2 *= d4;
            double d5 = d0 * 100.0;
            double d6 = d1 * 100.0;
            double d7 = d2 * 100.0;
            double d8 = Math.atan2(d0, d2);
            double d9 = Math.sin(d8);
            double d10 = Math.cos(d8);
            double d11 = Math.atan2(Math.sqrt(d0 * d0 + d2 * d2), d1);
            double d12 = Math.sin(d11);
            double d13 = Math.cos(d11);
            double d14 = random.nextDouble() * Math.PI * 2.0;
            double d15 = Math.sin(d14);
            double d16 = Math.cos(d14);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, random.nextInt(100) * random.nextFloat() / 255.0F);

            for (int j = 0; j < 4; j++) {
               double d17 = 0.0;
               double d18 = ((j & 2) - 1) * d3;
               double d19 = ((j + 1 & 2) - 1) * d3;
               double d20 = d18 * d16 - d19 * d15;
               double d21 = d19 * d16 + d18 * d15;
               double d22 = d20 * d12 + d17 * d13;
               double d23 = d17 * d12 - d20 * d13;
               double d24 = d23 * d9 - d21 * d10;
               double d25 = d21 * d9 + d23 * d10;
               tessellator.addVertex(d5 + d24, d6 + d22, d7 + d25);
            }
         }
      }

      tessellator.draw();
   }

   public void render(float partialTicks, ClientLevel world, Minecraft mc) {
      if (!this.init) {
         this.init();
         this.init = true;
      }

      Tessellator tessellator = Tessellator.instance;
      float cycle = WorldProviderMoon.cycle(world.getDayTime(), partialTicks);
      float angle = world.getCelestialAngle(partialTicks);
      float w = 30.0F;
      GL11.glPushMatrix();
      GL11.glDepthMask(false);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glDisable(3553);
      RenderHelper.disableStandardItemLighting();
      GL11.glRotatef(250.0F, 1.0F, 0.0F, 0.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(-25.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(180.0F + angle * 360.0F, 0.0F, 0.0F, 1.0F);
      GL11.glDisable(3553);
      GL11.glCallList(this.starGLCallList);
      GL11.glEnable(3553);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glBlendFunc(770, 32772);
      mc.getTextureManager().bindTexture(SUN);
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-w, 100.0, -w, 0.0, 0.0);
      tessellator.addVertexWithUV(w, 100.0, -w, 1.0, 0.0);
      tessellator.addVertexWithUV(w, 100.0, w, 1.0, 1.0);
      tessellator.addVertexWithUV(-w, 100.0, w, 0.0, 1.0);
      tessellator.draw();
      GL11.glBlendFunc(770, 771);
      GL11.glPopMatrix();
      float rotation = (cycle / 8.0F - cycle) % 1.0F;
      float clouds = (cycle / 8.0F - cycle - cycle / 6.0F) % 1.0F;
      float shadow = (cycle / 8.0F * 2.0F + 1.0F) % 2.0F;
      float res = 0.375F;
      float minV = 0.0F;
      float maxV = 0.25F;
      float minU = rotation;
      float maxU = rotation + res;
      float minX = Math.max(1.0F - shadow, 0.0F);
      float maxX = Math.min(2.0F - shadow, 1.0F);
      w = 15.0F;
      mc.getTextureManager().bindTexture(EARTH);
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-w, -100.0, w, maxU, minV);
      tessellator.addVertexWithUV(w, -100.0, w, minU, minV);
      tessellator.addVertexWithUV(w, -100.0, -w, minU, maxV);
      tessellator.addVertexWithUV(-w, -100.0, -w, maxU, maxV);
      tessellator.draw();
      minV += 0.5F;
      maxV += 0.5F;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.8F);
      tessellator.addVertexWithUV(-w, -100.0, w, clouds + res, minV);
      tessellator.addVertexWithUV(w, -100.0, w, clouds, minV);
      tessellator.addVertexWithUV(w, -100.0, -w, clouds, maxV);
      tessellator.addVertexWithUV(-w, -100.0, -w, clouds + res, maxV);
      tessellator.draw();
      minV -= 0.25F;
      maxV -= 0.25F;
      maxX = 1.0F - maxX;
      minU += minX * res;
      maxU -= maxX * res;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.9F);
      tessellator.addVertexWithUV(-w + w * maxX * 2.0F, -100.0, w, maxU, minV);
      tessellator.addVertexWithUV(w - w * minX * 2.0F, -100.0, w, minU, minV);
      tessellator.addVertexWithUV(w - w * minX * 2.0F, -100.0, -w, minU, maxV);
      tessellator.addVertexWithUV(-w + w * maxX * 2.0F, -100.0, -w, maxU, maxV);
      tessellator.draw();
      minU = 0.0F;
      maxU = res;
      minV += 0.5F;
      maxV += 0.5F;
      GL11.glBlendFunc(770, 32772);
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-w, -100.0, w, maxU, minV);
      tessellator.addVertexWithUV(w, -100.0, w, minU, minV);
      tessellator.addVertexWithUV(w, -100.0, -w, minU, maxV);
      tessellator.addVertexWithUV(-w, -100.0, -w, maxU, maxV);
      tessellator.draw();
      GL11.glBlendFunc(770, 771);
      GL11.glPopMatrix();
      GL11.glDisable(3553);
      double d = mc.player.getPosition(partialTicks).y - (mc.theWorld.getHorizon() * 0.0 + 100.0);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
      if (d < 0.0) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 12.0F, 0.0F);
         GL11.glCallList(this.glSkyList2);
         GL11.glPopMatrix();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, -((float)(d - 16.0)), 0.0F);
      GL11.glCallList(this.glSkyList2);
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      GL11.glDepthMask(true);
   }
}
