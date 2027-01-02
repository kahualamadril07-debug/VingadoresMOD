package com.fiskmods.fisktag.client.render.projectile;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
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
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de FTLaserProjectileRenderer (1.7.10): render dos lasers fisktag
 * (ancorados na arma ou nao). O glTranslated(-view) do original vira o
 * translate(-view) na PoseStack do estagio de mundo (os beam renderers do port
 * recebem a pose explicita).
 *
 * <p>NOTA (1.21.1): a assinatura do offset no port perdeu a Matrix utilitaria
 * do mod e o handler passa o modelo nulo (lotes model/prop) — a orientacao em
 * terceira pessoa usa uma Matrix identidade e o biped quando disponivel; a
 * precisao fina entra com o lote render hero.</p>
 */
public enum FTLaserProjectileRenderer implements ProjectileRenderer {
   INSTANCE,
   UNANCHORED;

   @Override
   public void render(TrackingProjectile projectile, PoseStack pose, double viewX, double viewY, double viewZ, float partialTicks) {
      if (projectile.clientData != null) {
         double trailLength = projectile.ray.getTrailLength();
         Vec3 tail = projectile.ray.getOffsetClientPosition(-trailLength);
         Vec3 head = projectile.ray.getOffsetClientPosition(0.0);
         double d = tail.distanceTo(head);
         if (d > 0.0) {
            Entity shooter = projectile.ray.getShooter();
            float fade = (float)projectile.getTrailFade();
            float t = SHRenderHelper.interpolate((float)projectile.ray.progress, (float)projectile.ray.prevProgress);
            float f = (float)(0.25 + 2.0 * Math.sin(Math.PI * Math.min(t / 6.0F, 1.0F)));
            float scale = Vars.SCALE.interpolate(shooter) / 16.0F;

            @SuppressWarnings("unchecked")
            Multimap<Pair<JsonBeam, Vec3>, Pair<BeamConstlnHolder.Beam, Vec3>> beams =
               (Multimap<Pair<JsonBeam, Vec3>, Pair<BeamConstlnHolder.Beam, Vec3>>)projectile.clientData;

            pose.pushPose();
            pose.translate((float)-viewX, (float)-viewY, (float)-viewZ);

            for (Entry<Pair<JsonBeam, Vec3>, Collection<Pair<BeamConstlnHolder.Beam, Vec3>>> e : beams.asMap().entrySet()) {
               JsonBeam type = e.getKey().getKey();
               if (type != null) {
                  float alpha = fade;
                  float alpha0 = alpha - Math.min(f / 2.5F, 1.0F);
                  boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(shooter);
                  boolean isFirstPerson = isClientPlayer && Minecraft.getInstance().options.getCameraType().isFirstPerson();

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
                        aspect.renderer.render(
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
                           partialTicks,
                           pose
                        );
                     }

                     aspect.renderer.postRender(false);
                  }
               }
            }

            pose.popPose();
         }
      }
   }

   @Override
   public void offset(
      TrackingProjectile projectile,
      LivingEntity entity,
      HumanoidModel<?> biped,
      Vec3 pos,
      double yOffset,
      float yaw,
      float yawOffset,
      float pitch,
      float scale,
      boolean isFirstPerson,
      boolean isClientPlayer
   ) {
      ItemStack stack = entity.getMainHandItem();
      WeaponRenderer renderer;
      if (!stack.isEmpty() && stack.getItem() == FTItems.weapon && (renderer = WeaponRenderer.get(ItemFTWeapon.get(stack))) != null) {
         Multimap<Pair<JsonBeam, Vec3>, Pair<BeamConstlnHolder.Beam, Vec3>> map = HashMultimap.create();
         // fiel: NBT "ShootLeft" original — 1.21.1 via CUSTOM_DATA (molde FiskTagWeapon)
         boolean left = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(FiskTagWeapon.SIDE_TAG);

         for (Triple<List<BeamConstlnHolder.Beam>, JsonBeam, Vec3> data : renderer.getBeams(entity)) {
            for (BeamConstlnHolder.Beam beam : data.getLeft()) {
               if (this == UNANCHORED) {
                  map.put(Pair.of(data.getMiddle(), data.getRight()), Pair.of(beam, projectile.ray.getOrigin()));
                  break;
               }

               Vec3 offsets = Vectors.multiply(Vectors.fromPoint(HolderAccess.getOffset(beam, isFirstPerson)), scale / 16.0F);
               if (left) {
                  offsets = new Vec3(-offsets.x, offsets.y, offsets.z);
               }

               Vec3 v;
               if (isFirstPerson) {
                  v = new Vec3(offsets.x, -offsets.y, -offsets.z);
                  v = Vectors.rotateAroundX(v, -Math.toRadians(pitch));
                  v = Vectors.rotateAroundY(v, -Math.toRadians(yaw));
                  v = new Vec3(v.x, v.y + 0.21F * scale, v.z);
               } else {
                  // NOTA (1.21.1): ver javadoc da classe (Matrix identidade / biped nulo do handler)
                  BodyPart part = left ? BodyPart.LEFT_ARM : BodyPart.RIGHT_ARM;
                  ModelBipedMultiLayer model = biped instanceof ModelBipedMultiLayer multi ? multi : null;
                  v = RenderPropParticles.orient(entity, model, part, offsets, new Matrix(), yawOffset, scale, isClientPlayer);
                  v = new Vec3(v.x, v.y - yOffset, v.z);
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
