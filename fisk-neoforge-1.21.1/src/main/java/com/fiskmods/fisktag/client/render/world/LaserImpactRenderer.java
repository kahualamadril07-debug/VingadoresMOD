package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Port fiel de LaserImpactRenderer (fisktag 1.7.10): brilhos de impacto de laser no mundo.
 * NOTA (1.21.1): RenderWorldLast vira RenderLevelStageEvent AFTER_SKY (pose já relativa
 * à câmera); RenderHelper (iluminação padrão) não tem equivalente no shader POSITION_COLOR.
 */
@OnlyIn(Dist.CLIENT)
public enum LaserImpactRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();
   private final List<LaserImpactRenderer.ImpactPoint> impacts = new ArrayList<>();

   LaserImpactRenderer() {
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (!this.mc.isPaused() && this.mc.level != null) {
         this.impacts.removeIf(LaserImpactRenderer.ImpactPoint::tick);
      }
   }

   @SubscribeEvent
   public void onRenderLevelLast(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
         return;
      }

      PoseStack pose = event.getPoseStack();
      RenderSystem.setShader(com.mojang.blaze3d.shaders.GameRenderer::getPositionColorShader);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();

      for (LaserImpactRenderer.ImpactPoint impact : this.impacts) {
         float f = impact.progress();
         float scale = f * Mth.sqrt(impact.radius / 10.0F);
         pose.pushPose();
         pose.translate(impact.pos.x, impact.pos.y, impact.pos.z);
         SHRenderHelper.faceVec(pose, impact.dir);
         pose.mulPose(new org.joml.Quaternionf().setAngleAxis((float)Math.PI / 2.0F, new org.joml.Vector3f(1.0F, 0.0F, 0.0F)));
         this.drawCircle(impact.color(), (float)(Math.PI * (1.0 - Math.pow(1.0F - f, 2.0))), scale, pose.last().pose());
         pose.popPose();
      }

      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }

   private void drawCircle(int color, float fade, float scale, Matrix4f matrix) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
      int corners = 24;
      float angle = (float)Math.toRadians(15.0);
      int a1 = Math.round(190.0F * fade);
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(r, g, b, 0.0F);

      for (int i = 0; i <= 24; i++) {
         float a = (i - 0.5F) * angle;
         double xPos = Math.cos(a) * scale;
         double zPos = Math.sin(a) * scale;
         buffer.addVertex(matrix, (float)xPos, 0.0F, (float)zPos).setColor(r, g, b, a1 / 255.0F);
      }

      buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(r, g, b, 0.0F);
      BufferUploader.drawWithShader(buffer.build());
   }

   public static void addImpact(Vec3 pos, Vec3 dir, float size, Entity thrower) {
      INSTANCE.impacts.add(new LaserImpactRenderer.ImpactPoint(pos, dir, size, 6, thrower));
   }

   public static void addImpact(Vec3 pos, int side, float size, Entity thrower) {
      float f = 0.05F;
      Direction dir = Direction.from3DDataValue(side);
      pos = pos.add(dir.getStepX() * f, dir.getStepY() * f, dir.getStepZ() * f);
      addImpact(pos, new Vec3(dir.getStepX(), dir.getStepY(), dir.getStepZ()), size, thrower);
   }

   private static class ImpactPoint {
      private final Vec3 pos;
      private final Vec3 dir;
      private final float radius;
      private final int maxTicks;
      private final Entity thrower;
      private Integer color;
      private int ticks;

      public ImpactPoint(Vec3 pos, Vec3 dir, float radius, int maxTicks, Entity thrower) {
         this.pos = pos;
         this.dir = dir;
         this.radius = radius;
         this.maxTicks = maxTicks;
         this.thrower = thrower;
      }

      public boolean tick() {
         return ++this.ticks >= this.maxTicks;
      }

      public float progress() {
         return (this.ticks + ClientRenderHandler.renderTick) / this.maxTicks;
      }

      public int color() {
         if (this.color != null) {
            return this.color;
         }

         if (!(this.thrower instanceof LivingEntity any)) {
            return -1;
         }

         ItemStack stack = any.getMainHandItem();
         FiskTagWeapon weapon;
         WeaponRenderer renderer;
         return stack != null && stack.getItem() instanceof ItemFTWeapon && (weapon = ItemFTWeapon.get(stack)) != null && (renderer = WeaponRenderer.get(weapon)) != null
            ? this.color = renderer.getBeamColor(this.thrower)
            : -1;
      }
   }
}
