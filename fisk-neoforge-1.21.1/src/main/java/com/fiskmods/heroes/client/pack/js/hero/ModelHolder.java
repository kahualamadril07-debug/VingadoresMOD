// Port fiel do original 1.7.10 (Fase 6c) - holder de modelo tbl (textura, animacoes, offsets, espelho).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.model.ITblModel;
import com.fiskmods.heroes.client.pack.json.model.JsonModel;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

@Accessor("JS Renderer Resources")
public class ModelHolder extends ResourceHolder<ITblModel> {
   public final MultiTexture texture = MultiTexture.undefined();
   List<ModelAnimationHolder> animations;
   List<CubeOffset> offsets;
   TblModelBase model;
   TblModelBase modelMirror;
   TblModelBase.CubePairMap cubeMirrorMap;
   boolean generateMirror;

   public ModelHolder(String key) {
      super(key);
   }

   public ModelHolder(ModelHolder other) {
      this(other.key);
      this.value = other.value;
      this.texture.set(other.texture);
      this.animations = other.animations;
      this.offsets = other.offsets;
      this.model = other.model;
      this.modelMirror = other.modelMirror;
      this.cubeMirrorMap = other.cubeMirrorMap;
      this.generateMirror = other.generateMirror;
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The namespaced path key corresponding to the animation file to be bound")
   @Accessor.Desc("Constructs and binds a new model animation to this model.\n\nCan only be invoked during the init() phase.")
   public ModelAnimationHolder bindAnimation(String key) {
      this.assertInit("bindAnimation");
      if (this.animations == null) {
         this.animations = new ArrayList<>();
      }

      ModelAnimationHolder anim = new ModelAnimationHolder(key);
      this.animations.add(anim);
      return anim;
   }

   @Accessor.ParamNames("name")
   @Accessor.ParamDescs("The name of the cube to offset from")
   @Accessor.Desc("Stores the offset of the cube in this model corresponding to the given name.\n\nCan only be invoked during the init() phase.")
   public CubeOffset getCubeOffset(String name) {
      this.assertInit("getCubeOffset");
      CubeOffset offset = new CubeOffset(this, name, null);
      if (this.offsets == null) {
         this.offsets = new ArrayList<>();
      }

      this.offsets.add(offset);
      return offset;
   }

   @Accessor.ParamNames({"name", "mirrorName"})
   @Accessor.ParamDescs({"The name of the cube to offset from", "The name of the cube to offset from on the mirrored side"})
   @Accessor.Desc(
      "Stores the offset of the cube in this model corresponding to the given name. The second cube's offset will be used on the \"mirror\" version of the anchor, if the anchor's body part has such an equivalent. This is of course predicated on the anchor's effect's mirror tag being set to true.\n\nCan only be invoked during the init() phase."
   )
   public CubeOffset getCubeOffset(String name, String mirrorName) {
      this.assertInit("getCubeOffset");
      CubeOffset offset = new CubeOffset(this, name, mirrorName);
      if (this.offsets == null) {
         this.offsets = new ArrayList<>();
      }

      this.offsets.add(offset);
      return offset;
   }

   @Accessor.Desc(
      "Sets this model to render a proper mirrored version of itself for the \"mirror\" version of the effect to which it is bound, assuming the effect in question both 1.) has that tag, and 2.) that tag is set to true."
   )
   public void generateMirror() {
      this.assertInit("generateMirror");
      this.generateMirror = true;
   }

   TblModelBase get(boolean mirrored) {
      return mirrored && this.generateMirror ? this.modelMirror : this.model;
   }

   void prime(Entity entity, boolean mirrored) {
      if (this.animations != null) {
         this.get(mirrored).resetDefaults();
         this.animations.forEach(t -> t.prime(entity));
      }
   }

   void apply(boolean mirrored) {
      if (this.animations != null) {
         TblModelBase m = this.get(mirrored);
         this.animations.forEach(t -> t.apply(m));
      }
   }

   void primeAndApply(Entity entity) {
      if (this.animations != null) {
         this.model.resetDefaults();
         this.animations.forEach(t -> t.prime(entity).apply(this.model));
      }
   }

   // NOTA (1.21.1): o render(scale) GL-imediato do 1.7 vira a emissao por
   // VertexConsumer do TblModelBase do port (F6a)
   void render(boolean mirrored, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float scale) {
      if (this.generateMirror && mirrored) {
         this.cubeMirrorMap.transferStateMirrored();
         this.modelMirror.render(pose, consumer, packedLight, packedOverlay, color, scale);
      } else {
         this.model.render(pose, consumer, packedLight, packedOverlay, color, scale);
      }
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      this.value = JsonModel.read(manager, ResourceLocation.parse(this.key));
      if (this.value != null) {
         this.model = this.value.create();
         if (this.generateMirror) {
            this.modelMirror = this.value.inverted().create();
            this.cubeMirrorMap = this.modelMirror.findPairsFromSource(this.model);
         }

         if (this.animations != null) {
            for (ModelAnimationHolder anim : this.animations) {
               anim.load(manager);
               anim.setup(this.model);
            }
         }

         if (this.offsets != null) {
            this.offsets.forEach(t -> t.setup(this.model));
         }
      }
   }
}
