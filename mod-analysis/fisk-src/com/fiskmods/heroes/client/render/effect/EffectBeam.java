package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.animation.GLProxy;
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
import com.fiskmods.heroes.util.Vectors;
import com.google.common.collect.ImmutableList;
import java.util.function.Supplier;
import javax.vecmath.Point3f;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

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
   public void doRender(Effect.Entry e, EntityLivingBase anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      float timer = this.data.interpolate(anchor);
      if (timer > 0.0F) {
         HeroIteration iter = HeroTracker.iter(anchor);
         float headYaw = SHRenderHelper.interpolate(anchor.field_70759_as, anchor.field_70758_at);
         float time = anchor.field_70173_aa + partialTicks;
         double range = Vars.HEAT_VISION_LENGTH.interpolate(anchor);
         double yOffset = Vectors.getOffset(anchor);
         float pitch = SHRenderHelper.interpolate(anchor.field_70125_A, anchor.field_70127_C);
         float scale = Vars.SCALE.interpolate(anchor);
         ModelBiped biped = null;
         Matrix m = null;
         if (isFirstPerson) {
            EntityPlayerSP player = (EntityPlayerSP)anchor;
            pitch -= (pitch - SHRenderHelper.interpolate(player.field_71155_g, player.field_71164_i)) * 0.1F;
         } else {
            double srcX = SHRenderHelper.interpolate(anchor.field_70165_t, anchor.field_70142_S);
            double srcY = SHRenderHelper.interpolate(anchor.field_70163_u, anchor.field_70137_T) + (yOffset -= 0.21F * anchor.field_70131_O / 1.8F);
            double srcZ = SHRenderHelper.interpolate(anchor.field_70161_v, anchor.field_70136_U);
            biped = ModelHelper.getModel(anchor);
            Mocap.setup(anchor, m = new Matrix(), scale, srcX, srcY, srcZ, partialTicks);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, (float)yOffset, 0.0F);
         BeamRenderData defData = this.defaultData == null ? DEFAULT_DATA : this.defaultData;
         scale /= 16.0F;

         for (BeamRenderData data : AbstractRenderPropBeam.getAll(iter, anchor, this.propClass, defData)) {
            JsonBeam type = data.getBeamType() == null ? this.fallback.get() : data.getBeamType();
            if (type != null) {
               BodyPart anchorPart = data.hasAnchor() ? data.getAnchor() : defData.getAnchor();
               float var30;
               if (isFirstPerson) {
                  EntityPlayerSP player = (EntityPlayerSP)anchor;
                  var30 = SHRenderHelper.interpolate(anchor.field_70177_z, anchor.field_70126_B);
                  var30 -= (var30 - SHRenderHelper.interpolate(player.field_71154_f, player.field_71163_h)) * 0.1F;
               } else if (!data.hasAnchor() && !data.isBodyAnchored()) {
                  var30 = headYaw;
               } else {
                  var30 = SHRenderHelper.interpolate(anchor.field_70761_aq, anchor.field_70760_ar);
               }

               GL11.glPushMatrix();
               GL11.glRotatef(-var30, 0.0F, 1.0F, 0.0F);
               if (isFirstPerson || !data.hasAnchor() && !data.isBodyAnchored()) {
                  GL11.glRotatef(pitch, 1.0F, 0.0F, 0.0F);
               }

               if (isFirstPerson) {
                  CameraHandler.orient(GLProxy.RENDER, partialTicks);
               }

               this.renderBeams(
                  anchor, type, data, m, biped, anchorPart, headYaw, var30, pitch, range, timer, time, scale, partialTicks, isClientPlayer, isFirstPerson
               );
               GL11.glPopMatrix();
            }
         }

         GL11.glPopMatrix();
      }
   }

   private void renderBeams(
      EntityLivingBase anchor,
      JsonBeam type,
      BeamRenderData data,
      Matrix m,
      ModelBiped biped,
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
      boolean isFirstPerson
   ) {
      for (BeamAspect aspect : type.aspects) {
         aspect.renderer.preRender(false);

         for (BeamConstlnHolder.Beam beam : data.getBeams()) {
            Point3f offset = HolderAccess.getOffset(beam, isFirstPerson);
            Vec3 src;
            Vec3 dst;
            if (isFirstPerson) {
               dst = Vec3.func_72443_a(0.0, 0.0, range);
               if (data.hasAnchor()) {
                  src = Vec3.func_72443_a(offset.x * scale, -offset.y * scale, -offset.z * scale);
               } else {
                  src = Vec3.func_72443_a(offset.x * scale, offset.y * scale - 0.2F, offset.z * scale - 0.2F);
               }
            } else {
               dst = Vec3.func_72443_a(0.0, 4.0F * scale * (1.0F - Math.abs(pitch) / 90.0F), range);
               if (data.hasAnchor()) {
                  BodyPart part = HolderAccess.getAnchor(beam);
                  src = Mocap.orient(anchor, biped, part == null ? anchorPart : part, offset, m, 0.0F, scale, isClientPlayer);
               } else {
                  src = Vec3.func_72443_a(offset.x * scale, offset.y * scale, (offset.z + 4.0F) * scale);
                  if (!isClientPlayer && anchor.func_70093_af()) {
                     src.field_72448_b -= 2.0F * scale;
                  }
               }

               if (data.hasAnchor() || data.isBodyAnchored()) {
                  dst.func_72440_a(-((float)Math.toRadians(pitch)));
                  dst.func_72442_b((float)Math.toRadians(yaw - headYaw));
               }
            }

            aspect.renderer
               .render(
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
                  partialTicks
               );
         }

         aspect.renderer.postRender(false);
      }
   }

   @Override
   public void onUpdate(Effect.Entry e, EntityLivingBase anchor) {
      if (this.data.interpolate(anchor) == 0.0F || !this.predicate.test(anchor)) {
         e.markForDeletion();
      }
   }

   private static boolean isUsingColdGun(EntityLivingBase e, HeroIteration h) {
      return e.func_70694_bm() != null && e.func_70694_bm().func_77973_b() == ModItems.coldGun;
   }

   static {
      BeamConstlnHolder.Beam b1 = new BeamConstlnHolder.Beam(2.2F, -3.3F, -4.0F, 1.0F, 0.5F);
      BeamConstlnHolder.Beam b2 = new BeamConstlnHolder.Beam(-2.2F, -3.3F, -4.0F, 1.0F, 0.5F);
      b1.firstPerson = new Point3f(2.2F, 0.0F, 2.0F);
      b2.firstPerson = new Point3f(-2.2F, 0.0F, 2.0F);
      DEFAULT_DATA = new BeamRenderData(ImmutableList.of(b1, b2), SHRenderHelper.RED, BodyPart.HEAD);
   }
}
