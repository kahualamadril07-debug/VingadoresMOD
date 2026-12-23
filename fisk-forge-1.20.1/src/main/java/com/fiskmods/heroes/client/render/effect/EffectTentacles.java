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
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public enum EffectTentacles implements Effect {
   INSTANCE;

   EffectTentacles() {
   }

   @Override
   public void doRender(Effect.Entry e, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      List<Integer> list = Vars.TENTACLES.get(anchor);
      if (list != null) {
         HeroRenderer renderer = HeroRenderer.get(HeroTracker.iter(anchor), anchor);
         RenderPropTentacles prop = renderer.getProp(RenderPropTentacles.class, anchor);
         if (prop != null && (prop.getSegment() != null || prop.getHead() != null)) {
            float yaw = SHRenderHelper.interpolate(anchor.renderYawOffset, anchor.prevRenderYawOffset);
            float scale = (isFirstPerson ? 1.0F : Vars.SCALE.interpolate(anchor)) / 16.0F;
            HumanoidModel biped = isFirstPerson ? null : ModelHelper.getModel(anchor);
            Matrix m = new Matrix();
            m.scale(-1.0, 1.0, 1.0);
            if (isFirstPerson) {
               yaw = SHRenderHelper.interpolate(anchor.rotationYaw, anchor.prevRotationYaw);
            }

            if (anchor.ticksExisted == 0) {
               anchor.lastTickPosX = anchor.posX;
               anchor.lastTickPosY = anchor.posY;
               anchor.lastTickPosZ = anchor.posZ;
            }

            double x = anchor.lastTickPosX + (anchor.posX - anchor.lastTickPosX) * partialTicks;
            double y = anchor.lastTickPosY + (anchor.posY - anchor.lastTickPosY) * partialTicks;
            double z = anchor.lastTickPosZ + (anchor.posZ - anchor.lastTickPosZ) * partialTicks;
            float timer = FiskMath.curve(Vars.TENTACLE_EXTEND_TIMER.interpolate(anchor, partialTicks));
            GL11.glPushMatrix();
            GL11.glTranslated(-x, -y, -z);
            y += Vectors.getOffset(anchor) - (isFirstPerson ? 0.0F : 0.21F * scale * 16.0F);

            for (int i = 0; i < list.size(); i++) {
               Entity e1 = anchor.worldObj.getEntityByID(list.get(i));
               if (e1 instanceof EntityTentacle && e1.getDistanceSqToEntity(anchor) < 65536.0) {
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
                        src = Vec3.createVectorHelper(p.x * scale, p.y * scale - 0.2F, p.z * scale - 0.2F);
                     } else {
                        BodyPart part = HolderAccess.getPart(prop.anchor);
                        if (part == null && tentacle.getAnchor() == null) {
                           src = Vec3.createVectorHelper(p.x * scale, p.y * scale, p.z * scale);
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
                           src = Vec3.createVectorHelper(p.x, p.y, p.z);
                        }

                        if (anchor.isSneaking() && !FiskHeroes.proxy.isClientPlayer(anchor)) {
                           src.yCoord -= 2.0F * scale;
                        }
                     }

                     src.rotateAroundY(-((float)Math.toRadians(yaw)));
                     src = src.addVector(x, y, z);
                     Vec3 dst = Vectors.getPosition(entity, partialTicks);
                     float anchorTimer = 0.0F;
                     if (entity.hookedEntity != null) {
                        Vec3 var39 = Vec3.createVectorHelper(
                           0.0, 0.0, -(Math.min(entity.hookedEntity.width, entity.hookedEntity.height) + entity.width) / 2.0F
                        );
                        var39.rotateAroundX(-((float)Math.toRadians(anchor.rotationPitch)));
                        var39.rotateAroundY(-((float)Math.toRadians(anchor.rotationYaw)));
                        dst = Vectors.add(var39, Vectors.getPosition(entity.hookedEntity, partialTicks));
                        dst.yCoord = dst.yCoord + entity.hookedEntity.height / 2.0F;
                        if (entity.hookedEntity instanceof Player) {
                           dst.yCoord = dst.yCoord
                              + (Vectors.getOffset((Player)entity.hookedEntity) - Vars.SCALE.get(entity.hookedEntity) * 1.62F);
                        }
                     } else if ((anchorTimer = SHRenderHelper.interpolate(entity.anchorTimer, entity.prevAnchorTimer)) > 0.0F) {
                        dst = Vectors.add(dst, Vectors.multiply(entity.anchorDir, -3.0F * scale));
                     }

                     double dist = src.distanceTo(dst);
                     Vec3 mid = Vec3.createVectorHelper(
                        tentacle.getDirection().xCoord * scale,
                        tentacle.getDirection().yCoord * scale,
                        tentacle.getDirection().zCoord * scale
                     );
                     mid = Vectors.multiply(mid, Math.max(Math.log(dist * 2.5), 1.5));
                     mid.rotateAroundY(-((float)Math.toRadians(yaw)));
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
                        GL11.glTranslated(v1.xCoord, v1.yCoord, v1.zCoord);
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
      if (RenderManager.debugBoundingBox) {
         Tessellator tessellator = Tessellator.instance;
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         tessellator.startDrawing(3);
         tessellator.addVertex(src.xCoord, src.yCoord, src.zCoord);
         tessellator.addVertex(mid.xCoord, mid.yCoord, mid.zCoord);
         tessellator.addVertex(dst.xCoord, dst.yCoord, dst.zCoord);
         tessellator.draw();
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
         GL11.glTranslated(v0.xCoord, v0.yCoord, v0.zCoord);
         SHRenderHelper.faceVec(v0, v1);
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         float segDist = (float)v0.distanceTo(v1);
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
   public void onUpdate(Effect.Entry e, LivingEntity anchor) {
      if (Vars.TENTACLE_EXTEND_TIMER.interpolate(anchor) == 0.0F || !Modifier.TENTACLES.test(anchor)) {
         e.markForDeletion();
      }
   }
}
