package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerHud;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Port fiel de HudElementPowerDial (1.7.10): dial de PowerHud DIAL com agulha.
 * Adaptacao 1.21.1: GL imediato vira BufferBuilder POSITION_COLOR.
 */
public class HudElementPowerDial extends HudElement {

   private static com.mojang.blaze3d.vertex.VertexConsumer vertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z) {
      float nx = matrix.m00() * x + matrix.m10() * y + matrix.m20() * z + matrix.m30();
      float ny = matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31();
      float nz = matrix.m02() * x + matrix.m12() * y + matrix.m22() * z + matrix.m32();
      return buffer.addVertex(nx, ny, nz);
   }
   public HudElementPowerDial(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         HeroIteration iter = HeroTracker.iter(this.mc.player);
         if (iter != null) {
            HeroPackLoader.loaded().ifPresent(() -> this.renderUnsafe(iter, width, height, mouseX, mouseY, partialTicks));
         }
      }

      return true;
   }

   private void renderUnsafe(HeroIteration iter, int width, int height, int mouseX, int mouseY, float partialTicks) {
      int x = width / 2;
      int y = height / 2;
      iter.hero.getPowers().stream().flatMap(Power::getHudElements).forEach(hud -> {
         if (hud.getType() == PowerHud.Type.DIAL) {
            float max = 120.0F;
            float alpha = SHRenderHelper.interpolate(hud.fade, hud.prevFade);
            float data = SHRenderHelper.interpolate(hud.variable, hud.prevVariable);
            float angle = Math.abs(max * data);
            float totalAngle = Math.min(max * data, 0.0F) - 90.0F;
            float[] r = new float[]{15.0F, 30.0F};
            this.setupAlpha();
            Vec3 col = hud.getColor(this.mc.player, iter, SHRenderHelper.RED);
            float cr = (float)col.x;
            float cg = (float)col.y;
            float cb = (float)col.z;
            Matrix4f matrix = this.graphics.pose().last().pose();
            this.graphics.flush();
            hud.target = hud.getData(this.mc.player);

            for (int i = 0; i < 2; i++) {
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
               float vr;
               float vg;
               float vb;
               float va;
               if (i == 0) {
                  vr = cr;
                  vg = cg;
                  vb = cb;
                  va = alpha * 0.7F;
               } else {
                  vr = 0.0F;
                  vg = 0.0F;
                  vb = 0.0F;
                  va = alpha * 0.1F;
               }

               for (float f1 = angle; f1 > 0.0F; f1--) {
                  float a = totalAngle + f1;
                  if (!(a > max - 90.0F) || !(a < 270.0F - max)) {
                     float rad0 = (float)Math.toRadians(a - 1.0F);
                     float rad1 = (float)Math.toRadians(a);
                     vertex(buffer, matrix, x + Mth.cos(rad1) * r[0], y + Mth.sin(rad1) * r[0], 0.0F).setColor(vr, vg, vb, va);
                     vertex(buffer, matrix, x + Mth.cos(rad1) * r[1], y + Mth.sin(rad1) * r[1], 0.0F).setColor(vr, vg, vb, va);
                     vertex(buffer, matrix, x + Mth.cos(rad0) * r[1], y + Mth.sin(rad0) * r[1], 0.0F).setColor(vr, vg, vb, va);
                     vertex(buffer, matrix, x + Mth.cos(rad0) * r[0], y + Mth.sin(rad0) * r[0], 0.0F).setColor(vr, vg, vb, va);
                  }
               }

               RenderSystem.setShader(GameRenderer::getPositionColorShader);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               BufferUploader.drawWithShader(buffer.build());
               totalAngle += angle;
               angle = 360.0F - angle;
            }

            float r2 = r[1] + 1.0F;
            float a = -90.0F + max * data;
            float rad0 = (float)Math.toRadians(a - 2.0F);
            float rad1 = (float)Math.toRadians(a + 2.0F);
            BufferBuilder needle = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            float na = alpha * 0.5F;
            vertex(needle, matrix, x + Mth.cos(rad1) * r[0], y + Mth.sin(rad1) * r[0], 0.0F).setColor(0.0F, 0.0F, 0.0F, na);
            vertex(needle, matrix, x + Mth.cos(rad1) * r2, y + Mth.sin(rad1) * r2, 0.0F).setColor(0.0F, 0.0F, 0.0F, na);
            vertex(needle, matrix, x + Mth.cos(rad0) * r2, y + Mth.sin(rad0) * r2, 0.0F).setColor(0.0F, 0.0F, 0.0F, na);
            vertex(needle, matrix, x + Mth.cos(rad0) * r[0], y + Mth.sin(rad0) * r[0], 0.0F).setColor(0.0F, 0.0F, 0.0F, na);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            BufferUploader.drawWithShader(needle.build());
            this.resetColor();
            this.finishAlpha();
         }
      });
   }
}
