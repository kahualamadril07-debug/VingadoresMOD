package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.BeamRenderData;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.client.render.hero.property.RenderPropRepulsorBlast;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public enum LaserProjectileRenderer implements ProjectileRenderer {
   REPULSOR(SHResourceHandler::getRepulsorBeam, RenderPropRepulsorBlast.class, BeamRenderData.REPULSOR);

   private final Supplier<JsonBeam> fallback;
   public final BeamRenderData defaultData;
   private final Class<? extends AbstractRenderPropBeam> propClass;

   LaserProjectileRenderer(Supplier<JsonBeam> fallback, Class<? extends AbstractRenderPropBeam> effect, BeamRenderData defaultData) {
      this.fallback = fallback;
      this.propClass = effect;
      this.defaultData = defaultData;
   }

   public List<BeamRenderData> getRenderData(Entity entity, HeroIteration iter) {
      return AbstractRenderPropBeam.getAll(iter, entity, this.propClass, this.defaultData);
   }

   @Override
   public void render(TrackingProjectile projectile, double viewX, double viewY, double viewZ, float partialTicks) {
      if (projectile.clientData != null) {
         double trailLength = projectile.ray.getTrailLength();
         Vec3 tail = projectile.ray.getOffsetClientPosition(-trailLength);
         Vec3 head = projectile.ray.getOffsetClientPosition(0.0);
         double d = tail.squareDistanceTo(head);
         if (d > 0.0) {
            Entity shooter = projectile.ray.getShooter();
            float fade = (float)projectile.getTrailFade();
            float t = (float)SHRenderHelper.interpolate(projectile.ray.progress, projectile.ray.prevProgress);
            float f = (float)(0.25 + 2.0 * Math.sin(Math.PI * Math.min(t / 6.0F, 1.0F)));
            GL11.glPushMatrix();
            GL11.glTranslated(-viewX, -viewY, -viewZ);

            for (Entry<BeamRenderData, Collection<Pair<BeamConstlnHolder.Beam, Vec3>>> e : ((Multimap)projectile.clientData).asMap().entrySet()) {
               JsonBeam type = e.getKey().getBeamType() == null ? this.fallback.get() : e.getKey().getBeamType();
               if (type != null) {
                  float alpha = fade;
                  float alpha0 = alpha - Math.min(f / 2.5F, 1.0F);
                  boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(shooter);
                  boolean isFirstPerson = isClientPlayer && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0;

                  for (BeamAspect aspect : type.aspects) {
                     aspect.renderer.preRender(false);

                     for (Pair<BeamConstlnHolder.Beam, Vec3> p : e.getValue()) {
                        Vec3 src = projectile.ray.getOffsetPosition(p.getValue(), -trailLength, partialTicks);
                        Vec3 dst = projectile.ray.getOffsetPosition(p.getValue(), 0.0, partialTicks);

                        for (BeamConstlnHolder.Beam beam : e.getKey().getBeams()) {
                           aspect.renderer
                              .render(
                                 shooter,
                                 beam.size,
                                 aspect.scale,
                                 beam.seed,
                                 src,
                                 dst,
                                 e.getKey().getColor(),
                                 alpha0 * aspect.opacityStart,
                                 alpha * aspect.opacityEnd,
                                 1.0F,
                                 f,
                                 t,
                                 0.0625F,
                                 isClientPlayer,
                                 isFirstPerson,
                                 partialTicks
                              );
                        }
                     }

                     aspect.renderer.postRender(false);
                  }
               }
            }

            GL11.glPopMatrix();
         }
      }
   }

   @Override
   public void offset(
      TrackingProjectile projectile,
      LivingEntity entity,
      Matrix m,
      HumanoidModel biped,
      Vec3 pos,
      double yOffset,
      float yaw,
      float yawOffset,
      float pitch,
      float scale,
      boolean isFirstPerson,
      boolean isClientPlayer
   ) {
      Multimap<BeamRenderData, Pair<BeamConstlnHolder.Beam, Vec3>> map = HashMultimap.create();
      HeroIteration iter = HeroTracker.iter(entity);

      for (BeamRenderData data : this.getRenderData(entity, iter)) {
         for (BeamConstlnHolder.Beam beam : data.getBeams()) {
            Vec3 offsets = Vectors.multiply(Vectors.fromPoint(HolderAccess.getOffset(beam, isFirstPerson)), scale / 16.0F);
            Vec3 v;
            if (isFirstPerson) {
               v = Vec3.createVectorHelper(offsets.xCoord, -offsets.yCoord, -offsets.zCoord);
               v.rotateAroundX(-((float)Math.toRadians(pitch)));
               v.rotateAroundY(-((float)Math.toRadians(yaw)));
               v.yCoord += 0.21F * scale;
            } else {
               BodyPart anchorPart = data.hasAnchor() ? data.getAnchor() : this.defaultData.getAnchor();
               BodyPart part = HolderAccess.getAnchor(beam);
               v = RenderPropParticles.orient(entity, biped, part == null ? anchorPart : part, offsets, m, yawOffset, scale, isClientPlayer)
                  .addVector(0.0, -yOffset, 0.0);
            }

            map.put(data, Pair.of(beam, Vectors.add(v, pos)));
         }
      }

      projectile.clientData = map;
   }

   @Override
   public ProjectileRenderLayer getRenderLayer() {
      return ProjectileRenderLayers.LASER;
   }
}
