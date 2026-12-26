// Port fiel do original 1.7.10 (Fases 6g/6m) - emissores de particulas por ancora do modelo.
// NOTA (1.21.1): Vec3 imutavel (offsets/setup por reconstrucao; setup devolve
// a posicao ajustada); ModelBiped vira ModelBipedMultiLayer; func_70093_af
// (sneaking) vira isCrouching; Particle.setSize(w,h) no lugar do
// EntityFX.func_70541_f; Mocap/Matrix do port (F6a).
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ParticleHolder;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.particles.ParticleEmitter;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class RenderPropParticles extends HeroRenderProp {
   private ParticleHolder particleHolder;

   public RenderPropParticles() {
   }

   @Accessor.ParamNames("particles")
   @Accessor.ParamDescs("The particle emitter resource object")
   @Accessor.Desc("Sets the particle emitter to use.")
   public HeroRenderProp setParticles(ParticleHolder obj) {
      this.particleHolder = obj;
      return this;
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.START && this.particleHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.isActive(entity)) {
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && Minecraft.getInstance().options.getCameraType().isFirstPerson();
         float scale = Vars.SCALE.get(entity);
         if (!isClientPlayer || !isFirstPerson || scale >= 1.0F) {
            Vec3 pos = Vectors.getPosition(entity, 1.0F);
            JSEntity e = JSEntityLiving.wrap(entity);
            ModelBipedMultiLayer biped = null;
            Matrix m = null;
            if (!isFirstPerson) {
               biped = ModelHelper.getModel(entity);
               pos = setup(entity, m = new Matrix(), pos, scale);
            }

            try {
               this.doParticles(entity, e, pos, biped, m, scale, isClientPlayer, isFirstPerson);
            } catch (Exception e1) {
               e1.printStackTrace();
            }
         }
      }
   }

   public static void tick(LivingEntity entity, HeroIteration iter) {
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && Minecraft.getInstance().options.getCameraType().isFirstPerson();
         float scale = Vars.SCALE.get(entity);
         if (!isClientPlayer || !isFirstPerson || scale >= 1.0F) {
            List<RenderPropParticles> list = renderer.getProps(RenderPropParticles.class, entity);
            if (!list.isEmpty()) {
               Vec3 pos = Vectors.getPosition(entity, 1.0F);
               JSEntity e = JSEntityLiving.wrap(entity);
               ModelBipedMultiLayer biped = null;
               Matrix m = null;
               if (!isFirstPerson) {
                  biped = ModelHelper.getModel(entity);
                  pos = setup(entity, m = new Matrix(), pos, scale);
               }

               for (RenderPropParticles effect : list) {
                  try {
                     effect.doParticles(entity, e, pos, biped, m, scale, isClientPlayer, isFirstPerson);
                  } catch (Exception e1) {
                     e1.printStackTrace();
                  }
               }
            }
         }
      }
   }

   public static Vec3 setup(LivingEntity entity, Matrix m, Vec3 pos, float scale) {
      m.scale(-1.0, 1.0, -1.0);
      pos = new Vec3(pos.x, pos.y + (Vectors.getOffset(entity) - 0.21F * entity.getBbHeight() / 1.8F), pos.z);
      Vec3 motion = SHClientUtils.getCurrMotion(entity);
      ModelHelper.rotateGliding(entity, motion, m, 1.0F);
      int id = Vars.WEB_ROPE_ID.get(entity);
      Entity rope;
      float timer;
      if (id > -1 && (timer = SHClientUtils.getWebSwingTimer(entity)) > 0.0F && (rope = entity.level().getEntity(id)) instanceof EntityWebRope) {
         double dx = rope.getX() - pos.x;
         double dy = rope.getY() + rope.getBbHeight() / 2.0F - pos.y;
         double dz = rope.getZ() - pos.z;
         ModelHelper.rotateWebSwing(entity, motion, m, dx, dy, dz, timer, 1.0F);
      }

      ModelHelper.applyRotations(entity, motion, m, 1.0F);
      m.translate(0.0, 1.62F * scale - 0.21F * entity.getBbHeight() / 1.8F, 0.0);
      m.scale(-1.0, -1.0, 1.0);
      return pos;
   }

   private void doParticles(
      LivingEntity entity, JSEntity e, Vec3 pos, ModelBipedMultiLayer biped, Matrix m, float scale, boolean isClientPlayer, boolean isFirstPerson
   ) throws Exception {
      if (this.particleHolder != null) {
         for (ParticleEmitter emitter : HolderAccess.<com.fiskmods.heroes.client.pack.json.particles.JsonParticles>get(this.particleHolder).emitters) {
            if (emitter.condition.get(e, isFirstPerson)) {
               int amount = emitter.amount.get(isFirstPerson);
               int mirror = emitter.mirror.get(e, isFirstPerson) ? 2 : 1;
               float[] off = emitter.offset.get(isFirstPerson);
               float[] mot = emitter.motion.get(isFirstPerson);
               float[] randOff = emitter.randOffset.get(isFirstPerson);
               float[] randMot = emitter.randMotion.get(isFirstPerson);
               float yaw = entity.yBodyRot;
               BodyPart anchor = emitter.anchor;
               Vec3 offsets = Vectors.multiply(Vectors.create(off), anchor != null ? scale / 16.0F : scale);
               Vec3 motion = new Vec3(mot[0], mot[1], mot[2]);
               if (isFirstPerson) {
                  offsets = new Vec3(offsets.x, offsets.y * -1.0, offsets.z * -1.0);
                  if (emitter.lockFPYaw.get(e, isFirstPerson)) {
                     yaw = entity.getYRot();
                  }
               }

               for (int side = 0; side < mirror; side++) {
                  float scalem = 1.0F;
                  if (!emitter.isRGB) {
                     motion = new Vec3(motion.x * -1.0, motion.y, motion.z);
                     scalem = scale;
                  }

                  offsets = new Vec3(offsets.x * -1.0, offsets.y, offsets.z);
                  Vec3 p = Vectors.add(pos, isFirstPerson ? orient(offsets, yaw) : orient(entity, biped, anchor, offsets, m, yaw, scale, isClientPlayer));
                  Vec3 m1 = emitter.isRGB ? motion : orient(motion, yaw);

                  for (int i = 0; i < amount; i++) {
                     scale(
                        emitter.constructor.instantiate(
                           (ClientLevel)entity.level(),
                           p.x + (Math.random() * 2.0 - 1.0) * randOff[0] * scale,
                           p.y + (Math.random() * 2.0 - 1.0) * randOff[1] * scale,
                           p.z + (Math.random() * 2.0 - 1.0) * randOff[2] * scale,
                           (m1.x + (Math.random() * 2.0 - 1.0) * randMot[0]) * scalem,
                           (m1.y + (Math.random() * 2.0 - 1.0) * randMot[1]) * scalem,
                           (m1.z + (Math.random() * 2.0 - 1.0) * randMot[2]) * scalem
                        ),
                        scale
                     );
                  }

                  if (anchor != null) {
                     anchor = anchor.opposite();
                  }
               }
            }
         }
      }
   }

   public static Vec3 orient(Vec3 v, double yaw) {
      v = Vectors.copy(v);
      return v.yRot(-((float)Math.toRadians(yaw)));
   }

   public static Vec3 orient(LivingEntity entity, ModelBipedMultiLayer biped, BodyPart anchor, Vec3 v, Matrix m, float yaw, float scale, boolean isClientPlayer) {
      Vector3f p = new Vector3f((float)v.x, (float)v.y, (float)v.z);
      m.push();
      if (biped != null && anchor != null) {
         m = Mocap.capture(anchor.getPart(biped), m, scale / 16.0F);
      }

      m.transform(p);
      m.pop();
      Vec3 out = new Vec3(p.x, p.y, p.z).yRot(-((float)Math.toRadians(yaw)));
      out = new Vec3(out.x, out.y - 1.41F * entity.getBbHeight() / 1.8F, out.z);
      if (!isClientPlayer && entity.isCrouching()) {
         out = new Vec3(out.x, out.y - 2.0F * scale / 16.0F, out.z);
      }

      return out;
   }

   public static Vec3 orient(
      LivingEntity entity, ModelBipedMultiLayer biped, AnchorHolder anchor, Vec3 v, Matrix m, boolean mirrored, float yaw, float scale, boolean isClientPlayer
   ) {
      Vector3f p = new Vector3f((float)v.x, (float)v.y, (float)v.z);
      m.push();
      if (biped != null && anchor != null && !anchor.shouldIgnoreAnchor()) {
         m = Mocap.capture(HolderAccess.getPart(anchor).getPart(biped), m, scale / 16.0F);
         HolderAccess.postRender(anchor, mirrored, scale, m);
      }

      m.transform(p);
      m.pop();
      Vec3 out = new Vec3(p.x, p.y, p.z).yRot(-((float)Math.toRadians(yaw)));
      out = new Vec3(out.x, out.y - 1.41F * entity.getBbHeight() / 1.8F, out.z);
      if (!isClientPlayer && entity.isCrouching()) {
         out = new Vec3(out.x, out.y - 2.0F * scale / 16.0F, out.z);
      }

      return out;
   }

   public static void scale(Particle entity, float scale) {
      if (entity != null) {
         // fiel: func_70541_f do original; no 1.21.1 Particle.setSize(w,h) e
         // protected — EntitySHFX.setScale (quadSize) e o equivalente publico
         if (entity instanceof com.fiskmods.heroes.client.particle.EntitySHFX fx) {
            fx.setScale(scale);
         }
      }
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropParticles> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropParticles();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("particleType") && next == JsonToken.STRING) {
            this.prop.particleHolder = new ParticleHolder(in.nextString());
         } else {
            in.skipValue();
         }
      }

      @Override
      public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         if (this.prop.particleHolder != null) {
            HolderAccess.load(this.prop.particleHolder, manager);
         }
      }
   }
}
