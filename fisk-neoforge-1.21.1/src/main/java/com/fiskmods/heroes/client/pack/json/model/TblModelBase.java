// Port fiel do original 1.7.10 (Fase 6a) - modelo tbl instanciado (renderers nomeados).
package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.client.render.Mocap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * NOTA (1.21.1): no 1.7 estendia ModelBase (texWidth/texHeight nos campos
 * dele); aqui sao campos proprios cedidos aos renderers na construcao. O
 * renderModel vanilla (func_78088_a) vira render(...) com PoseStack — os
 * parametros de pose sao ignorados, como no original.
 */
public class TblModelBase {
   protected final List<AbstractTblModelRenderer> rootShapes = new ArrayList<>();
   private final Map<String, AbstractTblModelRenderer> shapeMap = new HashMap<>();
   private final int texWidth;
   private final int texHeight;
   private AABB bounds;

   public TblModelBase(List<? extends AbstractTblCube> cubes, int texWidth, int texHeight) {
      this.texWidth = texWidth;
      this.texHeight = texHeight;
      cubes.stream().map(t -> t.create(this)).filter(Objects::nonNull).forEach(this.rootShapes::add);
   }

   int getTexWidth() {
      return this.texWidth;
   }

   int getTexHeight() {
      return this.texHeight;
   }

   void add(AbstractTblModelRenderer r) {
      this.shapeMap.put(r.modelName, r);
   }

   public AbstractTblModelRenderer get(String name) {
      return this.shapeMap.get(name);
   }

   public void render(PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float scale) {
      this.rootShapes.forEach(t -> t.render(pose, consumer, packedLight, packedOverlay, color, scale));
   }

   public AABB getBounds() {
      if (this.bounds == null) {
         this.bounds = Mocap.getSize(this.rootShapes);
      }

      return this.bounds;
   }

   public TblModelBase.CubePairMap findPairsFromSource(TblModelBase source) {
      List<TblModelBase.CubePair> pairs = new ArrayList<>();
      source.rootShapes.forEach(t -> this.findPairs(pairs, t));
      return new TblModelBase.CubePairMap(pairs.toArray(new TblModelBase.CubePair[0]));
   }

   private void findPairs(List<TblModelBase.CubePair> pairs, AbstractTblModelRenderer src) {
      AbstractTblModelRenderer dst = this.get(src.modelName);
      if (dst != null) {
         pairs.add(new TblModelBase.CubePair(src, dst));
      }

      src.childModels.forEach(t -> this.findPairs(pairs, t));
   }

   public void resetDefaults() {
      this.rootShapes.forEach(AbstractTblModelRenderer::resetDefaults);
   }

   // fiel: func_78088_a do original (renderModel) — ignora a pose, renderiza
   public void render(
      Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale,
      PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(pose, consumer, packedLight, packedOverlay, color, scale);
   }

   private static class CubePair {
      public final AbstractTblModelRenderer source;
      public final AbstractTblModelRenderer dest;

      public CubePair(AbstractTblModelRenderer source, AbstractTblModelRenderer dest) {
         this.source = source;
         this.dest = dest;
      }

      public void transferState() {
         this.dest.rotationPointX = this.source.rotationPointX;
         this.dest.rotationPointY = this.source.rotationPointY;
         this.dest.rotationPointZ = this.source.rotationPointZ;
         this.dest.rotateAngleX = this.source.rotateAngleX;
         this.dest.rotateAngleY = this.source.rotateAngleY;
         this.dest.rotateAngleZ = this.source.rotateAngleZ;
      }

      public void transferStateMirrored() {
         this.dest.rotationPointX = -this.source.rotationPointX;
         this.dest.rotationPointY = this.source.rotationPointY;
         this.dest.rotationPointZ = this.source.rotationPointZ;
         this.dest.rotateAngleX = this.source.rotateAngleX;
         this.dest.rotateAngleY = -this.source.rotateAngleY;
         this.dest.rotateAngleZ = -this.source.rotateAngleZ;
      }
   }

   public static class CubePairMap {
      private final TblModelBase.CubePair[] pairs;

      private CubePairMap(TblModelBase.CubePair[] pairs) {
         this.pairs = pairs;
      }

      public void transferState() {
         for (TblModelBase.CubePair pair : this.pairs) {
            pair.transferState();
         }
      }

      public void transferStateMirrored() {
         for (TblModelBase.CubePair pair : this.pairs) {
            pair.transferStateMirrored();
         }
      }
   }
}
