package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.model.entity.ModelIllusionDrone;
import com.fiskmods.heroes.common.entity.EntityIllusionDrone;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderIllusionDrone (1.7.10): modelo estatico em tres passes —
 * corpo com fade de cloak (targetless), luces fullbright sempre e muzzle
 * flash aditivo quando atira (via ModelIllusionDrone.renderMuzzleFlashes).
 *
 * <p>NOTA (1.21.1): os passes shouldRenderPass 0/1/2 do RenderLiving viram
 * as tres chamadas sequenciais em render() (ordem preservada: corpo, luzes,
 * efeitos). O depthMask=false do passe de luzes em invisibilidade nao tem
 * equivalente no RenderType translucido usado; o blend aditivo do flash
 * (770, 32772) segue adiado como no MuzzleFlash. O preRenderCallback
 * (pitch interpolado + translate) e aplicado conjugado em setupRotations,
 * antes do scale(-1,-1,1) do pipeline 1.21.1. O evento RenderLivingEvent
 * nao tem equivalente direto e foi omitido.</p>
 */
public class RenderIllusionDrone extends LivingEntityRenderer<EntityIllusionDrone, ModelIllusionDrone> {
   private static final ResourceLocation TEXTURES = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/entity/illusion_drone.png");
   private static final ResourceLocation TEXTURES_LIGHTS = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/entity/illusion_drone_lights.png");

   public RenderIllusionDrone(EntityRendererProvider.Context context) {
      super(context, new ModelIllusionDrone(ModelIllusionDrone.createBodyLayer().bakeRoot()), 1.0F);
   }

   @Override
   protected void setupRotations(EntityIllusionDrone entity, PoseStack pose, float ageInTicks, float yBodyRot, float partialTicks, float scale) {
      super.setupRotations(entity, pose, ageInTicks, yBodyRot, partialTicks, scale);
      // fiel: preRenderCallback — conjugado pelo scale(-1,-1,1) seguinte (sinal invertido)
      float pitch = SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO);
      pose.mulPose(new Quaternionf().rotateX(-pitch * (float) (Math.PI / 180.0)));
      pose.translate(0.0F, -1.0F, 0.0F);
   }

   @Override
   public void render(EntityIllusionDrone entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int packedLight) {
      pose.pushPose();
      float yBodyRot = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
      float ageInTicks = entity.tickCount + partialTicks;
      this.setupRotations(entity, pose, ageInTicks, yBodyRot, partialTicks, 1.0F);
      pose.scale(-1.0F, -1.0F, 1.0F);
      pose.translate(0.0F, -1.501F, 0.0F);
      float f6 = Math.min(
            entity.isTargetless() ? 10.0F - (entity.cloakTimer + ClientRenderHandler.renderTick) : entity.tickCount + partialTicks,
            10.0F)
         / 10.0F;
      int color = ((int) (Mth.clamp(f6, 0.0F, 1.0F) * 255.0F) << 24) | 0xFFFFFF;
      ModelIllusionDrone model = this.getModel();
      model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);
      if (!entity.isInvisibleTo(Minecraft.getInstance().player)) {
         // passe principal (renderModel fiel, com a cor de cloak)
         model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURES)), packedLight, OverlayTexture.NO_OVERLAY, color);
         // passe 0: luzes fullbright (SHRenderHelper.setLighting(15728880) fiel)
         model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(TEXTURES_LIGHTS)), 15728880, OverlayTexture.NO_OVERLAY, color);
         // passe 1: muzzle flash (so quando atira; estatico fiel)
         float mf = entity.isShooting() ? (entity.tickCount + partialTicks) % 2.5F / 2.5F : 0.0F;
         ModelIllusionDrone.muzzleFlash = mf;
         if (mf > 0.0F) {
            model.renderMuzzleFlashes(pose, buffers, packedLight, OverlayTexture.NO_OVERLAY);
         }
      }
      pose.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(EntityIllusionDrone entity) {
      return TEXTURES;
   }
}
