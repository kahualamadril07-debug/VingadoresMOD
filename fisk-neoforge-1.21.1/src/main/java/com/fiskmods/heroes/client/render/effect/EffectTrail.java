package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrailLightning;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de EffectTrail (1.7.10): raios, aura e partículas da trilha do velocista.
 * NOTA (1.21.1): setupRenderLightning vira estado do RenderSystem; o billboard das
 * partículas usa a rotação da câmera (equivalente a 180-playerViewY/-playerViewX).
 */
public enum EffectTrail implements Effect {
   INSTANCE;

   EffectTrail() {
   }

   @Override
   public void doRender(Effect.Entry e, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks, PoseStack poseStack) {
      try {
         if (anchor instanceof Player player) {
            JsonTrail trail = SpeedsterHelper.getJsonTrail(player);
            if (trail != null) {
               float scale = player.getBbHeight() / 1.8F;
               Vec3 playerPos = Vectors.getPosition(player, partialTicks).add(0.0, Vectors.getOffset(player) - 1.62F * scale, 0.0);
               poseStack.pushPose();
               poseStack.translate(0.0, Vectors.getOffset(player) - (1.62F - (isFirstPerson ? 0.0F : 0.21F)) * scale, 0.0);
               if (trail.lightning != null) {
                  LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(player);
                  JsonTrailLightning lightning = trail.lightning.get();
                  if (!list.isEmpty()) {
                     float space = player.getBbHeight() / lightning.getDensity().intValue();
                     float differ = lightning.getDiffer() * scale;
                     float opacity = lightning.getOpacity();
                     Vec3 color = trail.lightning.getVecColor(player);
                     setupLightningState();

                     for (int i = 0; i < lightning.getDensity(); i++) {
                        float yOffset = i * space;
                        if (!isFirstPerson) {
                           EntitySpeedBlur blur = list.getLast();
                           EntitySpeedBlur first = list.getFirst();
                           if (blur.lightningFactor != null && first.lightningFactor != null) {
                              Vec3 start = blur.getPosition(partialTicks)
                                 .subtract(blur.getLightningPosVector(i))
                                 .add(0.0, yOffset + first.getLightningOffsetY(i) * differ, 0.0);
                              Vec3 end = playerPos.subtract(blur.getLightningPosVector(i)).add(0.0, yOffset + blur.getLightningOffsetY(i) * differ, 0.0);
                              float alphaStart = 1.0F - (blur.progress + partialTicks) / blur.trail.fade.intValue();
                              float alphaEnd = 1.0F - (blur.progress - 1 + partialTicks) / blur.trail.fade.intValue();
                              SHRenderHooks.drawLightningLine(poseStack, start, end, 5.0F, 1.0F, color, scale, alphaStart * opacity, alphaEnd * opacity);
                           }
                        }

                        for (int j = 0; j < list.size() - 1; j++) {
                           EntitySpeedBlur prev = list.get(j);
                           EntitySpeedBlur next = list.get(j + 1);
                           if (prev.lightningFactor != null && next.lightningFactor != null) {
                              Vec3 start = playerPos.subtract(prev.getLightningPosVector(i)).add(0.0, yOffset + prev.getLightningOffsetY(i) * differ, 0.0);
                              Vec3 end = playerPos.subtract(next.getLightningPosVector(i)).add(0.0, yOffset + next.getLightningOffsetY(i) * differ, 0.0);
                              float alphaStart = 1.0F - (prev.progress + partialTicks) / prev.trail.fade.intValue();
                              float alphaEnd = 1.0F - (next.progress + partialTicks) / next.trail.fade.intValue();
                              SHRenderHooks.drawLightningLine(poseStack, start, end, 5.0F, 1.0F, color, scale, alphaStart * opacity, alphaEnd * opacity);
                           }
                        }
                     }

                     finishLightningState();
                  }
               }

               if (!isFirstPerson) {
                  List<LightningData> list = TrailHandler.getLightningData(player);
                  if (!list.isEmpty()) {
                     float opacity = trail.flicker != null ? trail.flicker.get().getOpacity() : 1.0F;
                     setupLightningState();

                     for (LightningData data : list) {
                        float progress = 1.0F - (data.progress + partialTicks) / 4.0F;
                        poseStack.pushPose();
                        poseStack.translate(data.pos.x, data.pos.y - 0.21F * scale, data.pos.z);
                        SHRenderHooks.renderLightning(poseStack, data.lightning, progress * opacity);
                        poseStack.popPose();
                     }

                     finishLightningState();
                  }
               }

               if (trail.particles != null) {
                  LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(player);
                  if (!list.isEmpty()) {
                     float space = player.getBbHeight() / trail.particles.getDensity().intValue();
                     float differ = trail.particles.getDiffer() * scale;
                     float size = trail.particles.getScale() * scale * 2.0F;
                     RenderSystem.setShaderTexture(0, trail.particles.getTexture());
                     RenderSystem.enableBlend();
                     RenderSystem.defaultBlendFunc();
                     Quaternionf camRotation = MC.gameRenderer.getMainCamera().rotation();

                     for (int i = 0; i < trail.particles.getDensity(); i++) {
                        float yOffset = i * space + player.getBbHeight() / 2.0F;

                        for (EntitySpeedBlur entity : list) {
                           Vec3 v = playerPos.subtract(entity.getParticlePosVector(i)).add(0.0, yOffset + entity.particleFactor[i] * differ, 0.0);
                           float progress = 1.0F - (entity.progress + partialTicks) / Math.max(entity.trail.fade.intValue(), trail.particles.getFade());
                           poseStack.pushPose();
                           poseStack.translate(v.x, v.y, v.z);
                           poseStack.mulPose(new Quaternionf(camRotation));
                           float alpha = progress * trail.particles.getOpacity();
                           BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                           buffer.addVertex(poseStack.last().pose(), -size, -size, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(0.0F, 1.0F);
                           buffer.addVertex(poseStack.last().pose(), size, -size, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(1.0F, 1.0F);
                           buffer.addVertex(poseStack.last().pose(), size, size, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(1.0F, 0.0F);
                           buffer.addVertex(poseStack.last().pose(), -size, size, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(0.0F, 0.0F);
                           BufferUploader.drawWithShader(buffer.build());
                           poseStack.popPose();
                        }
                     }
                  }
               }

               poseStack.popPose();
            }
         }
      } catch (Exception e1) {
         e1.printStackTrace();
      }
   }

   // fiel: SHRenderHelper.setupRenderLightning/finishRenderLightning (estado GL)
   private static void setupLightningState() {
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(770 /* GL_SRC_ALPHA */, 1 /* GL_ONE */);
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
   }

   private static void finishLightningState() {
      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableCull();
   }

   @Override
   public void onUpdate(Effect.Entry e, LivingEntity anchor) {
      if (anchor instanceof Player player) {
         if (TrailHandler.getTrail(player).isEmpty() && TrailHandler.getLightningData(player).isEmpty()) {
            e.markForDeletion();
         }
      } else {
         e.markForDeletion();
      }
   }
}
