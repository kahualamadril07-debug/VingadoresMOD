package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.CameraHandler;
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
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyManip;
import com.fiskmods.heroes.client.render.hero.property.RenderPropLightningCast;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.AbstractEntityBlastEffect;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.function.Supplier;
import javax.vecmath.Point3f;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderBlastEffect extends Render {
   public static final RenderBlastEffect LIGHTNING_CAST = new RenderBlastEffect(
      7, SHResourceHandler::getLightningBeam, BeamRenderData.LIGHTNING_CAST, RenderPropLightningCast.class
   );
   public static final RenderBlastEffect ENERGY_DISCHARGE = new RenderBlastEffect(
      7, SHResourceHandler::getEnergyManipBeam, BeamRenderData.ENERGY_DISCHARGE, RenderPropEnergyManip.class
   );
   private final int maxTicks;
   private final Supplier<JsonBeam> fallback;
   private final BeamRenderData defaultData;
   private final Class<? extends AbstractRenderPropBeam> propClass;

   public RenderBlastEffect(int maxTicks, Supplier<JsonBeam> fallback, BeamRenderData defaultData, Class<? extends AbstractRenderPropBeam> effect) {
      this.maxTicks = maxTicks;
      this.fallback = fallback;
      this.defaultData = defaultData;
      this.propClass = effect;
   }

   public void doRender(AbstractEntityBlastEffect entity, double x, double y, double z, float entityYaw, float partialTicks) {
      Entity anchor = entity.anchorEntity;
      EntityLivingBase caster = entity.casterEntity;
      if (anchor != null && caster != null) {
         HeroIteration iter = HeroTracker.iter(caster);
         boolean isClientPlayer = anchor == caster && FiskHeroes.proxy.isClientPlayer(anchor);
         boolean isFirstPerson = isClientPlayer && this.field_76990_c.field_78733_k.field_74320_O == 0;
         float time = entity.field_70173_aa + partialTicks;
         float alpha = (float)Math.sin(Math.PI * time / this.maxTicks);
         float scale = isFirstPerson ? 1.0F : Vars.SCALE.interpolate(caster);
         double srcX = SHRenderHelper.interpolate(anchor.field_70165_t, anchor.field_70142_S);
         double srcY = SHRenderHelper.interpolate(anchor.field_70163_u, anchor.field_70137_T);
         double srcZ = SHRenderHelper.interpolate(anchor.field_70161_v, anchor.field_70136_U);
         double dstX = SHRenderHelper.interpolate(entity.field_70165_t, entity.field_70142_S);
         double dstY = SHRenderHelper.interpolate(entity.field_70163_u, entity.field_70137_T);
         double dstZ = SHRenderHelper.interpolate(entity.field_70161_v, entity.field_70136_U);
         float yawOffset;
         ModelBiped biped;
         Matrix m;
         if (anchor == caster) {
            srcY += Vectors.getOffset(caster);
            if (isFirstPerson) {
               EntityPlayerSP player = (EntityPlayerSP)anchor;
               float pitch = SHRenderHelper.interpolate(anchor.field_70125_A, anchor.field_70127_C);
               float yaw = SHRenderHelper.interpolate(anchor.field_70177_z, anchor.field_70126_B);
               pitch -= (pitch - SHRenderHelper.interpolate(player.field_71155_g, player.field_71164_i)) * 0.1F;
               yaw -= (yaw - SHRenderHelper.interpolate(player.field_71154_f, player.field_71163_h)) * 0.1F;
               yawOffset = 0.0F;
               biped = null;
               m = new Matrix();
               m.rotate(-yaw, 0.0, 1.0, 0.0);
               m.rotate(pitch, 1.0, 0.0, 0.0);
               CameraHandler.orient(m, partialTicks);
            } else {
               biped = ModelHelper.getModel(caster);
               yawOffset = SHRenderHelper.interpolate(caster.field_70761_aq, caster.field_70760_ar);
               Mocap.setup(caster, m = new Matrix(), scale, srcX, srcY -= 0.21F * caster.field_70131_O / 1.8F, srcZ, partialTicks);
            }
         } else {
            srcY += anchor.field_70131_O / 2.0F;
            yawOffset = 0.0F;
            biped = null;
            m = null;
            if (!isClientPlayer && anchor instanceof EntityPlayer) {
               srcY -= 1.62F;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslated(x - dstX, y - dstY, z - dstZ);
         Vec3 src = Vec3.func_72443_a(srcX, srcY, srcZ);
         Vec3 dst = Vec3.func_72443_a(dstX, dstY, dstZ);
         double range = src.func_72438_d(dst);
         scale /= 16.0F;

         for (BeamRenderData data : AbstractRenderPropBeam.getAll(iter, caster, this.propClass, this.defaultData)) {
            JsonBeam type = data.getBeamType() == null ? this.fallback.get() : data.getBeamType();
            if (type != null) {
               BodyPart anchorPart = data.hasAnchor() ? data.getAnchor() : this.defaultData.getAnchor();

               for (BeamAspect aspect : type.aspects) {
                  aspect.renderer.preRender(false);

                  for (BeamConstlnHolder.Beam beam : data.getBeams()) {
                     Point3f offset = HolderAccess.getOffset(beam, isFirstPerson);
                     Vec3 src1 = src;
                     if (isFirstPerson) {
                        Point3f p = new Point3f(offset.x * scale, -offset.y * scale, -offset.z * scale);
                        m.transform(p);
                        src1 = src.func_72441_c(p.x, p.y, p.z);
                     } else if (anchor == caster) {
                        BodyPart part = HolderAccess.getAnchor(beam);
                        src1 = Vectors.add(src, Mocap.orient(caster, biped, part == null ? anchorPart : part, offset, m, yawOffset, scale, isClientPlayer));
                     }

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

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((AbstractEntityBlastEffect)entity, x, y, z, entityYaw, partialTicks);
   }
}
