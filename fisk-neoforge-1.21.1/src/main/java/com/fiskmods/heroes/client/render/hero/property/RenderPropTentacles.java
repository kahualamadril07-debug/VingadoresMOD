// Port fiel do original 1.7.10 (Fase 6g) - tentaculos segmentados (dados + leitura JSON).
// NOTA (1.21.1): Point3f vira o shim util.VecMath.Point3f; Vec3 vira o Vec3 do 1.21.1.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ModelAnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.ModelHolder;
import com.fiskmods.heroes.client.pack.json.FloatDataArray;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonToString;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.VecMath.Point3f;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;

public class RenderPropTentacles extends HeroRenderProp {
   List<RenderPropTentacles.Tentacle> tentacles = new ArrayList<>();
   private String tentaclesRaw;
   private ModelHolder segment;
   private ModelHolder head;
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.BODY);
   final Point3f offset = new Point3f();
   @Accessor.Desc("The distance in pixels to put between each segment.")
   public float segmentLength = 2.0F;
   @Accessor.Desc("The amount of of corners or bends to put in each tentacle.")
   public int segments = 16;

   public RenderPropTentacles() {
   }

   @Accessor.ParamNames("obj")
   @Accessor.ParamDescs("Tentacle JSON object")
   @Accessor.Desc("Loads and binds the specified JSON representation of a tentacle object.\n\nCan only be invoked during the init() phase.")
   public HeroRenderProp setTentacles(Object obj) {
      this.assertInit("setTentacles");
      this.tentaclesRaw = JsonHelper.fromJSSafe(obj);
      return this;
   }

   @Accessor.ParamNames("model")
   @Accessor.ParamDescs("The model resource object")
   @Accessor.Desc("Sets the model resource object to use when rendering the segments of these tentacles.")
   public HeroRenderProp setSegmentModel(ModelHolder obj) {
      this.segment = obj;
      return this;
   }

   @Accessor.ParamNames("model")
   @Accessor.ParamDescs("The model resource object")
   @Accessor.Desc("Sets the model resource object to use when rendering the head of these tentacles.")
   public HeroRenderProp setHeadModel(ModelHolder obj) {
      this.head = obj;
      return this;
   }

   public HeroRenderProp setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   @Accessor.Desc("Gets the model resource object to use for rendering the segments of these tentacles.")
   public ModelHolder getSegment() {
      return this.segment;
   }

   @Accessor.Desc("Gets the model resource object to use for rendering the head of these tentacles.")
   public ModelHolder getHead() {
      return this.head;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      if (this.tentaclesRaw != null) {
         JsonReader in = new JsonReader(new StringReader(this.tentaclesRaw));
         Throwable var3 = null;

         try {
            if (in.peek() == JsonToken.BEGIN_ARRAY) {
               in.beginArray();

               while (in.hasNext()) {
                  RenderPropTentacles.Tentacle tentacle = RenderPropTentacles.Tentacle.read(in);
                  if (tentacle != null) {
                     this.tentacles.add(tentacle);
                  }
               }

               in.endArray();
            }
         } catch (Throwable var12) {
            var3 = var12;
            throw var12;
         } finally {
            if (in != null) {
               if (var3 != null) {
                  try {
                     in.close();
                  } catch (Throwable var11) {
                     var3.addSuppressed(var11);
                  }
               } else {
                  in.close();
               }
            }
         }
      }
   }

   private static ModelHolder readModel(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         String modelType = null;
         List<RenderPropTentacles.ModelAnimation> animations = null;
         MultiTexture texture = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("texture")) {
                  texture = MultiTexture.read(in);
                  continue;
               }

               if (name.equals("modelType") && in.peek() == JsonToken.STRING) {
                  modelType = in.nextString();
                  continue;
               }

               if (name.equals("animations") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  animations = new ArrayList<>();
                  in.beginArray();

                  while (in.hasNext()) {
                     RenderPropTentacles.ModelAnimation anim = RenderPropTentacles.ModelAnimation.read(in);
                     if (anim != null) {
                        animations.add(anim);
                     }
                  }

                  in.endArray();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (modelType != null) {
            ModelHolder modelHolder = new ModelHolder(modelType);
            if (texture != null) {
               modelHolder.texture.set(texture);
            }

            if (animations != null) {
               for (RenderPropTentacles.ModelAnimation manim : animations) {
                  ModelAnimationHolder anim = modelHolder.bindAnimation(manim.animation);
                  HolderAccess.setData(anim, (e, dl) -> {
                     float[] afloat = manim.data.get(e, 0.0F);

                     for (int i = 0; i < afloat.length; i++) {
                        dl.load(i, afloat[i]);
                     }
                  });
               }
            }

            return modelHolder;
         }
      }

      in.skipValue();
      return null;
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropTentacles> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropTentacles();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("tentacles") && next == JsonToken.BEGIN_ARRAY) {
            this.prop.tentaclesRaw = JsonToString.toString(in);
         } else if (name.equals("segmentLength") && next == JsonToken.NUMBER) {
            this.prop.segmentLength = (float)in.nextDouble();
         } else if (name.equals("segmentLinks") && next == JsonToken.NUMBER) {
            this.prop.segments = (int)in.nextDouble();
         } else if (name.equals("segment")) {
            this.prop.segment = RenderPropTentacles.readModel(in);
         } else if (name.equals("head")) {
            this.prop.head = RenderPropTentacles.readModel(in);
         } else if (name.equals("anchor") && next == JsonToken.STRING) {
            this.prop.anchor.set(in.nextString());
         } else {
            in.skipValue();
         }
      }

      @Override
      public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         if (this.prop.segment != null) {
            HolderAccess.load(this.prop.segment, manager);
         }

         if (this.prop.head != null) {
            HolderAccess.load(this.prop.head, manager);
         }
      }
   }

   private static class ModelAnimation {
      public final String animation;
      public final FloatDataArray data;

      public ModelAnimation(String animation, FloatDataArray data) {
         this.animation = animation;
         this.data = data;
      }

      public static RenderPropTentacles.ModelAnimation read(JsonReader in) throws IOException {
         if (in.peek() == JsonToken.BEGIN_OBJECT) {
            String animation = null;
            FloatDataArray data = null;
            in.beginObject();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.NAME) {
                  String name = in.nextName();
                  if (name.equals("animation") && in.peek() == JsonToken.STRING) {
                     animation = in.nextString();
                     continue;
                  }

                  if (name.equals("data")) {
                     data = FloatDataArray.read(in);
                     continue;
                  }
               }

               in.skipValue();
            }

            in.endObject();
            if (animation != null && data != null) {
               return new RenderPropTentacles.ModelAnimation(animation, data);
            }
         }

         in.skipValue();
         return null;
      }
   }

   public static class Tentacle {
      private Point3f offset;
      private Point3f firstPerson;
      private Vec3 direction;
      private BodyPart anchor;

      public Tentacle() {
         this.offset = new Point3f();
         this.direction = Vec3.ZERO;
      }

      public Tentacle(RenderPropTentacles.Tentacle tentacle) {
         this.offset = new Point3f(tentacle.offset);
         this.direction = Vectors.copy(tentacle.direction);
         this.anchor = tentacle.anchor;
         if (tentacle.firstPerson != null) {
            this.firstPerson = new Point3f(tentacle.firstPerson);
         }
      }

      public RenderPropTentacles.Tentacle setAnchor(BodyPart part) {
         this.anchor = part;
         return this;
      }

      public RenderPropTentacles.Tentacle loadOffset(boolean fp, float... afloat) {
         if (fp && this.firstPerson == null) {
            this.firstPerson = new Point3f();
         }

         this.getOffset(fp).set(afloat);
         return this;
      }

      public RenderPropTentacles.Tentacle loadDirection(float[] afloat) {
         this.direction = Vectors.create(afloat);
         return this;
      }

      public Point3f getOffset(boolean fp) {
         return fp && this.firstPerson != null ? this.firstPerson : this.offset;
      }

      public Vec3 getDirection() {
         return this.direction;
      }

      public boolean hasFirstPerson() {
         return this.firstPerson != null;
      }

      public BodyPart getAnchor() {
         return this.anchor;
      }

      public static RenderPropTentacles.Tentacle read(JsonReader in) throws IOException {
         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            in.skipValue();
            return null;
         }

         RenderPropTentacles.Tentacle tentacle = new RenderPropTentacles.Tentacle();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("anchor") && in.peek() == JsonToken.STRING) {
                  tentacle.setAnchor(BodyPart.getOrDefault(in.nextString(), null));
                  continue;
               }

               if (in.peek() == JsonToken.BEGIN_ARRAY) {
                  if (name.equals("offset") || name.equals("firstPerson")) {
                     tentacle.loadOffset(name.equals("firstPerson"), JsonHelper.readArray3f(in));
                     continue;
                  }

                  if (name.equals("direction")) {
                     tentacle.loadDirection(JsonHelper.readArray3f(in));
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return tentacle;
      }
   }
}
