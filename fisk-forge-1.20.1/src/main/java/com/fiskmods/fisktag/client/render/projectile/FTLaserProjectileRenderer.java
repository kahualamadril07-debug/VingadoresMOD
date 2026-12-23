package com.fiskmods.fisktag.client.render.projectile;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.client.render.projectile.ProjectileRenderLayer;
import com.fiskmods.heroes.client.render.projectile.ProjectileRenderLayers;
import com.fiskmods.heroes.client.render.projectile.ProjectileRenderer;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.Triple;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public enum FTLaserProjectileRenderer implements ProjectileRenderer {
   INSTANCE,
   UNANCHORED;

   FTLaserProjectileRenderer() {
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
            float scale = Vars.SCALE.interpolate(shooter) / 16.0F;
            GL11.glPushMatrix();
            GL11.glTranslated(-viewX, -viewY, -viewZ);

            for (Entry<Pair<JsonBeam, Vec3>, Collection<Pair<BeamConstlnHolder.Beam, Vec3>>> e : ((Multimap)projectile.clientData).asMap().entrySet()) {
               JsonBeam type = e.getKey().getKey();
               if (type != null) {
                  float alpha = fade;
                  float alpha0 = alpha - Math.min(f / 2.5F, 1.0F);
                  boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(shooter);
                  boolean isFirstPerson = isClientPlayer && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0;

                  for (BeamAspect aspect : type.aspects) {
                     aspect.renderer.preRender(false);

                     for (Pair<BeamConstlnHolder.Beam, Vec3> p : e.getValue()) {
                        Vec3 src;
                        Vec3 dst;
                        if (this == UNANCHORED) {
                           src = projectile.ray.getOffsetPosition(-trailLength, partialTicks);
                           dst = projectile.ray.getOffsetPosition(0.0, partialTicks);
                        } else {
                           src = projectile.ray.getOffsetPosition(p.getValue(), -trailLength, partialTicks);
                           dst = projectile.ray.getOffsetPosition(p.getValue(), 0.0, partialTicks);
                        }

                        BeamConstlnHolder.Beam beam = p.getKey();
                        aspect.renderer
                           .render(
                              shooter,
                              beam.size,
                              aspect.scale,
                              beam.seed,
                              src,
                              dst,
                              e.getKey().getValue(),
                              alpha0 * aspect.opacityStart,
                              alpha * aspect.opacityEnd,
                              1.0F,
                              f,
                              t,
                              scale,
                              isClientPlayer,
                              isFirstPerson,
                              partialTicks
                           );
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
      ItemStack stack = entity.getHeldItem();
      WeaponRenderer renderer;
      if (stack != null && stack.getItem() == FTItems.weapon && (renderer = WeaponRenderer.get(ItemFTWeapon.get(stack))) != null) {
         Multimap<Pair<JsonBeam, Vec3>, Pair<BeamConstlnHolder.Beam, Vec3>> map = HashMultimap.create();
         boolean left = stack.hasTagCompound() && stack.getTagCompound().getBoolean("ShootLeft");

         for (Triple<List<BeamConstlnHolder.Beam>, JsonBeam, Vec3> data : renderer.getBeams(entity)) {
            for (BeamConstlnHolder.Beam beam : data.getLeft()) {
               if (this == UNANCHORED) {
                  map.put(Pair.of(data.getMiddle(), data.getRight()), Pair.of(beam, projectile.ray.getOrigin()));
                  break;
               }

               Vec3 offsets = Vectors.multiply(Vectors.fromPoint(HolderAccess.getOffset(beam, isFirstPerson)), scale / 16.0F);
               if (left) {
                  offsets.xCoord *= -1.0;
               }

               Vec3 v;
               if (isFirstPerson) {
                  v = Vec3.createVectorHelper(offsets.xCoord, -offsets.yCoord, -offsets.zCoord);
                  v.rotateAroundX(-((float)Math.toRadians(pitch)));
                  v.rotateAroundY(-((float)Math.toRadians(yaw)));
                  v.yCoord += 0.21F * scale;
               } else {
                  BodyPart part = left ? BodyPart.LEFT_ARM : BodyPart.RIGHT_ARM;
                  v = RenderPropParticles.orient(entity, biped, part, offsets, m, yawOffset, scale, isClientPlayer).addVector(0.0, -yOffset, 0.0);
               }

               map.put(Pair.of(data.getMiddle(), data.getRight()), Pair.of(beam, Vectors.add(v, pos)));
            }
         }

         projectile.clientData = map;
      }
   }

   @Override
   public ProjectileRenderLayer getRenderLayer() {
      return ProjectileRenderLayers.LASER;
   }
}
