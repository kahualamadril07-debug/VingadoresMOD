package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.client.render.Mocap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fiskmods.heroes.client.compat.ModelBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public class TblModelBase extends ModelBase {
   protected final List<AbstractTblModelRenderer> rootShapes = new ArrayList<>();
   private final Map<String, AbstractTblModelRenderer> shapeMap = new HashMap<>();
   private AABB bounds;

   public TblModelBase(List<? extends AbstractTblCube> cubes, int texWidth, int texHeight) {
      this.textureWidth = texWidth;
      this.textureHeight = texHeight;
      cubes.stream().map(t -> t.create(this)).filter(Objects::nonNull).forEach(this.rootShapes::add);
   }

   void add(AbstractTblModelRenderer r) {
      this.shapeMap.put(r.boxName, r);
   }

   public AbstractTblModelRenderer get(String name) {
      return this.shapeMap.get(name);
   }

   public void render(float scale) {
      this.rootShapes.forEach(t -> t.render(scale));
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
      AbstractTblModelRenderer dst = this.get(src.boxName);
      if (dst != null) {
         pairs.add(new TblModelBase.CubePair(src, dst));
      }

      if (src.childModels != null) {
         src.childModels.forEach(t -> this.findPairs(pairs, t));
      }
   }

   public void resetDefaults() {
      this.rootShapes.forEach(AbstractTblModelRenderer::resetDefaults);
   }

   public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      this.render(f5);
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
