package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.client.gui.HudElementControlPoint;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.heroes.client.gui.nodes.Node;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.shader.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Port fiel de ControlPointRenderer (fisktag 1.7.10): feixe de luz + círculo de captura
 * dos pontos de controle e o ícone billboard central.
 * NOTA (1.21.1): RenderWorldLast vira RenderLevelStageEvent AFTER_SKY (pose relativa à
 * câmera — translate(pos-view) como nos demais renderers FT); os toggles de estado GL
 * (blend aditivo 770/32772, shade model, depth mask) viram RenderSystem onde há
 * equivalente e são omitidos onde não há (molde FTShieldRenderer); a matriz de textura
 * do glint (GL_TEXTURE matrix mode) é embutida nos UVs (u'=u*scale+tx, v'=v*scale+ty);
 * o fator de FOV via SHReflection (fovModifierHand) é nulo no port — termo neutro 1.0.
 */
@OnlyIn(Dist.CLIENT)
public enum ControlPointRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();

   ControlPointRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
         return;
      }

      Level world = this.mc.level;
      if (world == null || this.mc.player == null) {
         return;
      }

      FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
      if (match == null || match.controlPoints.isEmpty()) {
         return;
      }

      float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      PoseStack pose = event.getPoseStack();
      Camera camera = this.mc.gameRenderer.getMainCamera();
      Vec3 view = camera.getPosition();
      com.mojang.blaze3d.systems.RenderSystem.enableBlend();
      com.mojang.blaze3d.systems.RenderSystem.blendFunc(770, 32772);
      pose.pushPose();
      pose.translate(-view.x, -view.y, -view.z);

      for (ControlPoint point : match.controlPoints) {
         double x = point.coords.getX() + 0.5;
         double z = point.coords.getZ() + 0.5;
         float t = (this.mc.player.tickCount + partialTicks + point.index * 200) / 20.0F;
         float fade = SHRenderHelper.interpolate(point.captureFade, point.prevCaptureFade);
         int color = point.getColor(world);
         int color0 = color;
         int color1 = color;
         if (fade > 0.0F) {
            color1 = color;
            color0 = point.getColor(world, point.prevCaptured);
            color = SHRenderHelper.blend(color0, color1, fade);
         }

         this.drawBeam(color, fade, x, point.coords.getY(), z, t, pose.last().pose());
         this.drawCircle(point, color, color1, fade, x, point.coords.getY(), z, point.info.getRange(), t, pose.last().pose());
      }

      pose.popPose();
      com.mojang.blaze3d.systems.RenderSystem.blendFunc(770, 771);

      for (ControlPoint point : match.controlPoints) {
         String text = point.type.getLocalizedIcon();
         float dist = this.getDistance(point, this.mc.player, partialTicks);
         float fov = 1.0F;
         float scale = Mth.sqrt(dist * 8.0F) / 150.0F * (1.0F + (fov - 1.0F) / 2.0F);
         pose.pushPose();
         pose.translate(
            point.coords.getX() + 0.5 - view.x, point.coords.getY() + 1.5 - view.y, point.coords.getZ() + 0.5 - view.z
         );
         pose.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
         pose.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
         pose.scale(-scale, -scale, scale);
         com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
         int c = point.getColor(world);
         Matrix4f matrix = pose.last().pose();
         Node.drawHexagon(matrix, 0.6F, 0.0F, c, c, 80, 80);
         Node.drawHexagon(matrix, 0.5F, -0.1F, 0, 0, 40, 40);
         pose.pushPose();
         Font font = this.mc.font;
         pose.translate(-font.width(text) / 2.0F + 0.5F, -font.lineHeight / 2.0F + 0.5F, 0.0F);
         MultiBufferSource buffers = this.mc.renderBuffers().bufferSource();
         com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
         font.drawInBatch(text, 0.0F, 0.0F, -2130706433, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 15728880);
         com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
         font.drawInBatch(text, 0.0F, 0.0F, -1, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 15728880);
         pose.popPose();
         pose.popPose();
      }

      com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
      com.mojang.blaze3d.systems.RenderSystem.disableBlend();
   }

   private float getDistance(ControlPoint point, Entity entity, float partialTicks) {
      float dx = (float)(point.coords.getX() + 0.5 - Mth.lerp(partialTicks, entity.xo, entity.getX()));
      float dy = (float)(point.coords.getY() + 1.5 - Mth.lerp(partialTicks, entity.yo, entity.getY()) - entity.getEyeHeight());
      float dz = (float)(point.coords.getZ() + 0.5 - Mth.lerp(partialTicks, entity.zo, entity.getZ()));
      return Mth.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private void drawCircle(
      ControlPoint point, int color, int color1, float fade, double x, double y, double z, double r, float t, Matrix4f matrix
   ) {
      int corners = point.info.getEdges();
      float angle = (float)Math.toRadians(360.0F / corners);
      double x0 = (Mth.cos(angle) + 1.0F) / 2.0F;
      double z0 = Mth.sin(angle) / 2.0F;
      r /= Mth.sqrt((float)(x0 * x0 + z0 * z0));
      r += 0.01;
      int aDelta = Math.round(Mth.cos(t * 3.0F) * 20.0F);
      float h = point.info.getHeight() / 2.0F + Mth.sin(t * 4.0F) * 0.1F;
      double r1 = r + 0.3;
      y += 0.01;
      float cr = (color >> 16 & 0xFF) / 255.0F;
      float cg = (color >> 8 & 0xFF) / 255.0F;
      float cb = (color & 0xFF) / 255.0F;

      for (int j = 0; j < (fade > 0.0F ? 2 : 1); j++) {
         double y1 = y + j;
         double r0 = j > 0 ? r * fade * 3.0 : r;
         int c = j > 0 ? color1 : color;
         float fr = (c >> 16 & 0xFF) / 255.0F;
         float fg = (c >> 8 & 0xFF) / 255.0F;
         float fb = (c & 0xFF) / 255.0F;
         int rimAlpha = j > 0 ? Math.round(Mth.sin((float)Math.PI * fade) * 190.0F) : 80;
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
         buffer.addVertex(matrix, (float)x, (float)y1, (float)z).setColor(fr, fg, fb, 0.0F);

         for (int i = 0; i <= corners; i++) {
            float a = (i - 0.5F) * angle;
            double xPos = x + Mth.cos(a) * r0;
            double zPos = z + Mth.sin(a) * r0;
            buffer.addVertex(matrix, (float)xPos, (float)y1, (float)zPos).setColor(fr, fg, fb, rimAlpha / 255.0F);
         }

         buffer.addVertex(matrix, (float)x, (float)y1, (float)z).setColor(fr, fg, fb, 0.0F);
         com.mojang.blaze3d.systems.RenderSystem.setShader(com.mojang.blaze3d.shaders.GameRenderer::getPositionColorShader);
         BufferUploader.drawWithShader(buffer.build());
      }

      r *= 2.5;
      float tx = t / 20.0F;
      float ty = Mth.sin(t / 2.0F) * 0.2F;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

      for (int i = 0; i < corners; i++) {
         float u0 = (float)i / corners;
         float u1 = (i + 1.0F) / corners;
         double xo0 = Mth.cos((i - 0.5F) * angle);
         double zo0 = Mth.sin((i - 0.5F) * angle);
         double xo1 = Mth.cos((i + 0.5F) * angle);
         double zo1 = Mth.sin((i + 0.5F) * angle);
         buffer.addVertex(matrix, (float)(x + xo0 * r), (float)y, (float)(z + zo0 * r))
            .setColor(cr, cg, cb, (100 + aDelta) / 255.0F).setUv(u0 * (float)r + tx, 1.0F * (float)r + ty);
         buffer.addVertex(matrix, (float)(x + xo1 * r), (float)y, (float)(z + zo1 * r))
            .setColor(cr, cg, cb, (100 + aDelta) / 255.0F).setUv(u1 * (float)r + tx, 1.0F * (float)r + ty);
         buffer.addVertex(matrix, (float)(x + xo1 * r), (float)(y + h), (float)(z + zo1 * r))
            .setColor(cr, cg, cb, 0.0F).setUv(u1 * (float)r + tx, 0.0F * (float)r + ty);
         buffer.addVertex(matrix, (float)(x + xo0 * r), (float)(y + h), (float)(z + zo0 * r))
            .setColor(cr, cg, cb, 0.0F).setUv(u0 * (float)r + tx, 0.0F * (float)r + ty);
         buffer.addVertex(matrix, (float)(x + xo0 * r), (float)y, (float)(z + zo0 * r))
            .setColor(cr, cg, cb, (180 + aDelta) / 255.0F).setUv(u0 * (float)r + tx, 1.0F * (float)r + ty);
         buffer.addVertex(matrix, (float)(x + xo1 * r), (float)y, (float)(z + zo1 * r))
            .setColor(cr, cg, cb, (180 + aDelta) / 255.0F).setUv(u1 * (float)r + tx, 1.0F * (float)r + ty);
         buffer.addVertex(matrix, (float)(x + xo1 * r1), (float)y, (float)(z + zo1 * r1))
            .setColor(cr, cg, cb, 0.0F).setUv(u1 * (float)r + tx, 0.0F * (float)r + ty);
         buffer.addVertex(matrix, (float)(x + xo0 * r1), (float)y, (float)(z + zo0 * r1))
            .setColor(cr, cg, cb, 0.0F).setUv(u0 * (float)r + tx, 0.0F * (float)r + ty);
      }

      com.mojang.blaze3d.systems.RenderSystem.setShader(com.mojang.blaze3d.shaders.GameRenderer::getPositionTexColorShader);
      com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, TextureHelper.RES_ITEM_GLINT);
      BufferUploader.drawWithShader(buffer.build());
   }

   private void drawBeam(int color, float fade, double x, double y, double z, float t, Matrix4f matrix) {
      float r = 0.375F * (1.0F + FiskMath.curve(Mth.sin((float)Math.PI * fade)) * 0.5F);
      float u = 0.0F;
      float tx = t / 20.0F;
      float cr = (color >> 16 & 0xFF) / 255.0F;
      float cg = (color >> 8 & 0xFF) / 255.0F;
      float cb = (color & 0xFF) / 255.0F;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

      for (int i = 0; i < 4; i++) {
         float u0 = 0.0F + u;
         float u1 = 0.25F + u;
         buffer.addVertex(matrix, (float)(x - r), (float)(y + 48.0), (float)(z + r))
            .setColor(cr, cg, cb, 0.0F).setUv(u0 * 0.5F + tx, 0.0F);
         buffer.addVertex(matrix, (float)(x - r), (float)y, (float)(z + r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u0 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x + r), (float)y, (float)(z + r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u1 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x + r), (float)(y + 48.0), (float)(z + r))
            .setColor(cr, cg, cb, 0.0F).setUv(u1 * 0.5F + tx, 0.0F);
         u0 = u1;
         u1 += 0.25F;
         buffer.addVertex(matrix, (float)(x + r), (float)(y + 48.0), (float)(z + r))
            .setColor(cr, cg, cb, 0.0F).setUv(u0 * 0.5F + tx, 0.0F);
         buffer.addVertex(matrix, (float)(x + r), (float)y, (float)(z + r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u0 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x + r), (float)y, (float)(z - r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u1 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x + r), (float)(y + 48.0), (float)(z - r))
            .setColor(cr, cg, cb, 0.0F).setUv(u1 * 0.5F + tx, 0.0F);
         u0 = u1;
         u1 += 0.25F;
         buffer.addVertex(matrix, (float)(x + r), (float)(y + 48.0), (float)(z - r))
            .setColor(cr, cg, cb, 0.0F).setUv(u0 * 0.5F + tx, 0.0F);
         buffer.addVertex(matrix, (float)(x + r), (float)y, (float)(z - r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u0 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x - r), (float)y, (float)(z - r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u1 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x - r), (float)(y + 48.0), (float)(z - r))
            .setColor(cr, cg, cb, 0.0F).setUv(u1 * 0.5F + tx, 0.0F);
         u0 = u1;
         u1 += 0.25F;
         buffer.addVertex(matrix, (float)(x - r), (float)(y + 48.0), (float)(z - r))
            .setColor(cr, cg, cb, 0.0F).setUv(u0 * 0.5F + tx, 0.0F);
         buffer.addVertex(matrix, (float)(x - r), (float)y, (float)(z - r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u0 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x - r), (float)y, (float)(z + r))
            .setColor(cr, cg, cb, 32 / 255.0F).setUv(u1 * 0.5F + tx, 0.5F);
         buffer.addVertex(matrix, (float)(x - r), (float)(y + 48.0), (float)(z + r))
            .setColor(cr, cg, cb, 0.0F).setUv(u1 * 0.5F + tx, 0.0F);
         r += 0.25F;
         u += 0.125F;
      }

      com.mojang.blaze3d.systems.RenderSystem.setShader(com.mojang.blaze3d.shaders.GameRenderer::getPositionTexColorShader);
      com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, TextureHelper.RES_ITEM_GLINT);
      BufferUploader.drawWithShader(buffer.build());
   }
}
