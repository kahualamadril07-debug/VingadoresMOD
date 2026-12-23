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
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.vecmath.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

public enum ProjectileRenderHandler {
   INSTANCE;

   private final Minecraft mc = Minecraft.func_71410_x();
   private final ICamera camera = new Frustrum();

   ProjectileRenderHandler() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      ProjectileTracker tracker = ProjectileTracker.get(this.mc.field_71441_e);
      this.camera
         .func_78547_a(TileEntityRendererDispatcher.field_147554_b, TileEntityRendererDispatcher.field_147555_c, TileEntityRendererDispatcher.field_147552_d);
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
      OpenGlHelper.func_148821_a(770, 771, 1, 0);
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
      if (this.camera.func_78546_a(projectile.computeRenderBounds())) {
         ProjectileRenderer renderer = projectile.getRenderType().getRenderer();
         renderer.getRenderLayer().setup(this.mc.field_71441_e, projectile);
         renderer.render(
            projectile,
            TileEntityRendererDispatcher.field_147554_b,
            TileEntityRendererDispatcher.field_147555_c,
            TileEntityRendererDispatcher.field_147552_d,
            ClientRenderHandler.renderTick
         );
      }
   }

   private void renderTrail(ProjectileTrail trail) {
      if (this.camera.func_78546_a(trail.computeRenderBounds())) {
         Tessellator tessellator = Tessellator.field_78398_a;
         int i = trail.getBrightnessForRender(this.mc.field_71441_e, trail.origin);
         float a = Math.max((1.0F - trail.getProgress()) * 0.5F, 0.0F);
         float gs = 0.5F;
         OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, i % 65536, i / 65536.0F);
         tessellator.func_78382_b();
         tessellator.func_78373_b(
            trail.origin.field_72450_a - TileEntityRendererDispatcher.field_147554_b,
            trail.origin.field_72448_b - TileEntityRendererDispatcher.field_147555_c,
            trail.origin.field_72449_c - TileEntityRendererDispatcher.field_147552_d
         );
         tessellator.func_78369_a(gs, gs, gs, a);

         for (Point3f[] ap : trail.vertices) {
            for (Point3f p : ap) {
               tessellator.func_78377_a(p.x, p.y, p.z);
            }
         }

         tessellator.func_78381_a();
         tessellator.func_78373_b(0.0, 0.0, 0.0);
      }
   }

   @SubscribeEvent
   public void onProjectileStartTracking(ProjectileStartTrackingEvent event) {
      Entity entity = event.projectile.ray.getShooter();
      if (entity instanceof EntityLivingBase) {
         Vec3 pos = Vectors.getPosition(entity, 1.0F);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && this.mc.field_71474_y.field_74320_O == 0;
         float scale = Vars.SCALE.get(entity);
         float pitch = 0.0F;
         float yaw = 0.0F;
         double yOffset = Vectors.getOffset((EntityLivingBase)entity);
         double var17;
         pos.field_72448_b = pos.field_72448_b + (var17 = yOffset - 0.21F * entity.field_70131_O / 1.8F);
         ModelBiped biped;
         Matrix m;
         float yawOffset;
         if (isFirstPerson) {
            EntityPlayerSP player = (EntityPlayerSP)entity;
            pitch = entity.field_70125_A;
            yaw = entity.field_70177_z;
            pitch -= (pitch - player.field_71155_g) * 0.1F;
            yaw -= (yaw - player.field_71154_f) * 0.1F;
            yawOffset = 0.0F;
            biped = null;
            m = null;
         } else {
            biped = ModelHelper.getModel(entity);
            yawOffset = ((EntityLivingBase)entity).field_70761_aq;
            RenderPropParticles.setup((EntityLivingBase)entity, m = new Matrix(), pos, scale);
         }

         event.projectile
            .getRenderType()
            .getRenderer()
            .offset(event.projectile, (EntityLivingBase)entity, m, biped, pos, var17, yaw, yawOffset, pitch, scale, isFirstPerson, isClientPlayer);
      }
   }
}
