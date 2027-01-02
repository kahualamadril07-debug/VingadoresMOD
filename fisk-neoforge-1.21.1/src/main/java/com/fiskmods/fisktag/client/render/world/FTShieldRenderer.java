package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.fisktag.common.interaction.InteractionPlaceShield;
import com.fiskmods.fisktag.client.render.shader.ShieldShader;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Port fiel de FTShieldRenderer (fisktag 1.7.10, enum): barreiras da partida + vida + prévia de colocação.
 *
 * <p>NOTA (1.21.1): RenderWorldLastEvent vira RenderLevelStageEvent (AFTER_ENTITIES); o translate
 * (-view) do GL imediato vira translate(pos-view) na PoseStack. O ShieldShader (ShaderProgram)
 * portado no lote F9k (ShaderInstance core via RegisterShadersEvent): start/setTime antes do
 * loop, setAR/setSize em drawShield e stop ao fim, como no original. Os quads viram
 * BufferBuilder com matriz explícita + drawWithShader
 * (molde CachedImage); RenderHelper/setupRenderLightning e os toggles de cull/depth do GL imediato
 * são omitidos (pipeline). O subHit do MovingObjectPosition do 1.7 não existe no hit moderno.
 * renderHealth: o HealthBarRenderer do port desenha sem matriz de pose — billboard/escala via
 * PoseStack podem não afetar a barra (revisão visual).</p>
 */
public enum FTShieldRenderer {
   INSTANCE;

   private static final int[] ROT_MATRIX = new int[]{0, 0, 0, 2, 1, -1, 0};
   private final Minecraft mc = Minecraft.getInstance();

   @SubscribeEvent
   public void onRenderWorldLast(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
         return;
      }

      Level world = this.mc.level;
      if (world == null) {
         return;
      }

