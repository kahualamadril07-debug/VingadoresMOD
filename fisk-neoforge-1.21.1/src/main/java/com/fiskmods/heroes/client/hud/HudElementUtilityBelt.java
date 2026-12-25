package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEquipmentWheel;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierEquipment;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Port fiel de HudElementUtilityBelt (1.7.10): roda de equipamentos girada (anel r80, tilt X80)
 * e icone ocioso. Adaptacao 1.21.1: GL imediato/transforms viram BufferBuilder + pose do GuiGraphics.
 */
public class HudElementUtilityBelt extends HudElement {

   private static com.mojang.blaze3d.vertex.VertexConsumer vertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z) {
      float nx = matrix.m00() * x + matrix.m10() * y + matrix.m20() * z + matrix.m30();
      float ny = matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31();
      float nz = matrix.m02() * x + matrix.m12() * y + matrix.m22() * z + matrix.m32();
      return buffer.addVertex(nx, ny, nz);
   }
   private float scroll;
   private float prevScroll;
   private float[] highlight;
   private float[] prevHighlight;

   public HudElementUtilityBelt(Minecraft mc) {
      super(mc);
   }

   @Override
   public void updateTick() {
      this.prevScroll = this.scroll;
      if (this.highlight != null) {
         System.arraycopy(this.highlight, 0, this.prevHighlight, 0, this.highlight.length);
      }

      HeroIteration iter;
      if (Modifier.EQUIPMENT.test(this.mc.player, iter = HeroTracker.iter(this.mc.player))) {
         EquipmentSet set = EquipmentSet.get(this.mc.player, iter.hero);
         int slot = Vars.UTILITY_BELT_TYPE.get(this.mc.player);
         float angleIncr = 360.0F / set.size();
         float target = slot * angleIncr;
         if (set.size() > 1) {
            if (slot == 0 && ModifierEquipment.scrollDirection > 0 && Math.abs(this.scroll - (set.size() - 1) * angleIncr) < angleIncr) {
               this.scroll -= 360.0F;
               this.prevScroll = this.scroll;
            } else if (slot == set.size() - 1 && this.scroll < angleIncr && ModifierEquipment.scrollDirection < 0) {
               this.scroll += 360.0F;
               this.prevScroll = this.scroll;
            }
         }

         this.scroll = this.scroll - (this.scroll - target) / 4.0F;
         if (this.highlight == null || this.highlight.length != set.size()) {
            this.highlight = new float[set.size()];
            this.prevHighlight = new float[set.size()];
         }

         if (this.highlight != null) {
            for (int i = 0; i < this.highlight.length; i++) {
               this.highlight[i] = this.highlight[i] - (this.highlight[i] - (i == slot ? 1 : 0)) / 4.0F;
            }
         }
      }
   }

   public float getHighlight(EquipmentSet set, int i) {
      return this.highlight != null && this.highlight.length == set.size() ? SHRenderHelper.interpolate(this.highlight[i], this.prevHighlight[i]) : 0.0F;
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         int slot = Vars.UTILITY_BELT_TYPE.get(this.mc.player);
         HeroIteration iter;
         if ((slot >= 0 || ModifierEquipment.beltTimer > 0.0F || ModifierEquipment.prevBeltTimer > 0.0F)
            && (iter = HeroTracker.iter(this.mc.player)) != null
            && Modifier.EQUIPMENT.test(this.mc.player, iter)) {
            ItemStack stack = this.mc.player.getMainHandItem();
            if (!stack.isEmpty() && stack.getItem() instanceof IGun) {
               return;
            }

            Vec3 color = AbstractRenderPropColor.get(iter, this.mc.player, RenderPropEquipmentWheel.class, SHRenderHelper.BLACK);
            EquipmentSet set = EquipmentSet.get(this.mc.player, iter.hero);
            float timer = SHRenderHelper.interpolate(ModifierEquipment.beltTimer, ModifierEquipment.prevBeltTimer);
            if (timer > 0.0F) {
               float angleIncr = 360.0F / set.size();
               float offset = 90.0F - angleIncr / 2.0F - SHRenderHelper.interpolate(this.scroll, this.prevScroll);
               float radius = 80.0F * timer;
               this.graphics.pose().pushPose();
               this.graphics.pose().translate(width / 2, height / 2 + 30, 0.0F);
               this.graphics.pose().mulPose(new org.joml.Quaternionf().rotateX((float)Math.toRadians(80.0F)));
               this.setupAlpha();
               Matrix4f matrix = this.graphics.pose().last().pose();
               this.graphics.flush();

               for (int i = 0; i < set.size(); i++) {
                  float hl = this.getHighlight(set, i);
                  float[] r = new float[]{0.0F, radius};
                  r[0] = r[1] * 0.5F;
                  Vec3 seg = SHRenderHelper.fade(SHRenderHelper.BLACK, color, hl);
                  float sa = 0.15F + hl * 0.4F;
                  BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
                  for (float f = angleIncr; f > 0.0F; f--) {
                     float rad0 = (float)Math.toRadians(offset + f + i * angleIncr - 1.0F);
                     float rad1 = (float)Math.toRadians(offset + f + i * angleIncr);
                     vertex(buffer, matrix, Mth.cos(rad1) * r[0], Mth.sin(rad1) * r[0], 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
                     vertex(buffer, matrix, Mth.cos(rad1) * r[1], Mth.sin(rad1) * r[1], 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
                     vertex(buffer, matrix, Mth.cos(rad0) * r[1], Mth.sin(rad0) * r[1], 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
                     vertex(buffer, matrix, Mth.cos(rad0) * r[0], Mth.sin(rad0) * r[0], 0.0F).setColor((float)seg.x, (float)seg.y, (float)seg.z, sa);
                  }

                  RenderSystem.setShader(GameRenderer::getPositionColorShader);
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  BufferUploader.drawWithShader(buffer.build());
               }

               for (int i = 0; i < set.size(); i++) {
                  Equipment entry = set.get(i);
                  float hl = this.getHighlight(set, i);
                  float scale = (0.75F + hl * 0.25F) * timer;
                  int opacity = Math.round(255.0F * hl * timer);

                  for (float f = angleIncr; f > 0.0F; f--) {
                     float angle = (float)Math.toRadians(offset + f + i * angleIncr);
                     if (f == (int)(angleIncr / 2.0F)) {
                        double xPos = Mth.cos(angle) * radius;
                        double yPos = Mth.sin(angle) * radius;
                        int x = (int)(xPos * 0.75);
                        int y = (int)(yPos * 0.75);
                        this.graphics.pose().pushPose();
                        this.graphics.pose().translate(x, y, 0.0F);
                        this.graphics.pose().mulPose(new org.joml.Quaternionf().rotateX((float)Math.toRadians(-80.0F)));
                        this.graphics.pose().translate(0.0F, -hl * 4.0F, 300.0F);
                        if (opacity > 3) {
                           this.drawCentered(entry.equipmentType.getLocalizedName(), 0, 10, 16777215 | opacity << 24);
                        }

                        this.graphics.pose().scale(scale, scale, scale);
                        this.graphics.pose().pushPose();
                        this.graphics.pose().scale(2.0F, 2.0F, 2.0F);
                        this.graphics.pose().translate(0.0F, -hl * 5.0F, 0.0F);
                        this.glColor(1.0F, 1.0F, 1.0F, 0.3F + hl * 0.7F);
                        this.bindTexture(ICONS);
                        this.blit(-9, -11, 0 + entry.equipmentType.ordinal * 18, 65, 18, 18);
                        this.graphics.pose().popPose();
                        this.graphics.pose().translate(0.0F, 4.0F - hl * 8.0F, 0.0F);
                        this.glColor(0.0F, 0.0F, 0.0F, hl * timer);
                        this.fillRect(-18, 8, 36, 2);
                        float c = 1.0F - entry.getRenderCooldown();
                        if (c > 0.0F) {
                           this.glColor(1.0F, 1.0F, 1.0F, hl * timer);
                           this.fillRect(-18, 8, (int)(c * 36.0F), 2);
                        }

                        this.resetColor();
                        if (opacity > 3) {
                           String s = (entry.usesRemaining <= 0 ? ChatFormatting.RED.toString() : "") + entry.usesRemaining;
                           this.drawString(s, 18 - this.stringWidth(s), -2, 16777215 | opacity << 24);
                        }

                        this.graphics.pose().popPose();
                     }
                  }
               }

               this.graphics.pose().popPose();
            }

            Equipment entry;
            if (slot >= 0 && (entry = set.get(slot)) != null) {
               float alpha = 1.0F - timer;
               if (alpha > 0.0F) {
                  int opacity = Math.round(255.0F * alpha);
                  this.setupAlpha();
                  this.graphics.pose().pushPose();
                  this.graphics.pose().translate(width / 2, height / 2 + 25, 0.0F);
                  this.glColor(1.0F, 1.0F, 1.0F, alpha);
                  this.bindTexture(ICONS);
                  this.blit(-9, -9, 0 + Equipment.get(this.mc.player, iter.hero).equipmentType.ordinal * 18, 65, 18, 18);
                  if (opacity > 3) {
                     String s = (entry.usesRemaining <= 0 ? ChatFormatting.RED.toString() : "") + entry.usesRemaining;
                     this.drawString(s, 10 - this.stringWidth(s), 1, 16777215 | opacity << 24);
                  }

                  this.graphics.pose().popPose();
                  this.glColor(0.0F, 0.0F, 0.0F, alpha);
                  this.fillRect(width / 2 - 9, height / 2 + 14, 18, 2);
                  this.glColor(0.247F, 0.247F, 0.247F, alpha);
                  this.fillRect(width / 2 - 9, height / 2 + 14, 17, 1);
                  float c = 1.0F - entry.getRenderCooldown();
                  if (c > 0.0F) {
                     this.glColor(1.0F, 1.0F, 1.0F, alpha);
                     this.fillRect(width / 2 - 9, height / 2 + 14, (int)(c * 17.0F), 1);
                  }

                  this.resetColor();
               }
            }

            this.finishAlpha();
         }
      }
   }
}
