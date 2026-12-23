package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityGrappleArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class ArrowRendererGrapplingHook extends ArrowRenderer {
   public ArrowRendererGrapplingHook() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         GL11.glPushMatrix();
         float f = 0.2F;
         GL11.glScalef(f, f, f);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, 2.1F, 0.0F);
         itemRenderer.func_78443_a(mc.field_71439_g, new ItemStack(Blocks.field_150320_F), 0);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void preRender(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      this.renderCable(arrow, x, y, z, partialTicks, 8349260, 5916470);
   }

   public void renderCable(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, int color1, int color2) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.field_78398_a;
      RenderManager renderManager = RenderManager.field_78727_a;
      if (arrow.getShooter() instanceof EntityPlayer) {
         EntityPlayer shooter = (EntityPlayer)arrow.getShooter();
         if (arrow instanceof EntityGrappleArrow && !((EntityGrappleArrow)arrow).getIsCableCut()) {
            EntityGrappleArrow grappleArrow = (EntityGrappleArrow)arrow;
            float f9 = shooter.func_70678_g(partialTicks);
            float f10 = MathHelper.func_76126_a(MathHelper.func_76129_c(f9) * (float) Math.PI);
            Vec3 vec3 = Vec3.func_72443_a(-0.35, -0.1, 0.35);
            vec3.func_72440_a(-SHRenderHelper.interpolate(shooter.field_70125_A, shooter.field_70127_C) * (float) Math.PI / 180.0F);
            vec3.func_72442_b(-SHRenderHelper.interpolate(shooter.field_70177_z, shooter.field_70126_B) * (float) Math.PI / 180.0F);
            vec3.func_72442_b(f10 * 0.5F);
            double entityPosX = SHRenderHelper.interpolate(arrow.field_70165_t, arrow.field_70169_q);
            double entityPosY = SHRenderHelper.interpolate(arrow.field_70163_u, arrow.field_70167_r);
            double entityPosZ = SHRenderHelper.interpolate(arrow.field_70161_v, arrow.field_70166_s);
            double playerPosX = SHRenderHelper.interpolate(shooter.field_70165_t, shooter.field_70169_q) + vec3.field_72450_a;
            double playerPosY = SHRenderHelper.interpolate(shooter.field_70163_u, shooter.field_70167_r) + vec3.field_72448_b;
            double playerPosZ = SHRenderHelper.interpolate(shooter.field_70161_v, shooter.field_70166_s) + vec3.field_72449_c;
            if (renderManager.field_78733_k.field_74320_O > 0 || shooter != Minecraft.func_71410_x().field_71439_g) {
               float renderYawOffset = SHRenderHelper.interpolate(shooter.field_70761_aq, shooter.field_70760_ar) * (float) Math.PI / 180.0F;
               double side = 0.3;
               double forward = 0.3;
               double yOffset = (shooter == Minecraft.func_71410_x().field_71439_g ? 0.0 : shooter.func_70047_e()) - 0.3;
               double d = MathHelper.func_76126_a(renderYawOffset);
               double d1 = MathHelper.func_76134_b(renderYawOffset);
               playerPosX = SHRenderHelper.interpolate(shooter.field_70165_t, shooter.field_70169_q) - d1 * side - d * forward;
               playerPosY = SHRenderHelper.interpolate(shooter.field_70163_u, shooter.field_70167_r) + yOffset - 0.45;
               playerPosZ = SHRenderHelper.interpolate(shooter.field_70161_v, shooter.field_70166_s) - d * side + d1 * forward;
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
            Vec3 vecColor1 = SHRenderHelper.getColorFromHex(color1);
            Vec3 vecColor2 = SHRenderHelper.getColorFromHex(color2);

            for (int i = 0; i < segments; i++) {
               double segmentLength = length / segments;
               double start = i * segmentLength;
               double end = i * segmentLength + segmentLength;
               float burn = MathHelper.func_76131_a(1.0F - (1.0F - (float)i / segments) * grappleArrow.fireSpread * segments, 0.0F, 1.0F);
               tessellator.func_78382_b();
               if (i % 2 == 0) {
                  Vec3 color = Vectors.multiply(vecColor1, burn);
                  tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, 1.0F);
               } else {
                  Vec3 color = Vectors.multiply(vecColor2, burn);
                  tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, 1.0F);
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
      }

      GL11.glPopMatrix();
   }
}
