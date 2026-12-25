package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrailBlur;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderSpeedBlur (1.7.10): fantasma biped da trilha do velocista.
 * NOTA (1.21.1): ModelBiped vira HumanoidModel (ModelLayers.PLAYER) posado pela
 * âncora (a shell da entidade não copia mais os campos de pose como o original);
 * o desenho sem textura com glColor vira tint via cor do modelo sobre a textura
 * da skin do jogador (ou a textura nula), com luz cheia como no original.
 */
public class RenderSpeedBlur extends EntityRenderer<EntitySpeedBlur> {
   private final HumanoidModel<LivingEntity> model;

   public RenderSpeedBlur(EntityRendererProvider.Context context) {
      super(context);
      this.model = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER));
      this.model.hat.visible = false;
   }

   @Override
   public void render(EntitySpeedBlur entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      LivingEntity anchor = entity.anchorEntity;
      if (anchor != null && entity.trail != null && entity.trail.blur != null) {
         Minecraft mc = Minecraft.getInstance();
         if (anchor == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return;
         }

         JsonTrailBlur blur = entity.trail.blur;
         try {
            float bodyYaw = FiskMath.rotLerp(anchor.yBodyRotO, anchor.yBodyRot, 1.0F);
            float headYaw = FiskMath.rotLerp(anchor.yHeadRotO, anchor.yHeadRot, 1.0F);
            float ticks = entity.tickCount + 1;
            float pitch = net.minecraft.util.Mth.lerp(partialTicks, anchor.xRotO, anchor.getXRot());
            float progress = 1.0F - (entity.progress + partialTicks) / entity.trail.fade;
            float limbSwingAmount = anchor.walkAnimation.speed();
            float limbSwing = anchor.walkAnimation.position();
            if (anchor.isCrouching()) {
               limbSwing *= 3.0F;
            }
            if (limbSwingAmount > 1.0F) {
               limbSwingAmount = 1.0F;
            }

            float scale = anchor.getBbHeight() / 1.8F * 0.9375F;
            this.model.setupAnim(anchor, limbSwing, limbSwingAmount, ticks, headYaw - bodyYaw, pitch);
            Vec3 tint = Objects.requireNonNull(blur.getVecColor());
            float alpha = progress * blur.getOpacity();
            int color = (int)(Math.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24
               | (tint.x < 0.0F ? 0 : tint.x > 1.0F ? 255 : (int)(tint.x * 255.0F)) << 16
               | (tint.y < 0.0F ? 0 : tint.y > 1.0F ? 255 : (int)(tint.y * 255.0F)) << 8
               | (tint.z < 0.0F ? 0 : tint.z > 1.0F ? 255 : (int)(tint.z * 255.0F));
            ResourceLocation texture = anchor instanceof AbstractClientPlayer clientPlayer ? clientPlayer.getSkin().texture() : TextureHelper.NULL_TEXTURE;
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotateY((180.0F - bodyYaw) * (float)Math.PI / 180.0F));
            poseStack.scale(-scale, -scale, scale);
            poseStack.translate(0.0, -(24.0F * 0.0625F) - 0.0078125F, 0.0);
            this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(texture)), 15728880, OverlayTexture.NO_OVERLAY, color);
            poseStack.popPose();
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   @Override
   public ResourceLocation getTextureLocation(EntitySpeedBlur entity) {
      return null;
   }
}
