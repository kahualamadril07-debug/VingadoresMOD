// Port fiel do original 1.7.10 (Fase 6g) - propriedade de feixe (constellation/renderer/particles/anchor).
// NOTA (1.21.1): JsonBeam/JsonParticles seguem os stubs tipados dos lotes
// json/beam e json/particles; holders via HolderAccess como no original.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.BeamRendererHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ParticleHolder;
import com.fiskmods.heroes.client.pack.json.JsonToString;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

public abstract class AbstractRenderPropBeam extends AbstractRenderPropColor {
   protected BeamConstlnHolder constlnHolder;
   protected BeamRendererHolder rendererHolder;
   protected ParticleHolder particleHolder;
   protected BodyPart anchor = BodyPart.HEAD;
   protected boolean anchorBody;
   protected boolean hasAnchor;

   public AbstractRenderPropBeam() {
   }

   @Accessor.ParamNames("constln")
   @Accessor.ParamDescs("The beam constellation resource object")
   @Accessor.Desc("Sets the beam constellation to use when rendering this beam.")
   public HeroRenderProp setConstellation(BeamConstlnHolder obj) {
      this.constlnHolder = obj;
      return this;
   }

   @Accessor.ParamNames("beamRenderer")
   @Accessor.ParamDescs("The beam renderer resource object")
   @Accessor.Desc("Sets the beam renderer to use when rendering this beam.")
   public HeroRenderProp setRenderer(BeamRendererHolder obj) {
      this.rendererHolder = obj;
      return this;
   }

   @Accessor.ParamNames("particles")
   @Accessor.ParamDescs("The particle emitter resource object")
   @Accessor.Desc("Sets the particle emitter to use upon impact of this beam.")
   public HeroRenderProp setParticles(ParticleHolder obj) {
      this.particleHolder = obj;
      return this;
   }

   @Accessor.ParamNames("bodyPart")
   @Accessor.ParamDescs("The body part")
   @Accessor.Desc("Sets this beam to be anchored to the given body part.")
   public HeroRenderProp setAnchor(String s) {
      this.anchor = BodyPart.getOrDefault(s, BodyPart.HEAD);
      this.anchorBody = false;
      this.hasAnchor = true;
      return this;
   }

   public static List<BeamRenderData> getAll(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropBeam> c, BeamRenderData defData) {
      List<BeamRenderData> list = new ArrayList<>();
      if (iter != null) {
         HeroRenderer.get(iter, entity).getProps(c, entity).forEach(t -> {
            List<BeamConstlnHolder.Beam> beams = t.constlnHolder != null ? HolderAccess.getBeams(t.constlnHolder) : null;
            JsonBeam type = t.rendererHolder != null ? HolderAccess.get(t.rendererHolder) : null;
            JsonParticles particles = t.particleHolder != null ? HolderAccess.get(t.particleHolder) : null;
            list.add(defData.copy(beams, t.color.toVector(), type, t.anchor, t.anchorBody, t.hasAnchor, particles));
         });
      }

      return list.isEmpty() ? Collections.singletonList(defData) : list;
   }

   public abstract static class Effect<T extends AbstractRenderPropBeam> extends AbstractRenderPropColor.Effect<T> {
      private List<BeamConstlnHolder.Beam> beams;
      private boolean mirror;

      public Effect() {
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("beams") && next == JsonToken.BEGIN_ARRAY) {
            this.beams = new ArrayList<>();
            in.beginArray();

            while (in.hasNext()) {
               this.beams.add(new BeamConstlnHolder.Beam(JsonToString.toString(in)));
            }

            in.endArray();
         } else if (name.equals("renderer") && next == JsonToken.STRING) {
            this.prop.rendererHolder = new BeamRendererHolder(in.nextString());
         } else if (name.equals("particleType") && next == JsonToken.STRING) {
            this.prop.particleHolder = new ParticleHolder(in.nextString());
         } else if (name.equals("anchor") && next == JsonToken.STRING) {
            this.prop.setAnchor(in.nextString());
         } else if (name.equals("anchorBody") && next == JsonToken.BOOLEAN) {
            this.prop.anchorBody = in.nextBoolean();
         } else if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
            this.mirror = in.nextBoolean();
         } else {
            super.read(in, name, next);
         }
      }

      @Override
      public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         if (this.prop.rendererHolder == null) {
            this.prop.rendererHolder = new BeamRendererHolder(null);
         } else {
            HolderAccess.load(this.prop.rendererHolder, manager);
         }

         this.prop.constlnHolder = new BeamConstlnHolder();
         if (this.beams != null) {
            HolderAccess.getBeams(this.prop.constlnHolder).addAll(this.beams);
         }

         HolderAccess.load(this.prop.constlnHolder, manager);
         if (this.mirror && this.beams != null && !this.beams.isEmpty()) {
            for (BeamConstlnHolder.Beam beam : this.beams) {
               BeamConstlnHolder.Beam b = new BeamConstlnHolder.Beam(beam);
               BodyPart anchor = HolderAccess.getAnchor(b);
               if (anchor != null) {
                  HolderAccess.setAnchor(b, anchor.opposite());
               } else if (this.prop.anchor != null) {
                  HolderAccess.setAnchor(b, this.prop.anchor.opposite());
               }

               HolderAccess.getOffset(b, true).x *= -1.0F;
               if (b.firstPerson != null) {
                  HolderAccess.getOffset(b, false).x *= -1.0F;
               }

               HolderAccess.getBeams(this.prop.constlnHolder).add(b);
            }
         }

         if (this.prop.particleHolder != null) {
            HolderAccess.load(this.prop.particleHolder, manager);
         }
      }
   }
}
