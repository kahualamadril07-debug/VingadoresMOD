package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.projectile.ProjectileStartTrackingEvent;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import com.fiskmods.heroes.common.projectile.ProjectileTrail;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.fiskmods.heroes.util.VecMath.Point3f; // fiel: vecmath do mod (port)
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Port fiel de ProjectileRenderHandler (1.7.10): desenha projéteis e trilhas no fim
 * do render do mundo. RenderWorldLastEvent vira RenderLevelStageEvent (AFTER_ENTITIES).
 * NOTA (lotes model/prop): culling por frustum removido no 1.21.1 (sem frustum global
 * acessível aqui) e a orientação em terceira pessoa (ModelHelper/RenderPropParticles)
 * entra com esses lotes; primeira pessoa fiel.
 */
public enum ProjectileRenderHandler {
   INSTANCE;

   ProjectileRenderHandler() {
   }

   @SubscribeEvent
   public void onRenderLevelStage(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
         return;
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return;
      }

      ProjectileTracker tracker = ProjectileTracker.get(mc.level);
      Camera camera = mc.gameRenderer.getMainCamera();
      Vec3 view = camera.getPosition();
      PoseStack pose = event.getPoseStack();

      Map<ProjectileRenderLayer, List<TrackingProjectile>> map = tracker.getProjectiles()
         .stream()
         .filter(t -> t.getRenderType().getRenderer() instanceof ProjectileRenderer)
         .collect(Collectors.groupingBy(t -> ((ProjectileRenderer) t.getRenderType().getRenderer()).getRenderLayer()));

      for (Map.Entry<ProjectileRenderLayer, List<TrackingProjectile>> e : map.entrySet()) {
         e.getKey().setupRenderLayer();
         e.getValue().forEach(p -> this.renderProjectile(mc, p, pose, view));
         e.getKey().cleanRenderLayer();
      }

      ProjectileRenderLayers.SHADING.setupRenderLayer();
      tracker.getTrails().forEach(t -> this.renderTrail(t, pose, view));
      ProjectileRenderLayers.SHADING.cleanRenderLayer();
   }

   private void renderProjectile(Minecraft mc, TrackingProjectile projectile, PoseStack pose, Vec3 view) {
      ProjectileRenderer renderer = (ProjectileRenderer) projectile.getRenderType().getRenderer();
      renderer.getRenderLayer().setup(mc.level, projectile);
      renderer.render(projectile, pose, view.x, view.y, view.z, ClientRenderHandler.renderTick);
   }

   private void renderTrail(ProjectileTrail trail, PoseStack pose, Vec3 view) {
      float a = Math.max((1.0F - trail.getProgress()) * 0.5F, 0.0F);
      float gs = 0.5F;
      Matrix4f matrix = pose.last().pose();
      float ox = (float) (trail.origin.x - view.x);
      float oy = (float) (trail.origin.y - view.y);
      float oz = (float) (trail.origin.z - view.z);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

      // fiel: translada para a origem e emite os vértices da trilha
      for (Point3f[] ap : trail.vertices) {
         for (Point3f p : ap) {
            float x = ox + p.x;
            float y = oy + p.y;
            float z = oz + p.z;
            float nx = matrix.m00() * x + matrix.m10() * y + matrix.m20() * z + matrix.m30();
            float ny = matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31();
            float nz = matrix.m02() * x + matrix.m12() * y + matrix.m22() * z + matrix.m32();
            buffer.addVertex(nx, ny, nz).setColor(gs, gs, gs, a);
         }
      }

      BufferUploader.drawWithShader(buffer.build());
   }

   @SubscribeEvent
   public void onProjectileStartTracking(ProjectileStartTrackingEvent event) {
      Minecraft mc = Minecraft.getInstance();
      Entity entity = event.projectile.ray.getShooter();
      if (entity instanceof LivingEntity) {
         Vec3 pos = Vectors.getPosition(entity, ClientRenderHandler.renderTick);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && mc.options.getCameraType().isFirstPerson();
         float scale = Vars.SCALE.get(entity);
         float pitch = 0.0F;
         float yaw = 0.0F;
         double yOffset = Vectors.getOffset(entity);
         double var17 = yOffset - 0.21F * entity.getBbHeight() / 1.8F;
         pos = new Vec3(pos.x, pos.y + var17, pos.z);
         float yawOffset;
         if (isFirstPerson) {
            LocalPlayer player = (LocalPlayer) entity;
            pitch = entity.getXRot();
            yaw = entity.getYRot();
            pitch -= (pitch - player.xRotO) * 0.1F;
            yaw -= (yaw - player.yRotO) * 0.1F;
            yawOffset = 0.0F;
         } else {
            // NOTA (lotes model/prop): ModelHelper.getModel + RenderPropParticles.setup
            yawOffset = ((LivingEntity) entity).yBodyRot;
         }

         Object renderer = event.projectile.getRenderType().getRenderer();
         if (renderer instanceof ProjectileRenderer) {
            ((ProjectileRenderer) renderer).offset(
               event.projectile, (LivingEntity) entity, null, pos, var17, yaw, yawOffset, pitch, scale, isFirstPerson, isClientPlayer
            );
         }
      }
   }
}
