package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.projectile.ProjectileStartTrackingEvent;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import com.fiskmods.heroes.common.projectile.ProjectileTrail;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.Vectors;
import net.minecraftforge.fml.eventhandler.SubscribeEvent;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.vecmath.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.Frustum;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import com.fiskmods.heroes.client.compat.GL11;

public enum ProjectileRenderHandler {
   INSTANCE;

   private final Minecraft mc = Minecraft.getMinecraft();
   private final ICamera camera = new Frustrum();

   ProjectileRenderHandler() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      ProjectileTracker tracker = ProjectileTracker.get(this.mc.theWorld);
      this.camera
         .setPosition(TileEntityRendererDispatcher.staticPlayerX, TileEntityRendererDispatcher.staticPlayerY, TileEntityRendererDispatcher.staticPlayerZ);
      Map<ProjectileRenderLayer, List<TrackingProjectile>> map = tracker.getProjectiles()
         .stream()
         .collect(Collectors.groupingBy(t -> t.getRenderType().getRenderer().getRenderLayer()));

      for (Entry<ProjectileRenderLayer, List<TrackingProjectile>> e : map.entrySet()) {
         e.getKey().setupRenderLayer();
         e.getValue().forEach(this::renderProjectile);
         e.getKey().cleanRenderLayer();
      }

      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glAlphaFunc(516, 0.003921569F);
      ProjectileRenderLayers.SHADING.setupRenderLayer();
      tracker.getTrails().forEach(this::renderTrail);
      ProjectileRenderLayers.SHADING.cleanRenderLayer();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
   }

   private void renderProjectile(TrackingProjectile projectile) {
      if (this.camera.isBoundingBoxInFrustum(projectile.computeRenderBounds())) {
         ProjectileRenderer renderer = projectile.getRenderType().getRenderer();
         renderer.getRenderLayer().setup(this.mc.theWorld, projectile);
         renderer.render(
            projectile,
            TileEntityRendererDispatcher.staticPlayerX,
            TileEntityRendererDispatcher.staticPlayerY,
            TileEntityRendererDispatcher.staticPlayerZ,
            ClientRenderHandler.renderTick
         );
      }
   }

   private void renderTrail(ProjectileTrail trail) {
      if (this.camera.isBoundingBoxInFrustum(trail.computeRenderBounds())) {
         Tessellator tessellator = Tessellator.instance;
         int i = trail.getBrightnessForRender(this.mc.theWorld, trail.origin);
         float a = Math.max((1.0F - trail.getProgress()) * 0.5F, 0.0F);
         float gs = 0.5F;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, i % 65536, i / 65536.0F);
         tessellator.startDrawingQuads();
         tessellator.setTranslation(
            trail.origin.xCoord - TileEntityRendererDispatcher.staticPlayerX,
            trail.origin.yCoord - TileEntityRendererDispatcher.staticPlayerY,
            trail.origin.zCoord - TileEntityRendererDispatcher.staticPlayerZ
         );
         tessellator.setColorRGBA_F(gs, gs, gs, a);

         for (Point3f[] ap : trail.vertices) {
            for (Point3f p : ap) {
               tessellator.addVertex(p.x, p.y, p.z);
            }
         }

         tessellator.draw();
         tessellator.setTranslation(0.0, 0.0, 0.0);
      }
   }

   @SubscribeEvent
   public void onProjectileStartTracking(ProjectileStartTrackingEvent event) {
      Entity entity = event.projectile.ray.getShooter();
      if (entity instanceof LivingEntity) {
         Vec3 pos = Vectors.getPosition(entity, 1.0F);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && this.mc.gameSettings.thirdPersonView == 0;
         float scale = Vars.SCALE.get(entity);
         float pitch = 0.0F;
         float yaw = 0.0F;
         double yOffset = Vectors.getOffset((LivingEntity)entity);
         double var17;
         pos.yCoord = pos.yCoord + (var17 = yOffset - 0.21F * entity.height / 1.8F);
         ModelBiped biped;
         Matrix m;
         float yawOffset;
         if (isFirstPerson) {
            LocalPlayer player = (LocalPlayer)entity;
            pitch = entity.rotationPitch;
            yaw = entity.rotationYaw;
            pitch -= (pitch - player.renderArmPitch) * 0.1F;
            yaw -= (yaw - player.renderArmYaw) * 0.1F;
            yawOffset = 0.0F;
            biped = null;
            m = null;
         } else {
            biped = ModelHelper.getModel(entity);
            yawOffset = ((LivingEntity)entity).renderYawOffset;
            RenderPropParticles.setup((LivingEntity)entity, m = new Matrix(), pos, scale);
         }

         event.projectile
            .getRenderType()
            .getRenderer()
            .offset(event.projectile, (LivingEntity)entity, m, biped, pos, var17, yaw, yawOffset, pitch, scale, isFirstPerson, isClientPlayer);
      }
   }
}