      float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      PoseStack pose = event.getPoseStack();
      Camera camera = this.mc.gameRenderer.getMainCamera();
      Vec3 view = camera.getPosition();
      Frustum frustum = event.getFrustum();
      FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
      if (match != null) {
         LivingEntity player = this.mc.player;
         if (!match.shields.isEmpty()) {
            ShieldShader shader = SHResourceHandler.getShieldShader();
            if (shader != null) {
               shader.start();
               shader.setTime(((player != null ? player.tickCount : 0) + partialTicks) / 20.0F);
            }
            for (ShieldBarrier shield : match.shields) {
               if (frustum.isVisible(shield.getRenderBounds())) {
                  float h = shield.getHeight() / 2.0F;
                  pose.pushPose();
                  pose.translate((float)(shield.pos.x - view.x), (float)(shield.pos.y - view.y) + h, (float)(shield.pos.z - view.z));
                  pose.mulPose(Axis.YP.rotationDegrees(90 * ROT_MATRIX[shield.facing.ordinal()]));
                  this.drawShield(shield, shield.getColor(world), shader, partialTicks, pose);
                  pose.popPose();
               }
            }

            if (shader != null) {
               shader.stop();
            }

            if (player != null && !this.mc.options.getCameraType().isFirstPerson()) {
               for (ShieldBarrier shield : match.shields) {
                  if (frustum.isVisible(shield.getRenderBounds())) {
                     double dist = shield.pos.distanceToSqr(player.getX(), player.getY(), player.getZ());
                     double range = 64.0;
                     if (!(dist > range * range)) {
                        float h = shield.getHeight() / 2.0F;
                        pose.pushPose();
                        pose.translate((float)(shield.pos.x - view.x), (float)(shield.pos.y - view.y) + h * 2.5F, (float)(shield.pos.z - view.z));
                        this.renderHealth(shield, shield.getUIColor(world), partialTicks, pose, camera);
                        pose.popPose();
                     }
                  }
               }
            }
         }

         if (player != null
            && player.getMainHandItem().isEmpty()
            && FTPlayerData.getData((net.minecraft.world.entity.player.Player)player).shieldCooldown <= 0) {
            HitResult mop = this.mc.hitResult;
            Hero hero = HeroTracker.get(player);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(player, FTModifiers.SHIELD)) != null) {
               if (mop == null || mop.getType() != HitResult.Type.BLOCK) {
                  Vec3 look = player.getViewVector(partialTicks);
                  Vec3 src = Vectors.getPosition(player, partialTicks)
                     .add(look.x * 3.0, look.y * 3.0 + Vectors.getOffset(player), look.z * 3.0);
                  Vec3 dst = src.add(0.0, -e.get(PowerProperty.MAX_HEIGHT), 0.0);
                  mop = world.clip(new ClipContext(src, dst, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
               }

               if (mop instanceof BlockHitResult blockHit) {
                  int color = ScoreTeam.optional(player).map(FTTeam::getGameColor, 16777215);
                  Vec3 loc = blockHit.getLocation();
                  this.drawPreview(player, e, color, loc.x, loc.y + 0.5, loc.z, partialTicks, pose, view);
               }
            }
         }
      }
   }

   private void drawPreview(LivingEntity entity, ModifierEntry e, int color, double x, double y, double z, float partialTicks, PoseStack pose, Vec3 view) {
      var dir = InteractionPlaceShield.getFacing(entity);
      float w = e.get(PowerProperty.MAX_WIDTH) / 2.0F;
      float h = e.get(PowerProperty.MAX_HEIGHT);
      float t = entity.tickCount + partialTicks;
      int a = Math.round(80.0F + 20.0F * Mth.sin((float)Math.PI * t / 10.0F));
      int r = (color >> 16) & 255;
      int g = (color >> 8) & 255;
      int b = color & 255;
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(770, 32772);
      // fiel: glBlendFunc(SRC_ALPHA, SRC_ALPHA_SATURATE) sobre o quad da prévia
      Matrix4f matrix = pose.last().pose();
      float dx = (float)(x - view.x);
      float dy = (float)(y - view.y);
      float dz = (float)(z - view.z);
      float ox = dir.getNormal().getX() * w;
      float oz = dir.getNormal().getZ() * w;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex(matrix, dx - oz, dy + h, dz - ox).setColor(r, g, b, a);
      buffer.addVertex(matrix, dx + oz, dy + h, dz + ox).setColor(r, g, b, a);
      buffer.addVertex(matrix, dx + oz, dy - 0.5F, dz + ox).setColor(r, g, b, a);
      buffer.addVertex(matrix, dx - oz, dy - 0.5F, dz - ox).setColor(r, g, b, a);
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.disableBlend();
      RenderSystem.blendFunc(770, 771);
   }

   private void renderHealth(ShieldBarrier shield, int color, float partialTicks, PoseStack pose, Camera camera) {
      float scale = 0.0125F;
      float opacity = 0.3F;
      int h = 30;
      if (shield.healthDisplayTicks > 0) {
         float t = shield.healthDisplayTicks - partialTicks;
         t = FiskMath.animate(t, 60.0F, 0.0F, 10.0F, 4.0F);
         opacity += 0.7F * FiskMath.curve(t);
      }

      pose.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
      pose.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
      pose.scale(-scale, -scale, scale);
      shield.getRenderer().render(0.0F, -h / 2, 0.0F, h, color, opacity);
   }

   private void drawShield(ShieldBarrier shield, int color, ShieldShader shader, float partialTicks, PoseStack pose) {
      float w = shield.getWidth() / 2.0F;
      float h = shield.getHeight() / 2.0F;
      float t = SHRenderHelper.interpolate(shield.timer, shield.prevTimer);
      float opacity = 1.0F;
      if (shield.isDestroyed()) {
         opacity *= t;
      } else {
         double c4 = Math.PI * 2.0 / 3.0;
         opacity *= (float)(t == 0.0F ? 0.0 : (t == 1.0F ? 1.0 : Math.pow(2.0, -10.0F * t) * Math.sin((t * 10.0F - 0.75) * c4) + 1.0));
         opacity *= 0.4F + 0.6F * shield.getHealth() / shield.getMaxHealth();
         t = Math.min(t * 3.0F, 1.0F);
         w *= t * t * t;
      }

      if (shield.damageFlash > 0) {
         t = (shield.damageFlash - partialTicks) / 6.0F;
         opacity *= 1.0F - 0.2F * Mth.sin((float)Math.PI * t * 3.0F) - 0.2F * Mth.sin((float)Math.PI * t);
      }

      float bx = 0.3F;
      float by = 0.5F;
      float indent = 0.3F;
      float xbendLength = Mth.sqrt(bx * bx * w * w + indent * indent) / w;
      float ybendLength = Mth.sqrt(by * by * h * h + indent * indent) / h;
      float totU = 2.0F + xbendLength * 2.0F;
      float totV = 2.0F + ybendLength * 2.0F;
      float ux = xbendLength / totU;
      float uy = ybendLength / totV;
      bx++;
      by++;
      if (shader != null) {
         shader.setAR(w / h * totU / totV);
         shader.setSize(5.0F * h);
      }

      int a = Math.round(255.0F * opacity);
      int r = (color >> 16) & 255;
      int g = (color >> 8) & 255;
      int b = color & 255;
      Matrix4f matrix = pose.last().pose();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(matrix, -w, h, 0.0F).setColor(r, g, b, a).setUv(ux, 1.0F - uy);
      buffer.addVertex(matrix, w, h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, 1.0F - uy);
      buffer.addVertex(matrix, w, -h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, uy);
      buffer.addVertex(matrix, -w, -h, 0.0F).setColor(r, g, b, a).setUv(ux, uy);
      buffer.addVertex(matrix, -w * bx, h, indent).setColor(r, g, b, a).setUv(0.0F, 1.0F - uy);
      buffer.addVertex(matrix, -w, h, 0.0F).setColor(r, g, b, a).setUv(ux, 1.0F - uy);
      buffer.addVertex(matrix, -w, -h, 0.0F).setColor(r, g, b, a).setUv(ux, uy);
      buffer.addVertex(matrix, -w * bx, -h, indent).setColor(r, g, b, a).setUv(0.0F, uy);
      buffer.addVertex(matrix, w * bx, h, indent).setColor(r, g, b, a).setUv(1.0F, 1.0F - uy);
      buffer.addVertex(matrix, w, h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, 1.0F - uy);
      buffer.addVertex(matrix, w, -h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, uy);
      buffer.addVertex(matrix, w * bx, -h, indent).setColor(r, g, b, a).setUv(1.0F, uy);
      buffer.addVertex(matrix, -w, h, 0.0F).setColor(r, g, b, a).setUv(ux, 1.0F - uy);
      buffer.addVertex(matrix, w, h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, 1.0F - uy);
      buffer.addVertex(matrix, w, h * by, indent).setColor(r, g, b, a).setUv(1.0F - ux, 1.0F);
      buffer.addVertex(matrix, -w, h * by, indent).setColor(r, g, b, a).setUv(ux, 1.0F);
      buffer.addVertex(matrix, -w, -h, 0.0F).setColor(r, g, b, a).setUv(ux, uy);
      buffer.addVertex(matrix, w, -h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, uy);
      buffer.addVertex(matrix, w, -h * by, indent).setColor(r, g, b, a).setUv(1.0F - ux, 0.0F);
      buffer.addVertex(matrix, -w, -h * by, indent).setColor(r, g, b, a).setUv(ux, 0.0F);
      BufferUploader.drawWithShader(buffer.build());

      buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(matrix, -w, h, 0.0F).setColor(r, g, b, a).setUv(ux, 1.0F - uy);
      buffer.addVertex(matrix, -w * bx, h, indent).setColor(r, g, b, a).setUv(0.0F, 1.0F - uy);
      buffer.addVertex(matrix, -w, h * by, indent).setColor(r, g, b, a).setUv(ux, 1.0F);
      buffer.addVertex(matrix, w, h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, 1.0F - uy);
      buffer.addVertex(matrix, w * bx, h, indent).setColor(r, g, b, a).setUv(1.0F, 1.0F - uy);
      buffer.addVertex(matrix, w, h * by, indent).setColor(r, g, b, a).setUv(1.0F - ux, 1.0F);
      buffer.addVertex(matrix, -w, -h, 0.0F).setColor(r, g, b, a).setUv(ux, uy);
      buffer.addVertex(matrix, -w * bx, -h, indent).setColor(r, g, b, a).setUv(0.0F, uy);
      buffer.addVertex(matrix, -w, -h * by, indent).setColor(r, g, b, a).setUv(ux, 0.0F);
      buffer.addVertex(matrix, w, -h, 0.0F).setColor(r, g, b, a).setUv(1.0F - ux, uy);
      buffer.addVertex(matrix, w * bx, -h, indent).setColor(r, g, b, a).setUv(1.0F, uy);
      buffer.addVertex(matrix, w, -h * by, indent).setColor(r, g, b, a).setUv(1.0F - ux, 0.0F);
      BufferUploader.drawWithShader(buffer.build());
   }
}
