// Port fiel do original 1.7.10 (Fase 6n) - driver de beams de props (heat vision/energy/charged/cold gun).
// NOTA (1.21.1): matriz GL vira PoseStack (push/translate/rotate); CameraHandler
// orienta a pose atual via GLProxy (era o RENDER global); Vec3 imutavel; os
// campos suavizados do EntityPlayerSP 1.7 (71154_f/71163_h/71155_g/71164_i)
// mapeiam p/ yHeadRotO/yHeadRot e xRotO/xRot (sem equivalente direto).
package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.BeamRenderData;
import com.fiskmods.heroes.client.render.hero.property.RenderPropChargedBeam;
import com.fiskmods.heroes.client.render.hero.property.RenderPropColdGun;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyProj;
import com.fiskmods.heroes.client.render.hero.property.RenderPropHeatVision;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.VecMath.Point3f;
import com.fiskmods.heroes.util.Vectors;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public enum EffectBeam implements Effect {
   HEAT_VISION(Modifier.HEAT_VISION, Vars.HEAT_VISION_TIMER, SHResourceHandler::getHeatVisionBeam, RenderPropHeatVision.class),
   ENERGY_PROJ(Modifier.ENERGY_PROJECTION, Vars.ENERGY_PROJECTION_TIMER, SHResourceHandler::getEnergyProjBeam, RenderPropEnergyProj.class),
   CHARGED_BEAM(Modifier.CHARGED_BEAM, Vars.BEAM_SHOOTING_TIMER, SHResourceHandler::getChargedBeam, RenderPropChargedBeam.class),
   COLD_BEAM(EffectBeam::isUsingColdGun, Vars.GUN_SHOOTING_TIMER, SHResourceHandler::getEnergyManipBeam, RenderPropColdGun.class, BeamRenderData.COLD_GUN);

   public static final BeamRenderData DEFAULT_DATA;
   private final DataPredicate predicate;
   private final DataVarInterp<Float> data;
   private final Supplier<JsonBeam> fallback;
   private final BeamRenderData defaultData;
   private final Class<? extends AbstractRenderPropBeam> propClass;

   EffectBeam(
      DataPredicate pred, DataVarInterp<Float> data, Supplier<JsonBeam> fallback, Class<? extends AbstractRenderPropBeam> effect, BeamRenderData defaultData
   ) {
      this.predicate = pred;
      this.fallback = fallback;
      this.propClass = effect;
      this.data = data;
      this.defaultData = defaultData;
   }

   EffectBeam(DataPredicate pred, DataVarInterp<Float> data, Supplier<JsonBeam> fallback, Class<? extends AbstractRenderPropBeam> effect) {
      this(pred, data, fallback, effect, null);
   }

   @Override
   public void doRender(Effect.Entry e, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks, PoseStack pose) {
      float timer = this.data.interpolate(anchor);
      if (timer > 0.0F) {
         HeroIteration iter = HeroTracker.iter(anchor);
         float headYaw = SHRenderHelper.interpolate(anchor.yHeadRot, anchor.yHeadRotO);
         float time = anchor.tickCount + partialTicks;
         double range = Vars.HEAT_VISION_LENGTH.interpolate(anchor);
         double yOffset = Vectors.getOffset(anchor);
         float pitch = SHRenderHelper.interpolate(anchor.getXRot(), anchor.xRotO);
         float scale = Vars.SCALE.interpolate(anchor);
         ModelBipedMultiLayer biped = null;
         Matrix m = null;
         if (isFirstPerson) {
            Player player = (Player)anchor;
            pitch -= (pitch - SHRenderHelper.interpolate(player.xRotO, player.getXRot())) * 0.1F;
         } else {
            double srcX = SHRenderHelper.interpolate(anchor.getX(), anchor.xo);
            double srcY = SHRenderHelper.interpolate(anchor.getY(), anchor.yo) + (yOffset -= 0.21F * anchor.getBbHeight() / 1.8F);
            double srcZ = SHRenderHelper.interpolate(anchor.getZ(), anchor.zo);
            biped = ModelHelper.getModel(anchor);
            Mocap.setup(anchor, m = new Matrix(), scale, srcX, srcY, srcZ, partialTicks);
         }

         pose.pushPose();
         pose.translate(0.0F, (float)yOffset, 0.0F);
         BeamRenderData defData = this.defaultData == null ? DEFAULT_DATA : this.defaultData;
         scale /= 16.0F;

         for (BeamRenderData data : AbstractRenderPropBeam.getAll(iter, anchor, this.propClass, defData)) {
            JsonBeam type = data.getBeamType() == null ? this.fallback.get() : data.getBeamType();
            if (type != null) {
               BodyPart anchorPart = data.hasAnchor() ? data.getAnchor() : defData.getAnchor();
               float var30;
               if (isFirstPerson) {
                  Player player = (Player)anchor;
                  var30 = SHRenderHelper.interpolate(anchor.yHeadRot, anchor.yHeadRotO);
                  var30 -= (var30 - SHRenderHelper.interpolate(player.yHeadRotO, player.yHeadRot)) * 0.1F;
               } else if (!data.hasAnchor() && !data.isBodyAnchored()) {
                  var30 = headYaw;
               } else {
                  var30 = SHRenderHelper.interpolate(anchor.yBodyRot, anchor.yBodyRotO);
               }

               pose.pushPose();
               pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-var30)));
               if (isFirstPerson || !data.hasAnchor() && !data.isBodyAnchored()) {
                  pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(pitch)));
               }

               if (isFirstPerson) {
                  CameraHandler.orient(new GLProxy(pose), partialTicks);
               }

               this.renderBeams(
                  anchor, type, data, m, biped, anchorPart, headYaw, var30, pitch, range, timer, time, scale, partialTicks, isClientPlayer, isFirstPerson, pose
               );
               pose.popPose();
            }
         }

         pose.popPose();
      }
   }

   private void renderBeams(
      LivingEntity anchor,
      JsonBeam type,
      BeamRenderData data,
      Matrix m,
      ModelBipedMultiLayer biped,
      BodyPart anchorPart,
      float headYaw,
      float yaw,
      float pitch,
      double range,
      float alpha,
      float time,
      float scale,
      float partialTicks,
      boolean isClientPlayer,
      boolean isFirstPerson,
      PoseStack pose
   ) {
      for (BeamAspect aspect : type.aspects) {
         aspect.renderer.preRender(false);

         for (BeamConstlnHolder.Beam beam : data.getBeams()) {
            Point3f offset = HolderAccess.getOffset(beam, isFirstPerson);
            Vec3 src;
            Vec3 dst;
            if (isFirstPerson) {
               dst = new Vec3(0.0, 0.0, range);
               if (data.hasAnchor()) {
                  src = new Vec3(offset.x * scale, -offset.y * scale, -offset.z * scale);
               } else {
                  src = new Vec3(offset.x * scale, offset.y * scale - 0.2F, offset.z * scale - 0.2F);
               }
            } else {
               dst = new Vec3(0.0, 4.0F * scale * (1.0F - Math.abs(pitch) / 90.0F), range);
               if (data.hasAnchor()) {
                  BodyPart part = HolderAccess.getAnchor(beam);
                  src = Mocap.orient(anchor, biped, part == null ? anchorPart : part, new Vector3f(offset.x, offset.y, offset.z), m, 0.0F, scale, isClientPlayer);
               } else {
                  src = new Vec3(offset.x * scale, offset.y * scale, (offset.z + 4.0F) * scale);
                  if (!isClientPlayer && anchor.isCrouching()) {
                     src = new Vec3(src.x, src.y - 2.0F * scale, src.z);
                  }
               }

               if (data.hasAnchor() || data.isBodyAnchored()) {
                  dst = dst.xRot(-((float)Math.toRadians(pitch)));
                  dst = dst.yRot((float)Math.toRadians(yaw - headYaw));
               }
            }

            aspect.renderer.render(
               anchor,
               beam.size,
               aspect.scale,
               beam.seed,
               src,
               dst,
               data.getColor(),
               alpha * aspect.opacityStart,
               alpha * aspect.opacityEnd,
               1.0F,
               1.0F,
               time,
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

   @Override
   public void onUpdate(Effect.Entry e, LivingEntity anchor) {
      if (this.data.interpolate(anchor) == 0.0F || !this.predicate.test(anchor, HeroTracker.iter(anchor))) {
         e.markForDeletion();
      }
   }

   private static boolean isUsingColdGun(LivingEntity e, HeroIteration h) {
      return e.getMainHandItem() != null && e.getMainHandItem().getItem() == ModItems.coldGun;
   }

   static {
      BeamConstlnHolder.Beam b1 = new BeamConstlnHolder.Beam(2.2F, -3.3F, -4.0F, 1.0F, 0.5F);
      BeamConstlnHolder.Beam b2 = new BeamConstlnHolder.Beam(-2.2F, -3.3F, -4.0F, 1.0F, 0.5F);
      b1.firstPerson = new Point3f(2.2F, 0.0F, 2.0F);
      b2.firstPerson = new Point3f(-2.2F, 0.0F, 2.0F);
      DEFAULT_DATA = new BeamRenderData(ImmutableList.of(b1, b2), SHRenderHelper.RED, BodyPart.HEAD);
   }
}
