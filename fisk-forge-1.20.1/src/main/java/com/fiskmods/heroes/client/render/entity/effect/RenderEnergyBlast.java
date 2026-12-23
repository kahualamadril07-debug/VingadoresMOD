package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.BeamRenderData;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyBlast;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityEnergyBlast;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import javax.vecmath.Point3f;
import net.minecraft.client.player.LocalPlayer;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderEnergyBlast extends Render {
   private static final BeamRenderData DEFAULT_DATA;

   public RenderEnergyBlast() {
   }

   public void doRender(EntityEnergyBlast entity, double x, double y, double z, float entityYaw, float partialTicks) {
      LivingEntity caster = entity.casterEntity;
      if (caster != null) {
         HeroIteration iter = HeroTracker.iter(caster);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(caster);
         boolean isFirstPerson = isClientPlayer && this.renderManager.options.thirdPersonView == 0;
         float time = entity.ticksExisted + partialTicks;
         float alpha = (float)Math.sin(Math.PI * time / 3.0);
         float scale = isFirstPerson ? 1.0F : Vars.SCALE.interpolate(caster);
         double srcX = SHRenderHelper.interpolate(caster.posX, caster.lastTickPosX);
         double srcY = SHRenderHelper.interpolate(caster.posY, caster.lastTickPosY) + Vectors.getOffset(caster);
         double srcZ = SHRenderHelper.interpolate(caster.posZ, caster.lastTickPosZ);
         double dstX = SHRenderHelper.interpolate(entity.posX, entity.lastTickPosX);
         double dstY = SHRenderHelper.interpolate(entity.posY, entity.lastTickPosY);
         double dstZ = SHRenderHelper.interpolate(entity.posZ, entity.lastTickPosZ);
         float pitch = 0.0F;
         float yaw = 0.0F;
         float yawOffset;
         HumanoidModel biped;
         Matrix m;
         if (isFirstPerson) {
            LocalPlayer player = (LocalPlayer)caster;
            pitch = SHRenderHelper.interpolate(caster.rotationPitch, caster.prevRotationPitch);
            yaw = SHRenderHelper.interpolate(caster.rotationYaw, caster.prevRotationYaw);
            pitch -= (pitch - SHRenderHelper.interpolate(player.renderArmPitch, player.prevRenderArmPitch)) * 0.1F;
            yaw -= (yaw - SHRenderHelper.interpolate(player.renderArmYaw, player.prevRenderArmYaw)) * 0.1F;
            yawOffset = 0.0F;
            biped = null;
            m = null;
         } else {
            biped = ModelHelper.getModel(caster);
            yawOffset = SHRenderHelper.interpolate(caster.renderYawOffset, caster.prevRenderYawOffset);
            Mocap.setup(caster, m = new Matrix(), scale, srcX, srcY -= 0.21F * caster.height / 1.8F, srcZ, partialTicks);
         }

         GL11.glPushMatrix();
         GL11.glTranslated(x - dstX, y - dstY, z - dstZ);
         Vec3 src = Vec3.createVectorHelper(srcX, srcY, srcZ);
         Vec3 dst = Vec3.createVectorHelper(dstX, dstY, dstZ);
         float pitchf = pitch;
         float yawf = yaw;
         float scalef = scale / 16.0F;

         for (BeamRenderData data : AbstractRenderPropBeam.getAll(iter, caster, RenderPropEnergyBlast.class, BeamRenderData.ENERGY_BLAST)) {
            JsonBeam type = data.getBeamType() == null ? SHResourceHandler.getRepulsorBeam() : data.getBeamType();
            if (type != null) {
               BodyPart anchorPart = data.hasAnchor() ? data.getAnchor() : BeamRenderData.ENERGY_BLAST.getAnchor();

               for (BeamAspect aspect : type.aspects) {
                  aspect.renderer.preRender(false);

                  for (BeamConstlnHolder.Beam beam : data.getBeams()) {
                     Vec3 src1 = entity.computeClientOffset(isFirstPerson, HolderAccess.getOffset(beam, isFirstPerson), offset -> {
                        if (isFirstPerson) {
                           Vec3 v = Vec3.createVectorHelper(offset.x * scalef, -offset.y * scalef, -offset.z * scalef);
                           v.rotateAroundX(-((float)Math.toRadians(pitchf)));
                           v.rotateAroundY(-((float)Math.toRadians(yawf)));
                           return Vectors.add(src, v);
                        } else {
                           BodyPart part = HolderAccess.getAnchor(beam);
                           return Vectors.add(src, Mocap.orient(caster, biped, part == null ? anchorPart : part, offset, m, yawOffset, scalef, isClientPlayer));
                        }
                     });
                     aspect.renderer
                        .render(
                           entity,
                           beam.size,
                           aspect.scale,
                           beam.seed,
                           src1,
                           dst,
                           data.getColor(),
                           alpha * aspect.opacityStart,
                           alpha * aspect.opacityEnd,
                           1.0F,
                           1.0F,
                           time,
                           scalef,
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

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntityEnergyBlast)entity, x, y, z, entityYaw, partialTicks);
   }

   static {
      BeamConstlnHolder.Beam beam = new BeamConstlnHolder.Beam(-0.5F, 9.0F, 0.0F, 1.5F, 1.5F);
      beam.firstPerson = new Point3f(-4.5F, 3.75F, -8.0F);
      DEFAULT_DATA = new BeamRenderData(beam, SHRenderHelper.getColorFromHex(16770940), BodyPart.RIGHT_ARM);
   }
}
