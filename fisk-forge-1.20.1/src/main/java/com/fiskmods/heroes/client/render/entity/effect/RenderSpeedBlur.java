package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrailBlur;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderSpeedBlur extends Render {
   private ModelBiped modelBiped = new ModelBiped(0.0F);

   public RenderSpeedBlur() {
   }

   public void doRender(EntitySpeedBlur entity, double x, double y, double z, float entityYaw, float partialTicks) {
      LivingEntity anchor = entity.anchorEntity;
      if (anchor != null && entity.trail != null && entity.trail.blur != null) {
         Minecraft mc = Minecraft.getMinecraft();
         if (anchor == mc.thePlayer && mc.gameSettings.thirdPersonView == 0) {
            return;
         }

         JsonTrailBlur blur = entity.trail.blur;
         float scale = anchor.height / 1.8F;
         GL11.glPushMatrix();
         GL11.glDisable(2884);
         this.modelBiped.bipedHeadwear.showModel = false;
         this.modelBiped.swingProgress = entity.getSwingProgress(1.0F);
         this.modelBiped.isRiding = entity.isRiding();
         this.modelBiped.isChild = entity.isChild();

         try {
            float bodyYaw = FiskMath.rotLerp(entity.prevRenderYawOffset, entity.renderYawOffset, 1.0F);
            float headYaw = FiskMath.rotLerp(entity.prevRotationYawHead, entity.rotationYawHead, 1.0F);
            float ticks = entity.ticksExisted + 1;
            float pitch = entity.rotationPitch;
            float f = 0.0625F;
            float progress = 1.0F - (entity.progress + partialTicks) / entity.trail.fade.intValue();
            float limbSwingAmount = entity.limbSwingAmount;
            float limbSwing = entity.limbSwing;
            if (entity.isChild()) {
               limbSwing *= 3.0F;
            }

            if (limbSwingAmount > 1.0F) {
               limbSwingAmount = 1.0F;
            }

            scale *= 0.9375F;
            GL11.glEnable(3042);
            GL11.glEnable(3008);
            GL11.glDisable(3553);
            GL11.glAlphaFunc(516, 0.003921569F);
            SHRenderHelper.setGlColor(blur.getVecColor(), progress * blur.getOpacity());
            this.modelBiped.setLivingAnimations(entity, limbSwing, limbSwingAmount, 1.0F);
            GL11.glPushMatrix();
            GL11.glTranslatef((float)x, (float)y, (float)z);
            GL11.glRotatef(180.0F - bodyYaw, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            GL11.glScalef(-scale, -scale, scale);
            GL11.glTranslatef(0.0F, -24.0F * f - 0.0078125F, 0.0F);
            this.modelBiped.render(entity, limbSwing, limbSwingAmount, ticks, headYaw - bodyYaw, pitch, f);
            GL11.glPopMatrix();
            GL11.glDisable(32826);
            GL11.glDisable(3042);
         } catch (Exception e) {
            e.printStackTrace();
         }

         GL11.glEnable(3553);
         GL11.glEnable(2884);
         GL11.glPopMatrix();
      }
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntitySpeedBlur)entity, x, y, z, entityYaw, partialTicks);
   }
}
