package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.gui.nodes.Node;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

public enum ControlPointRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.func_71410_x();

   ControlPointRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      FiskTagMatch match = FiskTagSession.get(this.mc.field_71441_e).map(FiskTagSession::getMatch).orElse(null);
      if (match != null && !match.controlPoints.isEmpty()) {
         GL11.glPushMatrix();
         GL11.glDepthMask(false);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 32772);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glShadeModel(7425);
         GL11.glTranslated(
            -TileEntityRendererDispatcher.field_147554_b, -TileEntityRendererDispatcher.field_147555_c, -TileEntityRendererDispatcher.field_147552_d
         );

         for (ControlPoint point : match.controlPoints) {
            double x = point.coords.field_71574_a + 0.5;
            double z = point.coords.field_71573_c + 0.5;
            float t = (this.mc.field_71439_g.field_70173_aa + event.partialTicks + point.index * 200) / 20.0F;
            float fade = SHRenderHelper.interpolate(point.captureFade, point.prevCaptureFade);
            int color = point.getColor(this.mc.field_71441_e);
            int color0 = color;
            int color1 = color;
            if (fade > 0.0F) {
               color1 = color;
               color0 = point.getColor(this.mc.field_71441_e, point.prevCaptured);
               color = SHRenderHelper.blend(color0, color1, fade);
            }

            this.drawBeam(point, color, color0, color1, fade, x, point.coords.field_71572_b, z, t, event.partialTicks);
            this.drawCircle(point, color, color0, color1, fade, x, point.coords.field_71572_b, z, point.info.getRange(), t, event.partialTicks);
         }

         GL11.glAlphaFunc(516, 0.1F);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(2884);
         GL11.glDepthMask(true);

         for (ControlPoint point : match.controlPoints) {
            if (point != null) {
               Tessellator tessellator = Tessellator.field_78398_a;
               String text = point.type.getLocalizedIcon();
               float dist = this.getDistance(point, this.mc.field_71451_h, event.partialTicks);
               float fov = FiskMath.lerp(
                  SHReflection.fovModifierHandPrevField.get(this.mc.field_71460_t),
                  SHReflection.fovModifierHandField.get(this.mc.field_71460_t),
                  event.partialTicks
               );
               float scale = MathHelper.func_76129_c(dist * 8.0F) / 150.0F * (1.0F + (fov - 1.0F) / 2.0F);
               GL11.glPushMatrix();
               GL11.glTranslated(point.coords.field_71574_a + 0.5, point.coords.field_71572_b + 1.5, point.coords.field_71573_c + 0.5);
               GL11.glNormal3f(0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-RenderManager.field_78727_a.field_78735_i, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(RenderManager.field_78727_a.field_78732_j, 1.0F, 0.0F, 0.0F);
               GL11.glScalef(-scale, -scale, scale);
               GL11.glDisable(2929);
               GL11.glDisable(3553);
               int c = point.getColor(this.mc.field_71441_e);
               Node.drawHexagon(0.6F, 0.0F, c, c, 80, 80);
               Node.drawHexagon(0.5F, -0.1F, 0, 0, 40, 40);
               GL11.glPushMatrix();
               GL11.glTranslatef(-this.mc.field_71466_p.func_78256_a(text) / 2.0F + 0.5F, -this.mc.field_71466_p.field_78288_b / 2 + 0.5F, 0.0F);
               GL11.glEnable(3553);
               this.mc.field_71466_p.func_78276_b(text, 0, 0, -2130706433);
               GL11.glEnable(2929);
               this.mc.field_71466_p.func_78276_b(text, 0, 0, -1);
               GL11.glPopMatrix();
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
            }
         }

         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
         RenderHelper.func_74518_a();
         this.mc.field_71460_t.func_78483_a(event.partialTicks);
      }
   }

   private float getDistance(ControlPoint point, Entity entity, float partialTicks) {
      float dx = (float)(point.coords.field_71574_a + 0.5 - FiskMath.lerp(entity.field_70169_q, entity.field_70165_t, partialTicks));
      float dy = (float)(point.coords.field_71572_b + 1.5 - FiskMath.lerp(entity.field_70167_r, entity.field_70163_u, partialTicks) - entity.func_70047_e());
      float dz = (float)(point.coords.field_71573_c + 0.5 - FiskMath.lerp(entity.field_70166_s, entity.field_70161_v, partialTicks));
      return MathHelper.func_76129_c(dx * dx + dy * dy + dz * dz);
   }

   private void drawCircle(
      ControlPoint point, int color, int color0, int color1, float fade, double x, double y, double z, double r, float t, float partialTicks
   ) {
      Tessellator tessellator = Tessellator.field_78398_a;
      int corners = point.info.getEdges();
      float angle = (float)Math.toRadians(360.0F / corners);
      double x0 = (MathHelper.func_76134_b(angle) + 1.0F) / 2.0F;
      double z0 = MathHelper.func_76126_a(angle) / 2.0F;
      r /= MathHelper.func_76133_a(x0 * x0 + z0 * z0);
      r += 0.01;
      int a1 = 80;
      int a2 = 100;
      int aDelta = Math.round(MathHelper.func_76134_b(t * 3.0F) * 20.0F);
      float h = point.info.getHeight() / 2.0F + MathHelper.func_76126_a(t * 4.0F) * 0.1F;
      double r1 = r + 0.3;
      y += 0.01;

      for (int j = 0; j < (fade > 0.0F ? 2 : 1); j++) {
         double y1 = y + j;
         double r0 = j > 0 ? r * fade * 3.0 : r;
         int c = j > 0 ? color1 : color;
         tessellator.func_78371_b(6);
         tessellator.func_78384_a(c, 0);
         tessellator.func_78377_a(x, y1, z);
         tessellator.func_78384_a(c, j > 0 ? Math.round(MathHelper.func_76126_a((float)(Math.PI * fade)) * 190.0F) : 80);

         for (int i = 0; i <= corners; i++) {
            float a = (i - 0.5F) * angle;
            double xPos = x + MathHelper.func_76134_b(a) * r0;
            double zPos = z + MathHelper.func_76126_a(a) * r0;
            tessellator.func_78377_a(xPos, y1, zPos);
         }

         tessellator.func_78384_a(c, 0);
         tessellator.func_78377_a(x, y1, z);
         tessellator.func_78381_a();
      }

      tessellator.func_78382_b();

      for (int i = 0; i < corners; i++) {
         float u0 = (float)i / corners;
         float u1 = (i + 1.0F) / corners;
         double xo0 = MathHelper.func_76134_b((i - 0.5F) * angle);
         double zo0 = MathHelper.func_76126_a((i - 0.5F) * angle);
         double xo1 = MathHelper.func_76134_b((i + 0.5F) * angle);
         double zo1 = MathHelper.func_76126_a((i + 0.5F) * angle);
         tessellator.func_78384_a(color, 100 + aDelta);
         tessellator.func_78374_a(x + xo0 * r, y, z + zo0 * r, u0, 1.0);
         tessellator.func_78374_a(x + xo1 * r, y, z + zo1 * r, u1, 1.0);
         tessellator.func_78384_a(color, 0);
         tessellator.func_78374_a(x + xo1 * r, y + h, z + zo1 * r, u1, 0.0);
         tessellator.func_78374_a(x + xo0 * r, y + h, z + zo0 * r, u0, 0.0);
         tessellator.func_78384_a(color, 180 + aDelta);
         tessellator.func_78374_a(x + xo0 * r, y, z + zo0 * r, u0, 1.0);
         tessellator.func_78374_a(x + xo1 * r, y, z + zo1 * r, u1, 1.0);
         tessellator.func_78384_a(color, 0);
         tessellator.func_78374_a(x + xo1 * r1, y, z + zo1 * r1, u1, 0.0);
         tessellator.func_78374_a(x + xo0 * r1, y, z + zo0 * r1, u0, 0.0);
      }

      r *= 2.5;
      this.mc.func_110434_K().func_110577_a(TextureHelper.RES_ITEM_GLINT);
      GL11.glEnable(3553);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glTranslatef(t / 20.0F, MathHelper.func_76126_a(t / 2.0F) * 0.2F, 0.0F);
      GL11.glScaled(r, r, r);
      GL11.glMatrixMode(5888);
      tessellator.func_78381_a();
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glDisable(3553);
   }

   private void drawBeam(ControlPoint point, int color, int color0, int color1, float fade, double x, double y, double z, float t, float partialTicks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      double h = 48.0;
      double r = 0.375 * (1.0 + FiskMath.curve(MathHelper.func_76126_a((float)(Math.PI * fade))) * 0.5);
      float u = 0.0F;
      int a1 = 32;
      tessellator.func_78382_b();

      for (int i = 0; i < 4; i++) {
         float u0 = 0.0F + u;
         float u1 = 0.25F + u;
         tessellator.func_78384_a(color, 0);
         tessellator.func_78374_a(x - r, y + 48.0, z + r, u0, 0.0);
         tessellator.func_78384_a(color, 32);
         tessellator.func_78374_a(x - r, y, z + r, u0, 1.0);
         tessellator.func_78374_a(x + r, y, z + r, u1, 1.0);
         tessellator.func_78384_a(color, 0);
         tessellator.func_78374_a(x + r, y + 48.0, z + r, u1, 0.0);
         u0 = u1;
         u1 += 0.25F;
         tessellator.func_78374_a(x + r, y + 48.0, z + r, u0, 0.0);
         tessellator.func_78384_a(color, 32);
         tessellator.func_78374_a(x + r, y, z + r, u0, 1.0);
         tessellator.func_78374_a(x + r, y, z - r, u1, 1.0);
         tessellator.func_78384_a(color, 0);
         tessellator.func_78374_a(x + r, y + 48.0, z - r, u1, 0.0);
         u0 = u1;
         u1 += 0.25F;
         tessellator.func_78374_a(x + r, y + 48.0, z - r, u0, 0.0);
         tessellator.func_78384_a(color, 32);
         tessellator.func_78374_a(x + r, y, z - r, u0, 1.0);
         tessellator.func_78374_a(x - r, y, z - r, u1, 1.0);
         tessellator.func_78384_a(color, 0);
         tessellator.func_78374_a(x - r, y + 48.0, z - r, u1, 0.0);
         u0 = u1;
         u1 += 0.25F;
         tessellator.func_78374_a(x - r, y + 48.0, z - r, u0, 0.0);
         tessellator.func_78384_a(color, 32);
         tessellator.func_78374_a(x - r, y, z - r, u0, 1.0);
         tessellator.func_78374_a(x - r, y, z + r, u1, 1.0);
         tessellator.func_78384_a(color, 0);
         tessellator.func_78374_a(x - r, y + 48.0, z + r, u1, 0.0);
         r += 0.25;
         u += 0.125F;
      }

      this.mc.func_110434_K().func_110577_a(TextureHelper.RES_ITEM_GLINT);
      GL11.glEnable(3553);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glTranslatef(t / 20.0F, 0.0F, 0.0F);
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glMatrixMode(5888);
      tessellator.func_78381_a();
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glDisable(3553);
   }
}
