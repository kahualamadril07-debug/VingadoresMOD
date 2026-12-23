package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ParticleHolder;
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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.io.IOException;
import java.util.List;
import javax.vecmath.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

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
   void onClientTick(EntityLivingBase entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.START && this.particleHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.isActive(entity)) {
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && Minecraft.func_71410_x().field_71474_y.field_74320_O == 0;
         float scale = Vars.SCALE.get(entity);
         if (!isClientPlayer || !isFirstPerson || scale >= 1.0F) {
            Vec3 pos = Vectors.getPosition(entity, 1.0F);
            JSEntity e = JSEntityLiving.wrap(entity);
            ModelBiped biped = null;
            Matrix m = null;
            if (!isFirstPerson) {
               biped = ModelHelper.getModel(entity);
               setup(entity, m = new Matrix(), pos, scale);
            }

            try {
               this.doParticles(entity, e, pos, biped, m, scale, isClientPlayer, isFirstPerson);
            } catch (Exception e1) {
               e1.printStackTrace();
            }
         }
      }
   }

   public static void tick(EntityLivingBase entity, HeroIteration iter) {
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && Minecraft.func_71410_x().field_71474_y.field_74320_O == 0;
         float scale = Vars.SCALE.get(entity);
         if (!isClientPlayer || !isFirstPerson || scale >= 1.0F) {
            List<RenderPropParticles> list = renderer.getProps(RenderPropParticles.class, entity);
            if (!list.isEmpty()) {
               Vec3 pos = Vectors.getPosition(entity, 1.0F);
               JSEntity e = JSEntityLiving.wrap(entity);
               ModelBiped biped = null;
               Matrix m = null;
               if (!isFirstPerson) {
                  biped = ModelHelper.getModel(entity);
                  setup(entity, m = new Matrix(), pos, scale);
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

   public static void setup(EntityLivingBase entity, Matrix m, Vec3 pos, float scale) {
      m.scale(-1.0, 1.0, -1.0);
      pos.field_72448_b = pos.field_72448_b + (Vectors.getOffset(entity) - 0.21F * entity.field_70131_O / 1.8F);
      Vec3 motion = SHClientUtils.getCurrMotion(entity);
      ModelHelper.rotateGliding(entity, motion, m, 1.0F);
      int id = Vars.WEB_ROPE_ID.get(entity);
      Entity rope;
      float timer;
      if (id > -1 && (timer = SHClientUtils.getWebSwingTimer(entity)) > 0.0F && (rope = entity.field_70170_p.func_73045_a(id)) instanceof EntityWebRope) {
         double dx = rope.field_70165_t - pos.field_72450_a;
         double dy = rope.field_70163_u + rope.field_70131_O / 2.0F - pos.field_72448_b;
         double dz = rope.field_70161_v - pos.field_72449_c;
         ModelHelper.rotateWebSwing(entity, motion, m, dx, dy, dz, timer, 1.0F);
      }

      ModelHelper.applyRotations(entity, motion, m, 1.0F);
      m.translate(0.0, 1.62F * scale - 0.21F * entity.field_70131_O / 1.8F, 0.0);
      m.scale(-1.0, -1.0, 1.0);
   }

   private void doParticles(
      EntityLivingBase entity, JSEntity e, Vec3 pos, ModelBiped biped, Matrix m, float scale, boolean isClientPlayer, boolean isFirstPerson
   ) throws Exception {
      if (this.particleHolder != null) {
         for (ParticleEmitter emitter : HolderAccess.get(this.particleHolder).emitters) {
            if (emitter.condition.get(e, isFirstPerson)) {
               int amount = emitter.amount.get(isFirstPerson);
               int mirror = emitter.mirror.get(e, isFirstPerson) ? 2 : 1;
               float[] off = emitter.offset.get(isFirstPerson);
               float[] mot = emitter.motion.get(isFirstPerson);
               float[] randOff = emitter.randOffset.get(isFirstPerson);
               float[] randMot = emitter.randMotion.get(isFirstPerson);
               float yaw = entity.field_70761_aq;
               BodyPart anchor = emitter.anchor;
               Vec3 offsets = Vectors.multiply(Vectors.create(off), anchor != null ? scale / 16.0F : scale);
               Vec3 motion = Vec3.func_72443_a(mot[0], mot[1], mot[2]);
               if (isFirstPerson) {
                  offsets.field_72448_b *= -1.0;
                  offsets.field_72449_c *= -1.0;
                  if (emitter.lockFPYaw.get(e, isFirstPerson)) {
                     yaw = entity.field_70177_z;
                  }
               }

               for (int side = 0; side < mirror; side++) {
                  float scalem = 1.0F;
                  if (!emitter.isRGB) {
                     motion.field_72450_a *= -1.0;
                     scalem = scale;
                  }

                  offsets.field_72450_a *= -1.0;
                  Vec3 p = Vectors.add(pos, isFirstPerson ? orient(offsets, yaw) : orient(entity, biped, anchor, offsets, m, yaw, scale, isClientPlayer));
                  Vec3 m1 = emitter.isRGB ? motion : orient(motion, yaw);

                  for (int i = 0; i < amount; i++) {
                     scale(
                        emitter.constructor
                           .instantiate(
                              entity.field_70170_p,
                              p.field_72450_a + (Math.random() * 2.0 - 1.0) * randOff[0] * scale,
                              p.field_72448_b + (Math.random() * 2.0 - 1.0) * randOff[1] * scale,
                              p.field_72449_c + (Math.random() * 2.0 - 1.0) * randOff[2] * scale,
                              (m1.field_72450_a + (Math.random() * 2.0 - 1.0) * randMot[0]) * scalem,
                              (m1.field_72448_b + (Math.random() * 2.0 - 1.0) * randMot[1]) * scalem,
                              (m1.field_72449_c + (Math.random() * 2.0 - 1.0) * randMot[2]) * scalem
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
      v.func_72442_b(-((float)Math.toRadians(yaw)));
      return v;
   }

   public static Vec3 orient(EntityLivingBase entity, ModelBiped biped, BodyPart anchor, Vec3 v, Matrix m, float yaw, float scale, boolean isClientPlayer) {
      Point3f p = new Point3f((float)v.field_72450_a, (float)v.field_72448_b, (float)v.field_72449_c);
      m.push();
      if (biped != null && anchor != null) {
         m = Mocap.capture(anchor.getPart(biped), m, scale / 16.0F);
      }

      m.transform(p);
      m.pop();
      v = Vec3.func_72443_a(p.x, p.y, p.z);
      v.func_72442_b(-((float)Math.toRadians(yaw)));
      v.field_72448_b = v.field_72448_b - 1.41F * entity.field_70131_O / 1.8F;
      if (!isClientPlayer && entity.func_70093_af()) {
         v.field_72448_b -= 2.0F * scale / 16.0F;
      }

      return v;
   }

   public static Vec3 orient(
      EntityLivingBase entity, ModelBiped biped, AnchorHolder anchor, Vec3 v, Matrix m, boolean mirrored, float yaw, float scale, boolean isClientPlayer
   ) {
      Point3f p = new Point3f((float)v.field_72450_a, (float)v.field_72448_b, (float)v.field_72449_c);
      m.push();
      if (biped != null && anchor != null && !anchor.shouldIgnoreAnchor()) {
         m = Mocap.capture(HolderAccess.getPart(anchor).getPart(biped), m, scale / 16.0F);
         HolderAccess.postRender(anchor, mirrored, scale, m);
      }

      m.transform(p);
      m.pop();
      v = Vec3.func_72443_a(p.x, p.y, p.z);
      v.func_72442_b(-((float)Math.toRadians(yaw)));
      v.field_72448_b = v.field_72448_b - 1.41F * entity.field_70131_O / 1.8F;
      if (!isClientPlayer && entity.func_70093_af()) {
         v.field_72448_b -= 2.0F * scale / 16.0F;
      }

      return v;
   }

   public static void scale(EntityFX entity, float scale) {
      if (entity != null) {
         entity.func_70541_f(scale);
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
      public void load(JsonHeroRenderer json, IResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         if (this.prop.particleHolder != null) {
            HolderAccess.load(this.prop.particleHolder, manager);
         }
      }
   }
}
