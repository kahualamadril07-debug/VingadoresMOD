package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.fiskmods.heroes.client.compat.util.vector.Point2f;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectBeam extends HeroEffectJson {
   protected List<HeroEffectBeam.ComponentBeam> componentBeams;
   protected JsonBeam type;
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected Vec3 color = SHRenderHelper.WHITE;
   protected boolean mirror;
   protected BodyPart anchor = BodyPart.RIGHT_ARM;
   protected FloatData length = FloatData.NULL;

   public HeroEffectBeam() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.componentBeams != null && pass == 1;
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, false);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM || this.mirror && this.anchor == BodyPart.LEFT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, true);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand) {
      if (this.conditionals.evaluate(entity)) {
         float range = this.length.get(entity, 0.0F) * scale;
         if (range > 0.0F) {
            boolean flag = GL11.glGetBoolean(2884);
            GL11.glEnable(2884);
            this.pushTexture();
            float partialTicks = FiskHeroes.proxy.getRenderTick();
            float time = entity.tickCount + partialTicks;
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
            boolean isFirstPerson = isClientPlayer && this.mc.gameSettings.thirdPersonView == 0;
            if (!hand && this.mirror && this.anchor == this.anchor.opposite()) {
               ModelRenderer r = this.anchor.getPart(model);
               model.renderPart(r, scale, 0.0F, () -> {
                  GL11.glPushMatrix();
                  r.postRender(scale);
                  GL11.glPushMatrix();
                  GL11.glTranslatef(-this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                  GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                  this.renderBeam(entity, range, time, scale, isClientPlayer, isFirstPerson, partialTicks);
                  GL11.glPopMatrix();
                  GL11.glPushMatrix();
                  GL11.glTranslatef(this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                  GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                  GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(-this.rotation[1], 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                  this.renderBeam(entity, range, time, scale, isClientPlayer, isFirstPerson, partialTicks);
                  GL11.glPopMatrix();
                  GL11.glPopMatrix();
               });
            } else {
               if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
                  ModelRenderer r = this.anchor.getPart(model);
                  model.renderPart(r, scale, 0.0F, () -> {
                     GL11.glPushMatrix();
                     r.postRender(scale);
                     GL11.glTranslatef(-this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                     GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                     this.renderBeam(entity, range, time, scale, isClientPlayer, isFirstPerson, partialTicks);
                     GL11.glPopMatrix();
                  });
               }

               if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
                  ModelRenderer r = this.anchor.opposite().getPart(model);
                  model.renderPart(r, scale, 0.0F, () -> {
                     GL11.glPushMatrix();
                     r.postRender(scale);
                     GL11.glTranslatef(this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                     GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                     this.renderBeam(entity, range, time, scale, isClientPlayer, isFirstPerson, partialTicks);
                     GL11.glPopMatrix();
                  });
               }
            }

            if (!flag) {
               GL11.glDisable(2884);
            }

            this.popTexture();
         }
      }
   }

   public void renderBeam(Entity entity, float length, float time, float scale, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      for (BeamAspect aspect : this.type.aspects) {
         aspect.renderer.preRender(true);

         for (HeroEffectBeam.ComponentBeam c : this.componentBeams) {
            Point3f p = c.getOffset(isFirstPerson);
            Vec3 src = Vec3.create(p.x * scale, p.y * scale, p.z * scale);
            Vec3 dst = src.addVector(c.direction[0] * length, c.direction[1] * length, c.direction[2] * length);
            aspect.renderer
               .render(
                  entity,
                  c.size,
                  aspect.scale,
                  null,
                  src,
                  dst,
                  this.color,
                  aspect.opacityStart,
                  aspect.opacityEnd,
                  1.0F,
                  1.0F,
                  time,
                  scale,
                  isClientPlayer,
                  isFirstPerson,
                  partialTicks
               );
         }

         aspect.renderer.postRender(true);
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("color")) {
         this.color = SHRenderHelper.getColorFromHex(JsonHelper.readInt(in, -1));
      } else if (name.equals("componentBeams") && next == JsonToken.BEGIN_ARRAY) {
         this.componentBeams = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            HeroEffectBeam.ComponentBeam c = HeroEffectBeam.ComponentBeam.read(in);
            if (c != null) {
               this.componentBeams.add(c);
            }
         }

         in.endArray();
      } else if (name.equals("renderer") && next == JsonToken.STRING) {
         this.type = JsonBeam.READER.read(this.mc.getResourceManager(), new ResourceLocation(in.nextString()));
      } else if (name.equals("length")) {
         this.length = FloatData.read(in);
      } else if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
         this.mirror = in.nextBoolean();
      } else if (next == JsonToken.BEGIN_ARRAY) {
         if (name.equals("offset")) {
            this.offset = JsonHelper.readArray3f(in);
         } else if (name.equals("rotation")) {
            this.rotation = JsonHelper.readArray3f(in);
         } else {
            in.skipValue();
         }
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.RIGHT_ARM);
      } else {
         in.skipValue();
      }
   }

   private static class ComponentBeam {
      private Point3f offset = new Point3f();
      private Point3f firstPerson;
      private Point2f size = new Point2f(1.0F, 1.0F);
      private float[] direction = new float[3];

      private ComponentBeam() {
      }

      public HeroEffectBeam.ComponentBeam loadOffset(boolean fp, float... afloat) {
         if (fp && this.firstPerson == null) {
            this.firstPerson = new Point3f();
         }

         this.getOffset(fp).set(afloat);
         return this;
      }

      public Point3f getOffset(boolean fp) {
         return fp && this.firstPerson != null ? this.firstPerson : this.offset;
      }

      public static HeroEffectBeam.ComponentBeam read(JsonReader in) throws IOException {
         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            in.skipValue();
            return null;
         }

         HeroEffectBeam.ComponentBeam c = new HeroEffectBeam.ComponentBeam();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("beam") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (in.peek() == JsonToken.BEGIN_ARRAY) {
                           if (name.equals("offset") || name.equals("firstPerson")) {
                              c.loadOffset(name.equals("firstPerson"), JsonHelper.readArray3f(in));
                              continue;
                           }

                           if (name.equals("size")) {
                              c.size.set(JsonHelper.readArray(in, new float[2], f -> f));
                              continue;
                           }
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("direction") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  c.direction = JsonHelper.readArray3f(in);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return c;
      }
   }
}
