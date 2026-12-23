package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.item.ModelGrapplingHook;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityGrapplingHook;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderGrapplingHook extends Render {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/grappling_hook.png");
   public static final ModelGrapplingHook MODEL = new ModelGrapplingHook();

   public RenderGrapplingHook() {
   }

   public void render(AbstractEntityGrapplingHook entity, double x, double y, double z, float f, float partialTicks) {
      if (entity.getShooter() instanceof EntityPlayer) {
         EntityPlayer shooter = (EntityPlayer)entity.getShooter();
         Entity target = entity.getAttachment();
         if (target != null) {
            GL11.glPushMatrix();
            Tessellator tessellator = Tessellator.field_78398_a;
            RenderManager renderManager = RenderManager.field_78727_a;
            Vec3 vec3;
            if (target == shooter) {
               float f9 = shooter.func_70678_g(partialTicks);
               float f10 = MathHelper.func_76126_a(MathHelper.func_76129_c(f9) * (float) Math.PI);
               vec3 = Vec3.func_72443_a(-0.375, -0.15, 0.5);
               vec3.func_72440_a(-SHRenderHelper.interpolate(target.field_70125_A, target.field_70127_C) * (float) Math.PI / 180.0F);
               vec3.func_72442_b(-SHRenderHelper.interpolate(target.field_70177_z, target.field_70126_B) * (float) Math.PI / 180.0F);
               vec3.func_72442_b(f10 * 0.5F);
            } else {
               vec3 = Vec3.func_72443_a(0.0, 0.0, 0.0);
            }

            double entityPosX = SHRenderHelper.interpolate(entity.field_70165_t, entity.field_70169_q);
            double entityPosY = SHRenderHelper.interpolate(entity.field_70163_u, entity.field_70167_r);
            double entityPosZ = SHRenderHelper.interpolate(entity.field_70161_v, entity.field_70166_s);
            double targetPosX = SHRenderHelper.interpolate(target.field_70165_t, target.field_70169_q) + vec3.field_72450_a;
            double targetPosY = SHRenderHelper.interpolate(target.field_70163_u, target.field_70167_r) + vec3.field_72448_b;
            double targetPosZ = SHRenderHelper.interpolate(target.field_70161_v, target.field_70166_s) + vec3.field_72449_c;
            if (target == shooter) {
               if (renderManager.field_78733_k.field_74320_O > 0 || target != Minecraft.func_71410_x().field_71439_g) {
                  float renderYawOffset = SHRenderHelper.interpolate(shooter.field_70761_aq, shooter.field_70760_ar) * (float) Math.PI / 180.0F;
                  double side = 0.4;
                  double forward = 0.3;
                  double yOffset = (target == Minecraft.func_71410_x().field_71439_g ? 0.0 : target.func_70047_e()) - 0.3;
                  double d = MathHelper.func_76126_a(renderYawOffset);
                  double d1 = MathHelper.func_76134_b(renderYawOffset);
                  targetPosX = SHRenderHelper.interpolate(target.field_70165_t, target.field_70169_q) - d1 * side - d * forward;
                  targetPosY = SHRenderHelper.interpolate(target.field_70163_u, target.field_70167_r) + yOffset - 0.45;
                  targetPosZ = SHRenderHelper.interpolate(target.field_70161_v, target.field_70166_s) - d * side + d1 * forward;
               }
            } else {
               targetPosY = SHRenderHelper.interpolate(target.field_70163_u, target.field_70167_r) + target.field_70131_O / 2.0F;
               if (target instanceof EntityPlayer) {
                  targetPosY += Vectors.getOffset((EntityPlayer)target) - Vars.SCALE.get(target) * 1.62F;
               }
            }

            Vec3 src = Vec3.func_72443_a(entityPosX, entityPosY, entityPosZ);
            Vec3 dst = Vec3.func_72443_a(targetPosX, targetPosY, targetPosZ);
            double width = 0.015625;
            double length = src.func_72438_d(dst);
            byte segments = 24;
            x = entityPosX - RenderManager.field_78725_b;
            y = entityPosY - RenderManager.field_78726_c;
            z = entityPosZ - RenderManager.field_78723_d;
            GL11.glTranslated(x, y, z);
            SHRenderHelper.faceVec(src, dst);
            GL11.glDisable(3553);
            GL11.glDisable(2896);

            for (int i = 0; i < segments; i++) {
               double segmentLength = length / segments;
               double start = i * segmentLength;
               double end = i * segmentLength + segmentLength;
               tessellator.func_78382_b();
               if (i % 2 == 0) {
                  tessellator.func_78369_a(0.2F, 0.2F, 0.2F, 1.0F);
               } else {
                  tessellator.func_78369_a(0.25F, 0.25F, 0.25F, 1.0F);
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
            GL11.glPopMatrix();
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.field_70126_B + (entity.field_70177_z - entity.field_70126_B) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GL11.glEnable(2896);
      GL11.glEnable(32826);
      float f11 = entity.field_70249_b - partialTicks;
      if (f11 > 0.0F) {
         float f12 = -MathHelper.func_76126_a(f11 * 3.0F) * f11;
         GL11.glRotatef(f12, 0.0F, 0.0F, 1.0F);
      }

      GL11.glDisable(32826);
      this.func_110777_b(entity);
      GL11.glTranslatef(0.0F, -0.3125F, 0.0F);
      MODEL.render(SHRenderHelper.interpolate(entity.grappleTimer, entity.prevGrappleTimer));
      GL11.glRotatef(90.0F, 0.0F, 0.0F, -1.0F);
      GL11.glPopMatrix();
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((AbstractEntityGrapplingHook)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return TEXTURE;
   }
}
