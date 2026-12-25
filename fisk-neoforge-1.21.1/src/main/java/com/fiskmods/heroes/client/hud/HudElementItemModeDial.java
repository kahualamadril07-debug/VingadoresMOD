package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.item.mode.ModeState;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Port fiel de HudElementItemModeDial (1.7.10): dial lateral do modo do item (criado pelo ModeState).
 * Adaptacao 1.21.1: GL imediato/transforms viram BufferBuilder + pose do GuiGraphics.
 */
public class HudElementItemModeDial extends HudElement {

   private static com.mojang.blaze3d.vertex.VertexConsumer vertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z) {
      float nx = matrix.m00() * x + matrix.m10() * y + matrix.m20() * z + matrix.m30();
      float ny = matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31();
      float nz = matrix.m02() * x + matrix.m12() * y + matrix.m22() * z + matrix.m32();
      return buffer.addVertex(nx, ny, nz);
   }
   private final float[] highlight;
   private final float[] prevHighlight;
   public float fadeTimer;
   public float prevFadeTimer;
   private float scroll;
   private float prevScroll;
   private int selectedSlot;
   public int scrollCooldown;
   private final ModeState state;

   public HudElementItemModeDial(Minecraft mc, ModeState state) {
      super(mc);
      this.state = state;
      this.highlight = new float[state.size()];
      this.prevHighlight = new float[this.highlight.length];
   }

   @Override
   public void updateTick() {
      this.prevScroll = this.scroll;
      this.prevFadeTimer = this.fadeTimer;

      for (int i = 0; i < this.highlight.length; i++) {
         this.prevHighlight[i] = this.highlight[i];
         this.highlight[i] = this.highlight[i] - (this.highlight[i] - (i == this.selectedSlot ? 1 : 0)) / 4.0F;
      }

      if (this.scrollCooldown > 0) {
         this.scrollCooldown--;
      }

      this.scroll = this.scroll - (this.scroll - this.selectedSlot) / 4.0F;
      if (this.state.test(this.mc.player, this.mc.player.getMainHandItem())) {
         this.selectedSlot = this.state.getIndex(this.mc.player.getMainHandItem());
         if (this.fadeTimer < 1.0F) {
            this.fadeTimer = Math.min(this.fadeTimer + 0.5F, 1.0F);
         }
      } else if (this.fadeTimer > 0.0F) {
         this.fadeTimer = Math.max(this.fadeTimer - 0.5F, 0.0F);
      }
   }

   public float getHighlight(int i) {
      return this.highlight != null && i < this.highlight.length ? SHRenderHelper.interpolate(this.highlight[i], this.prevHighlight[i]) : 0.0F;
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && (this.fadeTimer > 0.0F || this.prevFadeTimer > 0.0F)) {
         float fade = SHRenderHelper.interpolate(this.fadeTimer, this.prevFadeTimer);
         if (this.prevFadeTimer <= 0.0F) {
            this.scroll = this.prevScroll = this.selectedSlot;

            for (int i = 0; i < this.highlight.length; i++) {
               this.highlight[i] = this.prevHighlight[i] = i == this.selectedSlot ? 1.0F : 0.0F;
            }
         }

         int size = this.state.size();
         int size2 = Mth.floor(size * 1.5F);
         float angleIncr = 360.0F / size2;
         float offset = angleIncr * -(0.5F + SHRenderHelper.interpolate(this.scroll, this.prevScroll));
         float radius = 60.0F * fade;
         float r1 = radius;
         float r0 = r1 / 2.0F;
         this.graphics.pose().pushPose();
         this.graphics.pose().translate(width / 2 + 80, height / 2, 0.0F);
         this.graphics.pose().mulPose(new org.joml.Quaternionf().rotateY((float)Math.toRadians(80.0F)));
         this.setupAlpha();
         Matrix4f matrix = this.graphics.pose().last().pose();
         this.graphics.flush();

         for (int i = 0; i < size2; i++) {
            float hl = this.getHighlight(i);
            Vec3 seg = SHRenderHelper.fade(0, this.state.color, hl);
            float sa = 0.15F + hl * 0.4F;
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (float f = angleIncr; f > 0.0F; f--) {
               float rad0 = (float)Math.toRadians(offset + f + i * angleIncr - 1.0F);
               float rad1 = (float)Math.toRadians(offset + f + i * angleIncr);
               vertex(buffer, matrix, Mth.cos(rad1) * r0, Mth.sin(rad1) * r0, 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
               vertex(buffer, matrix, Mth.cos(rad1) * r1, Mth.sin(rad1) * r1, 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
               vertex(buffer, matrix, Mth.cos(rad0) * r1, Mth.sin(rad0) * r1, 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
               vertex(buffer, matrix, Mth.cos(rad0) * r0, Mth.sin(rad0) * r0, 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
            }

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            BufferUploader.drawWithShader(buffer.build());
         }

         for (int i = 0; i < size; i++) {
            float hl = this.getHighlight(i);
            float scale = 2.0F * (0.75F + hl * 0.25F) * fade;
            int opacity = Math.round(255.0F * hl * fade);
            float angle = (float)Math.toRadians(offset + (i + 0.5F) * angleIncr);
            double xPos = Mth.cos(angle) * radius;
            double yPos = Mth.sin(angle) * radius;
            int x = (int)(xPos * 0.75);
            int y = (int)(yPos * 0.75);
            this.graphics.pose().pushPose();
            this.graphics.pose().translate(x, y, 0.0F);
            this.graphics.pose().mulPose(new org.joml.Quaternionf().rotateY((float)Math.toRadians(-80.0F)));
            this.graphics.pose().translate(-hl * 16.0F, 0.0F, 300.0F);
            if (opacity > 3) {
               String s = I18n.get(this.state.get(i).toString());
               this.drawString(s, 8 - this.stringWidth(s), 19, 16777215 | opacity << 24);
            }

            this.graphics.pose().scale(scale, scale, scale);
            this.glColor(1.0F, 1.0F, 1.0F, 0.3F + hl * 0.7F);
            this.bindTexture(ICONS);
            this.blit(-9, -9, this.state.iconX + i * 18, this.state.iconY, 18, 18);
            this.graphics.pose().popPose();
         }

         this.resetColor();
         this.finishAlpha();
         this.graphics.pose().popPose();
      }

      return true;
   }
}
