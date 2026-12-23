package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrailBlur;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderSpeedBlur extends Render {
   private ModelBiped modelBiped = new ModelBiped(0.0F);

   public RenderSpeedBlur() {
   }

   public void doRender(EntitySpeedBlur entity, double x, double y, double z, float entityYaw, float partialTicks) {
      EntityLivingBase anchor = entity.anchorEntity;
      if (anchor != null && entity.trail != null && entity.trail.blur != null) {
         Minecraft mc = Minecraft.func_71410_x();
         if (anchor == mc.field_71439_g && mc.field_71474_y.field_74320_O == 0) {
            return;
         }

         JsonTrailBlur blur = entity.trail.blur;
         float scale = anchor.field_70131_O / 1.8F;
         GL11.glPushMatrix();
         GL11.glDisable(2884);
         this.modelBiped.field_78114_d.field_78806_j = false;
         this.modelBiped.field_78095_p = entity.func_70678_g(1.0F);
         this.modelBiped.field_78093_q = entity.func_70115_ae();
         this.modelBiped.field_78091_s = entity.func_70631_g_();

         try {
            float bodyYaw = FiskMath.rotLerp(entity.field_70760_ar, entity.field_70761_aq, 1.0F);
            float headYaw = FiskMath.rotLerp(entity.field_70758_at, entity.field_70759_as, 1.0F);
            float ticks = entity.field_70173_aa + 1;
            float pitch = entity.field_70125_A;
            float f = 0.0625F;
            float progress = 1.0F - (entity.progress + partialTicks) / entity.trail.fade.intValue();
            float limbSwingAmount = entity.field_70721_aZ;
            float limbSwing = entity.field_70754_ba;
            if (entity.func_70631_g_()) {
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
            this.modelBiped.func_78086_a(entity, limbSwing, limbSwingAmount, 1.0F);
            GL11.glPushMatrix();
            GL11.glTranslatef((float)x, (float)y, (float)z);
            GL11.glRotatef(180.0F - bodyYaw, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            GL11.glScalef(-scale, -scale, scale);
            GL11.glTranslatef(0.0F, -24.0F * f - 0.0078125F, 0.0F);
            this.modelBiped.func_78088_a(entity, limbSwing, limbSwingAmount, ticks, headYaw - bodyYaw, pitch, f);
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

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntitySpeedBlur)entity, x, y, z, entityYaw, partialTicks);
   }
}
