package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropForcefield;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

/**
 * Port fiel de EffectForcefield (1.7.10): bolha de forca ao redor do heroi.
 * NOTA (1.21.1): setupRenderHero/depthMask do GL viram o estado da
 * RenderType translucida (RES_ITEM_GLINT); as props vem vazias ate o lote
 * render/hero (HeroRenderer do port), como no original sem props casadas.
 */
public enum EffectForcefield implements Effect {
   INSTANCE;

   EffectForcefield() {
   }

   @Override
   public void doRender(Effect.Entry e, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks, PoseStack poseStack) {
      HeroIteration iter = HeroTracker.iter(anchor);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, anchor);
         List<RenderPropForcefield> list = renderer.getProps(RenderPropForcefield.class, t -> t.shouldRender(anchor));
         if (!list.isEmpty()) {
            float scale = anchor.getBbHeight() / 1.8F;
            poseStack.pushPose();
            if (isFirstPerson) {
               poseStack.translate(0.0, -0.21F * scale, 0.0);
            } else {
               poseStack.translate(0.0, Vectors.getOffset(anchor) - 0.21F * scale, 0.0);
            }

            poseStack.scale(scale, -scale, -scale);
            poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(SHRenderHelper.interpolate(anchor.yBodyRotO, anchor.yBodyRot))));
            // fiel: setupRenderHero(true) (blend 770/771, fullbright) + depthMask(false);
            // NOTA (1.21.1): quem aplica e a RenderType translucida abaixo
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(770, 771);
            RenderSystem.depthMask(false);
            if (isFirstPerson) {
               poseStack.scale(-1.0F, 1.0F, 1.0F);
            }

            MultiBufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(TextureHelper.RES_ITEM_GLINT));

            for (RenderPropForcefield prop : list) {
               prop.renderForcefield(poseStack, consumer, anchor, 0.0625F);
            }

            // fiel: setupRenderHero(false) + depthMask(true)
            RenderSystem.depthMask(true);
            poseStack.popPose();
         }
      }
   }

   @Override
   public void onUpdate(Effect.Entry e, LivingEntity anchor) {
      HeroIteration iter = HeroTracker.iter(anchor);
      HeroRenderer renderer;
      if (iter == null
         || (renderer = HeroRenderer.get(iter, anchor)) == null
         || renderer.getPropStream(RenderPropForcefield.class, t -> t.shouldRender(anchor)).count() <= 0L) {
         e.markForDeletion();
      }
   }
}
