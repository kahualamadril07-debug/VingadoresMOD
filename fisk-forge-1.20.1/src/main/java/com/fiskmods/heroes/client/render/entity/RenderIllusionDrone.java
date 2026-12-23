package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.model.EffectModelRenderer;
import com.fiskmods.heroes.client.model.entity.ModelIllusionDrone;
import com.fiskmods.heroes.common.entity.EntityIllusionDrone;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderLiving;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderIllusionDrone extends RenderLiving {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/entity/illusion_drone.png");
   private static final ResourceLocation TEXTURES_LIGHTS = new ResourceLocation("fiskheroes", "textures/entity/illusion_drone_lights.png");

   public RenderIllusionDrone() {
      super(new ModelIllusionDrone(), 1.0F);
      this.setRenderPassModel(this.mainModel);
   }

   protected void renderModel(EntityIllusionDrone entity, float f, float f1, float f2, float f3, float f4, float scale) {
      float f6 = Math.min(
            entity.isTargetless() ? 10.0F - (entity.cloakTimer + ClientRenderHandler.renderTick) : entity.ticksExisted + ClientRenderHandler.renderTick,
            10.0F
         )
         / 10.0F;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, f6);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      super.renderModel(entity, f, f1, f2, f3, f4, scale);
   }

   protected int shouldRenderPass(EntityIllusionDrone entity, int pass, float partialTicks) {
      if (pass == 0) {
         this.bindTexture(TEXTURES_LIGHTS);
         GL11.glEnable(3042);
         GL11.glDisable(3008);
         GL11.glBlendFunc(770, 771);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glDisable(2896);
         if (entity.isInvisible()) {
            GL11.glDepthMask(false);
         } else {
            GL11.glDepthMask(true);
         }

         SHRenderHelper.setLighting(15728880);
         return 1;
      } else {
         if (pass == 1 && (ModelIllusionDrone.muzzleFlash = entity.isShooting() ? (entity.ticksExisted + partialTicks) % 2.5F / 2.5F : 0.0F) > 0.0F) {
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 32772);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glBlendFunc(770, 1);
            GL11.glAlphaFunc(516, 0.003921569F);
            EffectModelRenderer.renderEffects = true;
            return 1;
         }

         if (pass == 2) {
            EffectModelRenderer.renderEffects = false;
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(2896);
         }

         return -1;
      }
   }

   protected void preRenderCallback(EntityIllusionDrone entity, float partialTicks) {
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch), 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, 1.0F, 0.0F);
   }

   protected void renderModel(
      LivingEntity p_77036_1_, float p_77036_2_, float p_77036_3_, float p_77036_4_, float p_77036_5_, float p_77036_6_, float p_77036_7_
   ) {
      this.renderModel((EntityIllusionDrone)p_77036_1_, p_77036_2_, p_77036_3_, p_77036_4_, p_77036_5_, p_77036_6_, p_77036_7_);
   }

   protected int shouldRenderPass(LivingEntity entity, int pass, float partialTicks) {
      return this.shouldRenderPass((EntityIllusionDrone)entity, pass, partialTicks);
   }

   protected void preRenderCallback(LivingEntity entity, float partialTicks) {
      this.preRenderCallback((EntityIllusionDrone)entity, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return TEXTURES;
   }
}
