package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.gui.HudElementDeathMessages;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Port fiel de BountyTagRenderer (fisktag 1.7.10): etiqueta do alvo de bounty do modo
 * BountyHunt (ícone de caveira + distância em metros).
 * NOTA (1.21.1): RenderWorldLast vira RenderLevelStageEvent AFTER_SKY (translate pos-view
 * como nos demais renderers FT); func_98034_c = isInvisibleTo; func_145770_h
 * (isInRangeToRender3d) vira shouldRenderAtSqrDistance; a guarda func_71382_s (nome SRG
 * não confirmado — usada como guarda de render nos chamadores) vira !mc.isPaused(); o
 * fator de FOV via SHReflection é nulo no port (termo neutro 1.0); o offset de
 * Tessellator (func_78373_b) é embutido nas coordenadas dos vértices.
 */
@OnlyIn(Dist.CLIENT)
public enum BountyTagRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();

   BountyTagRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderLevelStageEvent event) {
      if (!this.mc.isPaused() && this.mc.level != null && this.mc.player != null) {
         FiskTagMatch match = FiskTagSession.get(this.mc.level).map(FiskTagSession::getMatch).orElse(null);
         if (match != null && match.getGamemode() == Gamemode.BOUNTYHUNT) {
            Entity target = FTPlayerData.getData(this.mc.player).getBountyEntity();
            Entity viewer = this.mc.getCameraEntity() != null ? this.mc.getCameraEntity() : this.mc.player;
            if (target != null && target.isAlive() && target != viewer && !target.isInvisibleTo(this.mc.player)) {
               float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
               double d0 = Mth.lerp(partialTicks, viewer.xo, viewer.getX());
               double d1 = Mth.lerp(partialTicks, viewer.yo, viewer.getY());
               double d2 = Mth.lerp(partialTicks, viewer.zo, viewer.getZ());
               ScoreTeam team;
               if (target.shouldRenderAtSqrDistance(target.distanceToSqr(d0, d1, d2))
                  && target instanceof LivingEntity living
                  && (team = ScoreTeam.get(living)) != null) {
                  double x = Mth.lerp(partialTicks, target.xo, target.getX());
                  double y = Mth.lerp(partialTicks, target.yo, target.getY()) + target.getBbHeight() + 0.3F;
                  double z = Mth.lerp(partialTicks, target.zo, target.getZ());
                  float dist = this.getDistance(x, y, z, viewer, partialTicks);
                  float fov = 1.0F;
                  float scale = Mth.sqrt(dist * 32.0F) / 500.0F * (1.0F + (fov - 1.0F) / 2.0F);
                  Optional<FiskTagConfig> config = FTMapData.get(this.mc.level).config();
                  String text = String.format(Locale.ROOT, "%.1f m", dist);
                  int color = config.flatMap(c -> Optional.ofNullable(team.fromConfig(c))).map(FTTeam::getUIColor).orElse(-1);
                  float size = 8.0F;
                  y += scale * (size + 4.0F);
                  PoseStack pose = event.getPoseStack();
                  Camera camera = this.mc.gameRenderer.getMainCamera();
                  Vec3 view = camera.getPosition();
                  pose.pushPose();
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  RenderSystem.disableDepthTest();
                  pose.translate(x - view.x, y - view.y, z - view.z);
                  pose.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
                  pose.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
                  pose.scale(-scale, -scale, scale);
                  Font font = this.mc.font;
                  pose.translate(-(size - 4.0F + font.width(text)) / 2.0F, 0.0F, 0.0F);
                  RenderSystem.setShaderTexture(0, HudElementDeathMessages.TYPE_ICONS);
                  pose.pushPose();
                  pose.translate(size / 12.0F, size / 12.0F, 0.0F);
                  this.drawIcon(pose.last().pose(), size, scale, color, 180);
                  RenderSystem.enableDepthTest();
                  this.drawIcon(pose.last().pose(), size, scale, color, 255);
                  pose.popPose();
                  pose.translate(4.0F + size, -font.lineHeight / 2.0F + 0.5F, 0.0F);
                  RenderSystem.disableDepthTest();
                  MultiBufferSource buffers = this.mc.renderBuffers().bufferSource();
                  font.drawInBatch(text, 0.0F, 0.0F, -2130706433, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 15728880);
                  RenderSystem.enableDepthTest();
                  font.drawInBatch(text, 0.0F, 0.0F, -1, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 15728880);
                  pose.popPose();
                  RenderSystem.enableDepthTest();
                  RenderSystem.disableBlend();
               }
            }
         }
      }
   }

   private void drawIcon(Matrix4f matrix, float size, float scale, int color, int alpha) {
      float outlineThickness = Math.min(20.0F * scale, size / 10.0F);
      float cr = (color >> 16 & 0xFF) / 255.0F;
      float cg = (color >> 8 & 0xFF) / 255.0F;
      float cb = (color & 0xFF) / 255.0F;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            float ox = i * outlineThickness;
            float oy = j * outlineThickness;
            buffer.addVertex(matrix, -size + ox, size + oy, 0.0F).setColor(0.0F, 0.0F, 0.0F, alpha / 255.0F).setUv(0.6666667F, 1.0F);
            buffer.addVertex(matrix, size + ox, size + oy, 0.0F).setColor(0.0F, 0.0F, 0.0F, alpha / 255.0F).setUv(1.0F, 1.0F);
            buffer.addVertex(matrix, size + ox, -size + oy, 0.0F).setColor(0.0F, 0.0F, 0.0F, alpha / 255.0F).setUv(1.0F, 0.0F);
            buffer.addVertex(matrix, -size + ox, -size + oy, 0.0F).setColor(0.0F, 0.0F, 0.0F, alpha / 255.0F).setUv(0.6666667F, 0.0F);
         }
      }

      buffer.addVertex(matrix, -size, size, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(0.6666667F, 1.0F);
      buffer.addVertex(matrix, size, size, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(1.0F, 1.0F);
      buffer.addVertex(matrix, size, -size, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(1.0F, 0.0F);
      buffer.addVertex(matrix, -size, -size, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(0.6666667F, 0.0F);
      RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader);
      BufferUploader.drawWithShader(buffer.build());
   }

   private float getDistance(double x, double y, double z, Entity entity2, float partialTicks) {
      float dx = (float)(x - Mth.lerp(partialTicks, entity2.xo, entity2.getX()));
      float dy = (float)(y - Mth.lerp(partialTicks, entity2.yo, entity2.getY()) - entity2.getEyeHeight());
      float dz = (float)(z - Mth.lerp(partialTicks, entity2.zo, entity2.getZ()));
      return Mth.sqrt(dx * dx + dy * dy + dz * dz);
   }
}
