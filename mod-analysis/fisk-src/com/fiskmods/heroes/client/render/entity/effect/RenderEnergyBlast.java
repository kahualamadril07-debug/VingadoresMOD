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
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderEnergyBlast extends Render {
   private static final BeamRenderData DEFAULT_DATA;

   public RenderEnergyBlast() {
   }

   public void doRender(EntityEnergyBlast entity, double x, double y, double z, float entityYaw, float partialTicks) {
      EntityLivingBase caster = entity.casterEntity;
      if (caster != null) {
         HeroIteration iter = HeroTracker.iter(caster);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(caster);
         boolean isFirstPerson = isClientPlayer && this.field_76990_c.field_78733_k.field_74320_O == 0;
         float time = entity.field_70173_aa + partialTicks;
         float alpha = (float)Math.sin(Math.PI * time / 3.0);
         float scale = isFirstPerson ? 1.0F : Vars.SCALE.interpolate(caster);
         double srcX = SHRenderHelper.interpolate(caster.field_70165_t, caster.field_70142_S);
         double srcY = SHRenderHelper.interpolate(caster.field_70163_u, caster.field_70137_T) + Vectors.getOffset(caster);
         double srcZ = SHRenderHelper.interpolate(caster.field_70161_v, caster.field_70136_U);
         double dstX = SHRenderHelper.interpolate(entity.field_70165_t, entity.field_70142_S);
         double dstY = SHRenderHelper.interpolate(entity.field_70163_u, entity.field_70137_T);
         double dstZ = SHRenderHelper.interpolate(entity.field_70161_v, entity.field_70136_U);
         float pitch = 0.0F;
         float yaw = 0.0F;
         float yawOffset;
         ModelBiped biped;
         Matrix m;
         if (isFirstPerson) {
            EntityPlayerSP player = (EntityPlayerSP)caster;
            pitch = SHRenderHelper.interpolate(caster.field_70125_A, caster.field_70127_C);
            yaw = SHRenderHelper.interpolate(caster.field_70177_z, caster.field_70126_B);
            pitch -= (pitch - SHRenderHelper.interpolate(player.field_71155_g, player.field_71164_i)) * 0.1F;
            yaw -= (yaw - SHRenderHelper.interpolate(player.field_71154_f, player.field_71163_h)) * 0.1F;
            yawOffset = 0.0F;
            biped = null;
            m = null;
         } else {
            biped = ModelHelper.getModel(caster);
            yawOffset = SHRenderHelper.interpolate(caster.field_70761_aq, caster.field_70760_ar);
            Mocap.setup(caster, m = new Matrix(), scale, srcX, srcY -= 0.21F * caster.field_70131_O / 1.8F, srcZ, partialTicks);
         }

         GL11.glPushMatrix();
         GL11.glTranslated(x - dstX, y - dstY, z - dstZ);
         Vec3 src = Vec3.func_72443_a(srcX, srcY, srcZ);
         Vec3 dst = Vec3.func_72443_a(dstX, dstY, dstZ);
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
                           Vec3 v = Vec3.func_72443_a(offset.x * scalef, -offset.y * scalef, -offset.z * scalef);
                           v.func_72440_a(-((float)Math.toRadians(pitchf)));
                           v.func_72442_b(-((float)Math.toRadians(yawf)));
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

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntityEnergyBlast)entity, x, y, z, entityYaw, partialTicks);
   }

   static {
      BeamConstlnHolder.Beam beam = new BeamConstlnHolder.Beam(-0.5F, 9.0F, 0.0F, 1.5F, 1.5F);
      beam.firstPerson = new Point3f(-4.5F, 3.75F, -8.0F);
      DEFAULT_DATA = new BeamRenderData(beam, SHRenderHelper.getColorFromHex(16770940), BodyPart.RIGHT_ARM);
   }
}
