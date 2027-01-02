package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.EliminationMap;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Port fiel de EliminationTagRenderer (fisktag 1.7.10): etiquetas de eliminações do
 * modo Resurgence (cabeças das vítimas + fundo na cor do time + texto MVP).
 * NOTA (1.21.1): RenderWorldLast vira RenderLevelStageEvent AFTER_SKY (translate pos-view
 * como nos demais renderers FT); func_98034_c = isInvisibleTo; func_145770_h
 * (isInRangeToRender3d) vira shouldRenderAtSqrDistance; func_142014_c (isOnSameTeam)
 * vira isAlliedTo (mesma adjudicação do port); a guarda func_71382_s (nome SRG não
 * confirmado — usada como guarda de render nos chamadores) vira !mc.isPaused(); o
 * fator de FOV via SHReflection é nulo no port (termo neutro 1.0); AngelicaCompat não
 * existe no port — o ramo Angelica (fundo sólido) é omitido e vale sempre o fundo em
 * gradiente; a textura de pele moderna vem de AbstractClientPlayer.getSkin().
 */
@OnlyIn(Dist.CLIENT)
public enum EliminationTagRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();

   EliminationTagRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderLevelStageEvent event) {
      if (!this.mc.isPaused()) {
         Level world = this.mc.level;
         if (world == null || this.mc.player == null) {
            return;
         }

         FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
         if (match != null && match.getGamemode() == Gamemode.RESURGENCE) {
            Optional<FiskTagConfig> config = FTMapData.get(world).config();
            List<EliminationTagRenderer.PlayerEntry> list = EliminationTagRenderer.PlayerEntry.list((net.minecraft.client.multiplayer.ClientLevel)world, match);
            if (!list.isEmpty()) {
               int maxRed = list.stream().filter(t -> ScoreTeam.RED.isMember(t.entity)).mapToInt(t -> t.eliminations.size()).max().orElse(0);
               int maxBlue = list.stream().filter(t -> ScoreTeam.BLUE.isMember(t.entity)).mapToInt(t -> t.eliminations.size()).max().orElse(0);
               Entity viewer = this.mc.getCameraEntity() != null ? this.mc.getCameraEntity() : this.mc.player;
               float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
               double d0 = Mth.lerp(partialTicks, viewer.xo, viewer.getX());
               double d1 = Mth.lerp(partialTicks, viewer.yo, viewer.getY());
               double d2 = Mth.lerp(partialTicks, viewer.zo, viewer.getZ());
               PoseStack pose = event.getPoseStack();
               Camera camera = this.mc.gameRenderer.getMainCamera();
               Vec3 view = camera.getPosition();
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();

               for (EliminationTagRenderer.PlayerEntry e : list) {
                  ScoreTeam team;
                  if (e.entity != viewer
                     && !e.entity.isInvisibleTo(this.mc.player)
                     && e.entity.shouldRenderAtSqrDistance(e.entity.distanceToSqr(d0, d1, d2))
                     && (team = ScoreTeam.get(e.entity)) != null) {
                     double x = Mth.lerp(partialTicks, e.entity.xo, e.entity.getX());
                     double y = Mth.lerp(partialTicks, e.entity.yo, e.entity.getY()) + e.entity.getBbHeight() + 0.3F;
                     double z = Mth.lerp(partialTicks, e.entity.zo, e.entity.getZ());
                     float dist = this.getDistance(x, y, z, viewer, partialTicks);
                     float fov = 1.0F;
                     float scale = Mth.sqrt(dist * 32.0F) / 500.0F * (1.0F + (fov - 1.0F) / 2.0F);
                     int color = config.flatMap(c -> Optional.ofNullable(team.fromConfig(c))).map(FTTeam::getGameColor).orElse(-1);
                     boolean mvp = e.eliminations.size() == (ScoreTeam.get(e.entity) == ScoreTeam.RED ? maxRed : maxBlue);
                     boolean highlight = mvp && team.getMembers2(world).count() > 1L;
                     float head = 4.0F;
                     float w = 10 * e.eliminations.size() / 2.0F + 0.5F;
                     float h = head + 1.0F;
                     int i = 0;
                     y += scale * (head + 2.0F);
                     if (e.entity.isAlliedTo(this.mc.player)) {
                        y += 0.3F;
                     }

                     pose.pushPose();
                     pose.translate(x - view.x, y - view.y, z - view.z);
                     pose.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
                     pose.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
                     pose.scale(-scale, -scale, scale);
                     Font font = this.mc.font;
                     MultiBufferSource buffers = this.mc.renderBuffers().bufferSource();
                     if (mvp) {
                        String s = net.minecraft.client.resources.language.I18n.get("fisktag.ingame.gamemode.resurgence.mvp");
                        int j = font.width(s);
                        int textY = -4 - (int)head - font.lineHeight;
                        RenderSystem.enableDepthTest();
                        font.drawInBatch(s, -j / 2.0F, textY, -1, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 15728880);
                        if (highlight) {
                           RenderSystem.disableDepthTest();
                           font.drawInBatch(s, -j / 2.0F, textY, -2130706433, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 15728880);
                           RenderSystem.enableDepthTest();
                        }
                     }

                     this.drawBackground(pose.last().pose(), color, w, h);

                     for (EliminationMap.Elimination elim : e.eliminations) {
                        pose.pushPose();
                        pose.translate(10.0F * (i - (e.eliminations.size() - 1) / 2.0F), 0.0F, 0.0F);
                        RenderSystem.disableDepthTest();
                        Player player = elim.get(world);
                        if (player instanceof AbstractClientPlayer clientPlayer) {
                           float texW = 0.015625F;
                           float texH = 0.03125F;
                           RenderSystem.setShaderTexture(0, clientPlayer.getSkin().texture());
                           float headSize = 4.0F;
                           Matrix4f matrix = pose.last().pose();
                           if (highlight) {
                              this.drawHead(matrix, headSize, texW, texH, 13421772, 140);
                              headSize *= 1.125F;
                              this.drawHat(matrix, headSize, texW, texH, 13421772, 140);
                           }

                           RenderSystem.enableDepthTest();
                           headSize = 4.0F;
                           this.drawHead(matrix, headSize, texW, texH, -1, 200);
                           headSize *= 1.125F;
                           this.drawHat(matrix, headSize, texW, texH, -1, 200);
                        }

                        pose.popPose();
                        i++;
                     }

                     pose.popPose();
                  }
               }

               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private void drawBackground(Matrix4f matrix, int color, float w, float h) {
      float cr = (color >> 16 & 0xFF) / 255.0F;
      float cg = (color >> 8 & 0xFF) / 255.0F;
      float cb = (color & 0xFF) / 255.0F;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex(matrix, -w, h, 0.2F).setColor(0.0F, 0.0F, 0.0F, 96 / 255.0F);
      buffer.addVertex(matrix, w, h, 0.2F).setColor(0.0F, 0.0F, 0.0F, 96 / 255.0F);
      buffer.addVertex(matrix, w, -h, 0.2F).setColor(0.0F, 0.0F, 0.0F, 96 / 255.0F);
      buffer.addVertex(matrix, -w, -h, 0.2F).setColor(0.0F, 0.0F, 0.0F, 96 / 255.0F);
      w += 20.0F;
      h = 6.0F;
      buffer.addVertex(matrix, -w, h, 0.1F).setColor(cr, cg, cb, 0.0F);
      buffer.addVertex(matrix, 0.0F, h, 0.1F).setColor(cr, cg, cb, 80 / 255.0F);
      buffer.addVertex(matrix, 0.0F, -h, 0.1F).setColor(cr, cg, cb, 80 / 255.0F);
      buffer.addVertex(matrix, -w, -h, 0.1F).setColor(cr, cg, cb, 0.0F);
      buffer.addVertex(matrix, 0.0F, h, 0.1F).setColor(cr, cg, cb, 80 / 255.0F);
      buffer.addVertex(matrix, w, h, 0.1F).setColor(cr, cg, cb, 0.0F);
      buffer.addVertex(matrix, w, -h, 0.1F).setColor(cr, cg, cb, 0.0F);
      buffer.addVertex(matrix, 0.0F, -h, 0.1F).setColor(cr, cg, cb, 80 / 255.0F);
      RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
      BufferUploader.drawWithShader(buffer.build());
   }

   private void drawHead(Matrix4f matrix, float head, float texW, float texH, int color, int alpha) {
      float cr = (color >> 16 & 0xFF) / 255.0F;
      float cg = (color >> 8 & 0xFF) / 255.0F;
      float cb = (color & 0xFF) / 255.0F;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(matrix, -head, head, 0.0F).setColor(cr, cg, cb, alpha / 255.0F).setUv(8.0F * texW, 16.0F * texH);
      buffer.addVertex(matrix, head, head, 0.0F).setColor(cr, cg, cb, alpha / 255.0F).setUv(16.0F * texW, 16.0F * texH);
      buffer.addVertex(matrix, head, -head, 0.0F).setColor(cr, cg, cb, alpha / 255.0F).setUv(16.0F * texW, 8.0F * texH);
      buffer.addVertex(matrix, -head, -head, 0.0F).setColor(cr, cg, cb, alpha / 255.0F).setUv(8.0F * texW, 8.0F * texH);
      RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader);
      BufferUploader.drawWithShader(buffer.build());
   }

   private void drawHat(Matrix4f matrix, float head, float texW, float texH, int color, int alpha) {
      float cr = (color >> 16 & 0xFF) / 255.0F;
      float cg = (color >> 8 & 0xFF) / 255.0F;
      float cb = (color & 0xFF) / 255.0F;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(matrix, -head, head, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(40.0F * texW, 16.0F * texH);
      buffer.addVertex(matrix, head, head, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(48.0F * texW, 16.0F * texH);
      buffer.addVertex(matrix, head, -head, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(48.0F * texW, 8.0F * texH);
      buffer.addVertex(matrix, -head, -head, -0.1F).setColor(cr, cg, cb, alpha / 255.0F).setUv(40.0F * texW, 8.0F * texH);
      RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader);
      BufferUploader.drawWithShader(buffer.build());
   }

   private float getDistance(double x, double y, double z, Entity entity2, float partialTicks) {
      float dx = (float)(x - Mth.lerp(partialTicks, entity2.xo, entity2.getX()));
      float dy = (float)(y - Mth.lerp(partialTicks, entity2.yo, entity2.getY()) - entity2.getEyeHeight());
      float dz = (float)(z - Mth.lerp(partialTicks, entity2.zo, entity2.getZ()));
      return Mth.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private static class PlayerEntry {
      private final LivingEntity entity;
      private final Collection<EliminationMap.Elimination> eliminations;

      public PlayerEntry(LivingEntity entity, Collection<EliminationMap.Elimination> eliminations) {
         this.entity = entity;
         this.eliminations = eliminations;
      }

      public static List<EliminationTagRenderer.PlayerEntry> list(net.minecraft.client.multiplayer.ClientLevel world, FiskTagMatch match) {
         List<EliminationTagRenderer.PlayerEntry> list = new ArrayList<>();

         for (Entity entity : world.entitiesForRendering()) {
            if (entity instanceof LivingEntity living) {
               Collection<EliminationMap.Elimination> eliminations = match.getEliminations().get(living);
               if (eliminations != null && !eliminations.isEmpty()) {
                  list.add(new EliminationTagRenderer.PlayerEntry(living, eliminations));
               }
            }
         }

         return list;
      }
   }
}
