package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ModelHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTentacles;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import java.util.function.Consumer;
import javax.vecmath.Point3f;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public enum EffectTentacles implements Effect {
   INSTANCE;

   EffectTentacles() {
   }

   @Override
   public void doRender(Effect.Entry e, EntityLivingBase anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      List<Integer> list = Vars.TENTACLES.get(anchor);
      if (list != null) {
         HeroRenderer renderer = HeroRenderer.get(HeroTracker.iter(anchor), anchor);
         RenderPropTentacles prop = renderer.getProp(RenderPropTentacles.class, anchor);
         if (prop != null && (prop.getSegment() != null || prop.getHead() != null)) {
            float yaw = SHRenderHelper.interpolate(anchor.field_70761_aq, anchor.field_70760_ar);
            float scale = (isFirstPerson ? 1.0F : Vars.SCALE.interpolate(anchor)) / 16.0F;
            ModelBiped biped = isFirstPerson ? null : ModelHelper.getModel(anchor);
            Matrix m = new Matrix();
            m.scale(-1.0, 1.0, 1.0);
            if (isFirstPerson) {
               yaw = SHRenderHelper.interpolate(anchor.field_70177_z, anchor.field_70126_B);
            }

            if (anchor.field_70173_aa == 0) {
               anchor.field_70142_S = anchor.field_70165_t;
               anchor.field_70137_T = anchor.field_70163_u;
               anchor.field_70136_U = anchor.field_70161_v;
            }

            double x = anchor.field_70142_S + (anchor.field_70165_t - anchor.field_70142_S) * partialTicks;
            double y = anchor.field_70137_T + (anchor.field_70163_u - anchor.field_70137_T) * partialTicks;
            double z = anchor.field_70136_U + (anchor.field_70161_v - anchor.field_70136_U) * partialTicks;
            float timer = FiskMath.curve(Vars.TENTACLE_EXTEND_TIMER.interpolate(anchor, partialTicks));
            GL11.glPushMatrix();
            GL11.glTranslated(-x, -y, -z);
            y += Vectors.getOffset(anchor) - (isFirstPerson ? 0.0F : 0.21F * scale * 16.0F);

            for (int i = 0; i < list.size(); i++) {
               Entity e1 = anchor.field_70170_p.func_73045_a(list.get(i));
               if (e1 instanceof EntityTentacle && e1.func_70068_e(anchor) < 65536.0) {
                  EntityTentacle entity = (EntityTentacle)e1;
                  if (prop.getSegment() != null) {
                     HolderAccess.prime(prop.getSegment(), entity);
                  }

                  if (prop.getHead() != null) {
                     HolderAccess.prime(prop.getHead(), entity);
                  }

                  RenderPropTentacles.Tentacle tentacle;
                  if (entity.getIndex() < PropAccess.getTentacles(prop).size() && (tentacle = PropAccess.getTentacles(prop).get(entity.getIndex())) != null) {
                     Point3f p = tentacle.getOffset(isFirstPerson);
                     Vec3 src;
                     if (isFirstPerson) {
                        src = Vec3.func_72443_a(p.x * scale, p.y * scale - 0.2F, p.z * scale - 0.2F);
                     } else {
                        BodyPart part = HolderAccess.getPart(prop.anchor);
                        if (part == null && tentacle.getAnchor() == null) {
                           src = Vec3.func_72443_a(p.x * scale, p.y * scale, p.z * scale);
                        } else {
                           part = tentacle.getAnchor() == null ? part : tentacle.getAnchor();
                           p = new Point3f(-p.x, p.y, p.z);
                           m.push();
                           if (biped != null && part != null) {
                              m = Mocap.capture(part.getPart(biped), m, scale);
                           }

                           p.scale(scale);
                           m.transform(p);
                           m.pop();
                           src = Vec3.func_72443_a(p.x, p.y, p.z);
                        }

                        if (anchor.func_70093_af() && !FiskHeroes.proxy.isClientPlayer(anchor)) {
                           src.field_72448_b -= 2.0F * scale;
                        }
                     }

                     src.func_72442_b(-((float)Math.toRadians(yaw)));
                     src = src.func_72441_c(x, y, z);
                     Vec3 dst = Vectors.getPosition(entity, partialTicks);
                     float anchorTimer = 0.0F;
                     if (entity.hookedEntity != null) {
                        Vec3 var39 = Vec3.func_72443_a(
                           0.0, 0.0, -(Math.min(entity.hookedEntity.field_70130_N, entity.hookedEntity.field_70131_O) + entity.field_70130_N) / 2.0F
                        );
                        var39.func_72440_a(-((float)Math.toRadians(anchor.field_70125_A)));
                        var39.func_72442_b(-((float)Math.toRadians(anchor.field_70177_z)));
                        dst = Vectors.add(var39, Vectors.getPosition(entity.hookedEntity, partialTicks));
                        dst.field_72448_b = dst.field_72448_b + entity.hookedEntity.field_70131_O / 2.0F;
                        if (entity.hookedEntity instanceof EntityPlayer) {
                           dst.field_72448_b = dst.field_72448_b
                              + (Vectors.getOffset((EntityPlayer)entity.hookedEntity) - Vars.SCALE.get(entity.hookedEntity) * 1.62F);
                        }
                     } else if ((anchorTimer = SHRenderHelper.interpolate(entity.anchorTimer, entity.prevAnchorTimer)) > 0.0F) {
                        dst = Vectors.add(dst, Vectors.multiply(entity.anchorDir, -3.0F * scale));
                     }

                     double dist = src.func_72438_d(dst);
                     Vec3 mid = Vec3.func_72443_a(
                        tentacle.getDirection().field_72450_a * scale,
                        tentacle.getDirection().field_72448_b * scale,
                        tentacle.getDirection().field_72449_c * scale
                     );
                     mid = Vectors.multiply(mid, Math.max(Math.log(dist * 2.5), 1.5));
                     mid.func_72442_b(-((float)Math.toRadians(yaw)));
                     mid = Vectors.add(src, mid);
                     if (timer < 1.0F) {
                        dst = Vectors.bez(src, mid, dst, timer);
                        mid = Vectors.interpolate(mid, src, Math.min(timer * 1.25F, 1.0F));
                     }

                     if (prop.getSegment() != null) {
                        renderTentacle(fx -> renderModel(renderer, anchor, prop.getSegment(), fx), src, mid, dst, prop.segmentLength, prop.segments);
                     }

                     if (prop.getHead() != null) {
                        Vec3 v0 = mid;
                        Vec3 v1 = dst;
                        GL11.glPushMatrix();
                        GL11.glTranslated(v1.field_72450_a, v1.field_72448_b, v1.field_72449_c);
                        if (entity.hookedEntity != null) {
                           v0 = Vectors.getPosition(anchor, partialTicks);
                        } else if (anchorTimer > 0.0F) {
                           float f = anchorTimer * timer;
                           v0 = Vectors.multiply(v0, 1.0F - f);
                           v1 = Vectors.interpolate(entity.anchorDir, v1, f);
                        }

                        SHRenderHelper.faceVec(v0, v1);
                        GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                        renderModel(renderer, anchor, prop.getHead(), 0.0625F);
                        GL11.glPopMatrix();
                     }
                  }
               }
            }

            GL11.glPopMatrix();
         }
      }
   }

   public static void renderModel(HeroRenderer renderer, Entity entity, ModelHolder model, float f) {
      TblModelBase modelBase = HolderAccess.getModel(model);
      if (modelBase != null) {
         renderer.bindTexture(entity, model.texture, 0);
         HolderAccess.apply(model);
         modelBase.render(f);
         if (model.texture.hasTexture(1)) {
            SHRenderHelper.setupRenderHero(true);
            renderer.bindTexture(entity, model.texture, 1);
            HolderAccess.apply(model);
            modelBase.render(f);
            SHRenderHelper.finishRenderHero(true);
         }
      }
   }

   public static void renderTentacle(Consumer<Float> render, Vec3 src, Vec3 mid, Vec3 dst, float segLength, int segments) {
      segLength /= 16.0F;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (RenderManager.field_85095_o) {
         Tessellator tessellator = Tessellator.field_78398_a;
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         tessellator.func_78371_b(3);
         tessellator.func_78377_a(src.field_72450_a, src.field_72448_b, src.field_72449_c);
         tessellator.func_78377_a(mid.field_72450_a, mid.field_72448_b, mid.field_72449_c);
         tessellator.func_78377_a(dst.field_72450_a, dst.field_72448_b, dst.field_72449_c);
         tessellator.func_78381_a();
         GL11.glEnable(3553);
         GL11.glEnable(2896);
      }

      Vec3[] vecs = new Vec3[segments + 1];
      vecs[0] = src;

      for (int i = 1; i <= segments; i++) {
         float f = (float)i / segments;
         vecs[i] = Vectors.bez(src, mid, dst, f);
      }

      for (int i = 1; i < vecs.length; i++) {
         Vec3 v0 = vecs[i - 1];
         Vec3 v1 = vecs[i];
         GL11.glPushMatrix();
         GL11.glTranslated(v0.field_72450_a, v0.field_72448_b, v0.field_72449_c);
         SHRenderHelper.faceVec(v0, v1);
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         float segDist = (float)v0.func_72438_d(v1);
         float f = 0.0F;
         render.accept(0.0625F);

         while ((f += segLength) <= segDist) {
            GL11.glTranslatef(0.0F, -Math.min(segLength, segDist - f), 0.0F);
            render.accept(0.0625F);
         }

         GL11.glPopMatrix();
      }
   }

   @Override
   public void onUpdate(Effect.Entry e, EntityLivingBase anchor) {
      if (Vars.TENTACLE_EXTEND_TIMER.interpolate(anchor) == 0.0F || !Modifier.TENTACLES.test(anchor)) {
         e.markForDeletion();
      }
   }
}
