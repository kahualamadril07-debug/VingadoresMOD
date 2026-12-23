package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderGrappleRope extends Render {
   public RenderGrappleRope() {
      this.field_76989_e = 0.0F;
   }

   public void renderCable(EntityGrappleRope cable, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.field_78398_a;
      EntityPlayer player = cable.player;
      EntityLivingBase entity = cable.entity;
      if (cable.func_70089_S()) {
         float f9 = player.func_70678_g(partialTicks);
         float f10 = MathHelper.func_76126_a(MathHelper.func_76129_c(f9) * (float) Math.PI);
         Vec3 vec3 = Vec3.func_72443_a(-0.35, -0.1, 0.35);
         vec3.func_72440_a(-SHRenderHelper.interpolate(player.field_70125_A, player.field_70127_C) * (float) Math.PI / 180.0F);
         vec3.func_72442_b(-SHRenderHelper.interpolate(player.field_70177_z, player.field_70126_B) * (float) Math.PI / 180.0F);
         vec3.func_72442_b(f10 * 0.5F);
         double entityPosX = SHRenderHelper.interpolate(entity.field_70165_t, entity.field_70169_q);
         double entityPosY = SHRenderHelper.interpolate(entity.field_70163_u, entity.field_70167_r)
            + entity.field_70131_O / 2.0F
            - (entity == Minecraft.func_71410_x().field_71439_g ? 1.62F : 0.0F);
         double entityPosZ = SHRenderHelper.interpolate(entity.field_70161_v, entity.field_70166_s);
         double playerPosX = SHRenderHelper.interpolate(player.field_70165_t, player.field_70169_q) + vec3.field_72450_a;
         double playerPosY = SHRenderHelper.interpolate(player.field_70163_u, player.field_70167_r) + vec3.field_72448_b;
         double playerPosZ = SHRenderHelper.interpolate(player.field_70161_v, player.field_70166_s) + vec3.field_72449_c;
         if (this.field_76990_c.field_78733_k.field_74320_O > 0 || player != Minecraft.func_71410_x().field_71439_g) {
            float renderYawOffset = SHRenderHelper.interpolate(player.field_70761_aq, player.field_70760_ar) * (float) Math.PI / 180.0F;
            double side = 0.3;
            double forward = 0.3;
            double yOffset = (player == Minecraft.func_71410_x().field_71439_g ? 0.0 : player.func_70047_e()) - 0.3;
            double d = MathHelper.func_76126_a(renderYawOffset);
            double d1 = MathHelper.func_76134_b(renderYawOffset);
            playerPosX = SHRenderHelper.interpolate(player.field_70165_t, player.field_70169_q) - d1 * side - d * forward;
            playerPosY = SHRenderHelper.interpolate(player.field_70163_u, player.field_70167_r) + yOffset - 0.45;
            playerPosZ = SHRenderHelper.interpolate(player.field_70161_v, player.field_70166_s) - d * side + d1 * forward;
         }

         Vec3 src = Vec3.func_72443_a(entityPosX, entityPosY, entityPosZ);
         Vec3 dst = Vec3.func_72443_a(playerPosX, playerPosY, playerPosZ);
         double width = 0.020833334F;
         double length = src.func_72438_d(dst);
         byte segments = 24;
         x = entityPosX - RenderManager.field_78725_b;
         y = entityPosY - RenderManager.field_78726_c;
         z = entityPosZ - RenderManager.field_78723_d;
         GL11.glTranslated(x, y, z);
         SHRenderHelper.faceVec(src, dst);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         Vec3 vecColor1 = SHRenderHelper.getColorFromHex(cable.primaryColor);
         Vec3 vecColor2 = SHRenderHelper.getColorFromHex(cable.secondaryColor);

         for (int i = 0; i < segments; i++) {
            double segmentLength = length / segments;
            double start = i * segmentLength;
            double end = i * segmentLength + segmentLength;
            tessellator.func_78382_b();
            if (i % 2 == 0) {
               tessellator.func_78369_a((float)vecColor1.field_72450_a, (float)vecColor1.field_72448_b, (float)vecColor1.field_72449_c, 1.0F);
            } else {
               tessellator.func_78369_a((float)vecColor2.field_72450_a, (float)vecColor2.field_72448_b, (float)vecColor2.field_72449_c, 1.0F);
            }

            tessellator.func_78377_a(width, width, end);
            tessellator.func_78377_a(width, width, start);
            tessellator.func_78377_a(-width, width, start);
            tessellator.func_78377_a(-width, width, end);
            tessellator.func_78377_a(-width, -width, start);
            tessellator.func_78377_a(width, -width, start);
            tessellator.func_78377_a(width, -width, end);
            tessellator.func_78377_a(-width, -width, end);
            tessellator.func_78377_a(-width, width, start);
            tessellator.func_78377_a(-width, -width, start);
            tessellator.func_78377_a(-width, -width, end);
            tessellator.func_78377_a(-width, width, end);
            tessellator.func_78377_a(width, -width, end);
            tessellator.func_78377_a(width, -width, start);
            tessellator.func_78377_a(width, width, start);
            tessellator.func_78377_a(width, width, end);
            if (i == segments - 1) {
               tessellator.func_78377_a(width, -width, end);
               tessellator.func_78377_a(width, width, end);
               tessellator.func_78377_a(-width, width, end);
               tessellator.func_78377_a(-width, -width, end);
            } else if (i == 0) {
               tessellator.func_78377_a(-width, width, start);
               tessellator.func_78377_a(width, width, start);
               tessellator.func_78377_a(width, -width, start);
               tessellator.func_78377_a(-width, -width, start);
            }

            tessellator.func_78381_a();
         }

         GL11.glEnable(3553);
         GL11.glEnable(2896);
      }

      GL11.glPopMatrix();
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderCable((EntityGrappleRope)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return new ResourceLocation("textures/entity/arrow.png");
   }
}
